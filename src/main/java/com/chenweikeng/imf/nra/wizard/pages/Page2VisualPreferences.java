package com.chenweikeng.imf.nra.wizard.pages;

import com.chenweikeng.imf.nra.config.FullbrightMode;
import com.chenweikeng.imf.nra.config.ModConfig;
import com.chenweikeng.imf.nra.wizard.WizardPage;
import com.chenweikeng.imf.nra.wizard.layout.RenderBlock;
import com.chenweikeng.imf.nra.wizard.layout.VerticalAlignment;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

public class Page2VisualPreferences extends WizardPage {

  public Page2VisualPreferences() {
    super(1);
  }

  @Override
  public Component getTitle() {
    return literal("Visual Preferences");
  }

  @Override
  public List<RenderBlock> getBlocks(Minecraft client) {
    List<RenderBlock> blocks = new java.util.ArrayList<>();

    blocks.add(text(intro()));
    blocks.add(separator(30));
    blocks.addAll(blindSectionBlocks());
    blocks.add(separator(30));
    blocks.addAll(fullbrightSectionBlocks());

    return blocks;
  }

  private Component intro() {
    return literal("Customize how the game looks while playing.");
  }

  private List<RenderBlock> blindSectionBlocks() {
    List<RenderBlock> blocks = new java.util.ArrayList<>();

    boolean isBlind = ModConfig.currentSetting.blindWhenRiding;
    Component statusText =
        isBlind
            ? colored("Enabled", ChatFormatting.GREEN)
            : colored("Disabled", ChatFormatting.RED);

    Component header = literal("");
    header = append(header, bold("Blindness When Riding"));
    header = append(header, literal("\n"));
    blocks.add(text(header));

    Identifier imgNo =
        Identifier.fromNamespaceAndPath("not-riding-alert", "textures/blindness-no.png");
    Identifier imgYes =
        Identifier.fromNamespaceAndPath("not-riding-alert", "textures/blindness-yes.png");
    blocks.add(row(VerticalAlignment.CENTER, image(imgNo, 120, 64), image(imgYes, 120, 64)));

    Component content = literal("");
    content = append(content, literal("Reduce distractions when you are on the rides."));
    content = append(content, literal("\n\n"));
    content = append(content, literal("Dim the screen when on a ride? "));
    content = append(content, statusText);
    content = append(content, literal("  "));
    content = append(content, isEnabledLink(isBlind, "blindWhenRiding"));
    blocks.add(text(content));

    return blocks;
  }

  private List<RenderBlock> fullbrightSectionBlocks() {
    List<RenderBlock> blocks = new java.util.ArrayList<>();

    FullbrightMode current = ModConfig.currentSetting.fullbrightMode;
    boolean whenRiding =
        current == FullbrightMode.ONLY_WHEN_RIDING || current == FullbrightMode.ALWAYS;
    boolean whenNotRiding =
        current == FullbrightMode.ONLY_WHEN_NOT_RIDING || current == FullbrightMode.ALWAYS;

    Component header = literal("");
    header = append(header, bold("Fullbright Mode"));
    header = append(header, literal("\n\n"));
    header = append(header, literal("Control when full brightness is applied."));
    blocks.add(text(header));

    Component content = literal("");
    content = append(content, literal("\n"));
    content = append(content, buildToggleLine("When riding", whenRiding, "fullbrightWhenRiding"));
    content = append(content, literal("\n"));
    content =
        append(
            content, buildToggleLine("When not riding", whenNotRiding, "fullbrightWhenNotRiding"));
    blocks.add(text(content));

    return blocks;
  }

  private Component buildToggleLine(String label, boolean isEnabled, String configKey) {
    Component statusText =
        isEnabled
            ? colored("Enabled", ChatFormatting.GREEN)
            : colored("Disabled", ChatFormatting.RED);

    return Component.empty()
        .append(literal(label + ": "))
        .append(statusText)
        .append(literal("  "))
        .append(this.isEnabledLink(isEnabled, configKey));
  }

  private Component append(Component base, Component toAppend) {
    return base.copy().append(toAppend);
  }

  private Component isEnabledLink(boolean current, String configKey) {
    boolean newValue = !current;
    return link(newValue ? "Enable" : "Disable", "config:" + configKey + ":" + newValue);
  }
}
