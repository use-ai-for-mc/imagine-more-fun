package com.chenweikeng.imf.nra.quest;

import com.chenweikeng.imf.ImfClient;
import com.chenweikeng.imf.nra.config.ModConfig;
import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.AddressMode;
import com.mojang.blaze3d.textures.FilterMode;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.Identifier;

/**
 * Purple radar crescent driven by camera-relative quest beam positions.
 *
 * <p>Rasterizes the crescent and concentric radar arcs into a small, aspect-matched {@link
 * DynamicTexture} (re-uploaded only when the quantized bearing or viewport aspect changes) and
 * draws the entire overlay in a single GPU {@code blit} with vertex-alpha pulse modulation.
 */
public final class QuestEdgeGlowRenderer {
  static final float PULSE_BASE = 0.60F;
  static final float PULSE_AMPLITUDE = 0.15F;
  static final double PULSE_SECONDS = 4.0;
  static final float SOLID_FRACTION = 0.65F;
  static final int TINT_RGB = 0x8A00FF;
  static final int RADAR_LINE_RGB = 0xC45CFF;
  static final float RADAR_LINE_OPACITY = 0.22F;
  static final double[] RADAR_RING_RADII = {0.45, 0.70, 0.95};
  static final int MAX_TEXTURE_DIMENSION = 240;
  static final double ANGLE_BUCKET_DEGREES = 0.5;
  static final int ANGLE_BUCKET_COUNT = (int) Math.round(360.0 / ANGLE_BUCKET_DEGREES);
  private static final double RADAR_RING_HALF_WIDTH_TEXELS = 0.75;

  private static final Identifier TEXTURE_ID =
      Identifier.fromNamespaceAndPath(ImfClient.MOD_ID, "dynamic/quest_edge_glow");

  private static long pulseStartedAt;
  private static SmoothDynamicTexture cachedTexture;
  private static int[] pixelBuffer = new int[0];
  private static int cachedTexWidth = -1;
  private static int cachedTexHeight = -1;
  private static int cachedAngleBucket = -1;

  private QuestEdgeGlowRenderer() {}

  public static void reset() {
    pulseStartedAt = 0L;
  }

  public static void render(GuiGraphicsExtractor context, DeltaTracker tickCounter) {
    if (!ModConfig.currentSetting.showQuestRadarIndicator) {
      reset();
      return;
    }
    Minecraft client = Minecraft.getInstance();
    double angle = QuestCollectibleGlow.currentGlowAngle();
    if (client.player == null || !Double.isFinite(angle)) {
      reset();
      return;
    }

    int width = context.guiWidth();
    int height = context.guiHeight();
    if (width <= 0 || height <= 0) {
      return;
    }

    long now = System.nanoTime();
    if (pulseStartedAt == 0L) {
      pulseStartedAt = now;
    }
    double elapsedSeconds = (now - pulseStartedAt) * 1.0e-9;
    int alpha = Math.round(pulseOpacity(elapsedSeconds) * 255.0F);

    ensureTextureUpToDate(client, angle, width, height);

    int tint = (alpha << 24) | 0xFFFFFF;
    context.blit(
        RenderPipelines.GUI_TEXTURED,
        TEXTURE_ID,
        0,
        0,
        0.0F,
        0.0F,
        width,
        height,
        cachedTexWidth,
        cachedTexHeight,
        cachedTexWidth,
        cachedTexHeight,
        tint);
  }

  private static void ensureTextureUpToDate(
      Minecraft client, double angle, int guiWidth, int guiHeight) {
    int[] size = textureSize(guiWidth, guiHeight);
    int texWidth = size[0];
    int texHeight = size[1];
    int bucket = angleBucket(angle);

    boolean sizeChanged =
        cachedTexture == null
            || cachedTexture.getPixels() == null
            || texWidth != cachedTexWidth
            || texHeight != cachedTexHeight;

    if (sizeChanged) {
      cachedTexture = new SmoothDynamicTexture("imf_quest_edge_glow", texWidth, texHeight);
      client.getTextureManager().register(TEXTURE_ID, cachedTexture);
      cachedTexWidth = texWidth;
      cachedTexHeight = texHeight;
      cachedAngleBucket = -1;
      pixelBuffer = new int[texWidth * texHeight];
    }

    if (bucket != cachedAngleBucket) {
      double quantizedAngle = bucket * ANGLE_BUCKET_DEGREES;
      rasterize(pixelBuffer, quantizedAngle, texWidth, texHeight);
      NativeImage pixels = cachedTexture.getPixels();
      if (pixels != null) {
        int idx = 0;
        for (int y = 0; y < texHeight; y++) {
          for (int x = 0; x < texWidth; x++) {
            pixels.setPixel(x, y, pixelBuffer[idx++]);
          }
        }
        cachedTexture.upload();
      }
      cachedAngleBucket = bucket;
    }
  }

  static int[] textureSize(int guiWidth, int guiHeight) {
    if (guiWidth <= 0 || guiHeight <= 0) {
      return new int[] {1, 1};
    }
    int max = Math.max(guiWidth, guiHeight);
    if (max <= MAX_TEXTURE_DIMENSION) {
      return new int[] {guiWidth, guiHeight};
    }
    double scale = (double) MAX_TEXTURE_DIMENSION / max;
    return new int[] {
      Math.max(1, (int) Math.round(guiWidth * scale)),
      Math.max(1, (int) Math.round(guiHeight * scale))
    };
  }

  static int angleBucket(double angle) {
    double normalized = QuestGlowDirection.normalizeAngle(angle);
    return (int) Math.round(normalized / ANGLE_BUCKET_DEGREES) % ANGLE_BUCKET_COUNT;
  }

  /**
   * Fills {@code argbOut} (row-major {@code texWidth * texHeight}) with the pre-pulse crescent and
   * anti-aliased radar rings. Empty pixels carry {@code 0x00} alpha with {@link #TINT_RGB} so
   * hardware bilinear filtering never produces dark fringes along the crescent edge.
   */
  static void rasterize(int[] argbOut, double angle, int texWidth, int texHeight) {
    Crescent c = crescent(angle, texWidth, texHeight);
    double outerX = c.outerX();
    double outerY = c.outerY();
    double outerRadiusSq = c.outerRadius() * c.outerRadius();
    double innerX = c.innerX();
    double innerY = c.innerY();
    double innerRadius = c.innerRadius();
    double innerRadiusSq = innerRadius * innerRadius;
    double feather = c.feather();
    double featherRadius = innerRadius + feather;
    double featherRadiusSq = featherRadius * featherRadius;
    double invFeather = feather > 0.0 ? 1.0 / feather : 0.0;

    double centerX = texWidth * 0.5;
    double centerY = texHeight * 0.5;
    double radiusScale = Math.min(texWidth, texHeight);
    double ring0 = radiusScale * RADAR_RING_RADII[0];
    double ring1 = radiusScale * RADAR_RING_RADII[1];
    double ring2 = radiusScale * RADAR_RING_RADII[2];

    int baseR = (TINT_RGB >> 16) & 0xFF;
    int baseG = (TINT_RGB >> 8) & 0xFF;
    int baseB = TINT_RGB & 0xFF;
    int ringR = (RADAR_LINE_RGB >> 16) & 0xFF;
    int ringG = (RADAR_LINE_RGB >> 8) & 0xFF;
    int ringB = RADAR_LINE_RGB & 0xFF;

    int idx = 0;
    for (int y = 0; y < texHeight; y++) {
      double py = y + 0.5;
      double outerDySq = (py - outerY) * (py - outerY);
      double innerDySq = (py - innerY) * (py - innerY);
      double centerDySq = (py - centerY) * (py - centerY);

      for (int x = 0; x < texWidth; x++, idx++) {
        double px = x + 0.5;
        double outerDx = px - outerX;
        if (outerDx * outerDx + outerDySq >= outerRadiusSq) {
          argbOut[idx] = TINT_RGB;
          continue;
        }
        double innerDx = px - innerX;
        double innerDistSq = innerDx * innerDx + innerDySq;
        if (innerDistSq <= innerRadiusSq) {
          argbOut[idx] = TINT_RGB;
          continue;
        }

        float crescentAlpha =
            innerDistSq >= featherRadiusSq
                ? 1.0F
                : (float) ((Math.sqrt(innerDistSq) - innerRadius) * invFeather);

        double centerDx = px - centerX;
        double r = Math.sqrt(centerDx * centerDx + centerDySq);
        double minRingDist =
            Math.min(Math.abs(r - ring0), Math.min(Math.abs(r - ring1), Math.abs(r - ring2)));
        if (minRingDist >= RADAR_RING_HALF_WIDTH_TEXELS) {
          int a = Math.round(crescentAlpha * 255.0F);
          argbOut[idx] = (a << 24) | TINT_RGB;
        } else {
          float ringCov = (float) (1.0 - minRingDist / RADAR_RING_HALF_WIDTH_TEXELS);
          float srcA = RADAR_LINE_OPACITY * crescentAlpha * ringCov;
          float dstA = crescentAlpha;
          float outA = srcA + dstA * (1.0F - srcA);
          float srcWeight = outA > 0.0F ? srcA / outA : 0.0F;
          float dstWeight = 1.0F - srcWeight;
          int outR = Math.round(ringR * srcWeight + baseR * dstWeight);
          int outG = Math.round(ringG * srcWeight + baseG * dstWeight);
          int outB = Math.round(ringB * srcWeight + baseB * dstWeight);
          int a = Math.round(outA * 255.0F);
          argbOut[idx] = (a << 24) | (outR << 16) | (outG << 8) | outB;
        }
      }
    }
  }

  /** Dynamic texture configured for smooth edge-clamped bilinear scaling across the HUD. */
  private static final class SmoothDynamicTexture extends DynamicTexture {
    SmoothDynamicTexture(String label, int width, int height) {
      super(label, width, height, false);
      this.sampler =
          RenderSystem.getSamplerCache()
              .getSampler(
                  AddressMode.CLAMP_TO_EDGE,
                  AddressMode.CLAMP_TO_EDGE,
                  FilterMode.LINEAR,
                  FilterMode.LINEAR,
                  false);
    }
  }

  /** Two actual circles in GUI pixels; the inner circle shifts away from the target. */
  record Crescent(
      double outerX,
      double outerY,
      double outerRadius,
      double innerX,
      double innerY,
      double innerRadius,
      double feather) {}

  record Span(double top, double bottom, float topOpacity, float bottomOpacity) {}

  static Crescent crescent(double angle, int width, int height) {
    double radians = Math.toRadians(QuestGlowDirection.normalizeAngle(angle));
    double dx = Math.sin(radians);
    double dy = -Math.cos(radians);
    double halfWidth = width * 0.5;
    double halfHeight = height * 0.5;
    double edgeDistance =
        Math.min(
            Math.abs(dx) < 1.0e-10 ? Double.POSITIVE_INFINITY : halfWidth / Math.abs(dx),
            Math.abs(dy) < 1.0e-10 ? Double.POSITIVE_INFINITY : halfHeight / Math.abs(dy));
    double innerRadius = Math.max(width, height) * 1.2;
    double offset = innerRadius - edgeDistance * 0.5;
    return new Crescent(
        halfWidth,
        halfHeight,
        Math.max(width, height) * 1.5,
        halfWidth - dx * offset,
        halfHeight - dy * offset,
        innerRadius,
        edgeDistance * 0.5 * (1.0 - SOLID_FRACTION));
  }

  /** Non-overlapping scanline spans from outer-circle minus inner-circle geometry. */
  static List<Span> columnSpans(Crescent c, double x, int height) {
    List<Span> spans = new ArrayList<>(4);
    double outerDx = x - c.outerX();
    if (Math.abs(outerDx) >= c.outerRadius()) {
      return spans;
    }
    double outerHalf = Math.sqrt(c.outerRadius() * c.outerRadius() - outerDx * outerDx);
    double outerTop = Math.max(0, c.outerY() - outerHalf);
    double outerBottom = Math.min(height, c.outerY() + outerHalf);
    double innerDx = Math.abs(x - c.innerX());
    double featherRadius = c.innerRadius() + c.feather();
    if (innerDx >= featherRadius) {
      addSpan(spans, outerTop, outerBottom, 1, 1, outerTop, outerBottom);
      return spans;
    }
    double featherHalf = Math.sqrt(featherRadius * featherRadius - innerDx * innerDx);
    double innerHalf =
        Math.sqrt(Math.max(0, c.innerRadius() * c.innerRadius() - innerDx * innerDx));
    float minimumOpacity = (float) Math.clamp((innerDx - c.innerRadius()) / c.feather(), 0, 1);
    double fadeTop = c.innerY() - featherHalf;
    double holeTop = c.innerY() - innerHalf;
    double holeBottom = c.innerY() + innerHalf;
    double fadeBottom = c.innerY() + featherHalf;
    addSpan(spans, outerTop, fadeTop, 1, 1, outerTop, outerBottom);
    addSpan(spans, fadeTop, holeTop, 1, minimumOpacity, outerTop, outerBottom);
    addSpan(spans, holeBottom, fadeBottom, minimumOpacity, 1, outerTop, outerBottom);
    addSpan(spans, fadeBottom, outerBottom, 1, 1, outerTop, outerBottom);
    return spans;
  }

  private static void addSpan(
      List<Span> spans,
      double top,
      double bottom,
      float topAlpha,
      float bottomAlpha,
      double clipTop,
      double clipBottom) {
    double start = Math.max(top, clipTop);
    double end = Math.min(bottom, clipBottom);
    if (end <= start) {
      return;
    }
    double slope = (bottomAlpha - topAlpha) / (bottom - top);
    spans.add(
        new Span(
            start,
            end,
            (float) (topAlpha + (start - top) * slope),
            (float) (topAlpha + (end - top) * slope)));
  }

  static float opacityAt(Crescent crescent, double x, double y, int height) {
    for (Span span : columnSpans(crescent, x, height)) {
      if (y < span.top() || y > span.bottom()) {
        continue;
      }
      double fraction = (y - span.top()) / (span.bottom() - span.top());
      return (float) (span.topOpacity() + fraction * (span.bottomOpacity() - span.topOpacity()));
    }
    return 0.0F;
  }

  static float pulseOpacity(double elapsedSeconds) {
    return PULSE_BASE
        - PULSE_AMPLITUDE * (float) Math.cos(elapsedSeconds * 2.0 * Math.PI / PULSE_SECONDS);
  }
}
