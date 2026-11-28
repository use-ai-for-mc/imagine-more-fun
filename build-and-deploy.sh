#!/bin/bash

set -e

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
PROJECT_DIR="${SCRIPT_DIR}"
DEFAULT_GAME_DIR="/Users/cusgadmin/Library/Application Support/PrismLauncher/instances/ImagineFun Add-Ons/minecraft"
TARGET_GAME_DIR="${IMF_PRISM_GAME_DIR:-${DEFAULT_GAME_DIR}}"
TARGET_GAME_DIR="${TARGET_GAME_DIR%/}"
TARGET_DIR="${TARGET_GAME_DIR}/mods"

MINECRAFT_VERSION=$(grep '^minecraft_version=' "${PROJECT_DIR}/gradle.properties" | cut -d= -f2 | tr -d '[:space:]')
if [ -z "${MINECRAFT_VERSION}" ]; then
    echo "Error: could not read minecraft_version from ${PROJECT_DIR}/gradle.properties"
    exit 1
fi

INSTANCE_DIR=$(dirname "${TARGET_GAME_DIR}")
MMC_PACK="${INSTANCE_DIR}/mmc-pack.json"
if [ ! -d "${TARGET_GAME_DIR}" ] || [ ! -f "${MMC_PACK}" ]; then
    echo "Error: target is not a PrismLauncher game directory: ${TARGET_GAME_DIR}"
    echo "Set IMF_PRISM_GAME_DIR to the intended instance's minecraft/.minecraft directory."
    exit 1
fi

TARGET_MINECRAFT_VERSION=$(
    python3 -c 'import json,sys; data=json.load(open(sys.argv[1])); print(next((c.get("version", "") for c in data.get("components", []) if c.get("uid") == "net.minecraft"), ""))' "${MMC_PACK}"
)
if [ "${TARGET_MINECRAFT_VERSION}" != "${MINECRAFT_VERSION}" ]; then
    echo "Error: target instance uses Minecraft ${TARGET_MINECRAFT_VERSION:-unknown}, but this build targets ${MINECRAFT_VERSION}."
    echo "Target: ${TARGET_GAME_DIR}"
    exit 1
fi

# Derive the jar name from gradle.properties so a mod_version bump
# doesn't silently leave us deploying a stale jar.
MOD_VERSION=$(grep '^mod_version=' "${PROJECT_DIR}/gradle.properties" | cut -d= -f2 | tr -d '[:space:]')
if [ -z "${MOD_VERSION}" ]; then
    echo "Error: could not read mod_version from ${PROJECT_DIR}/gradle.properties"
    exit 1
fi
JAR_NAME="imaginemorefun-${MOD_VERSION}.jar"
SOURCE_JAR="${PROJECT_DIR}/build/libs/${JAR_NAME}"
TARGET_JAR="${TARGET_DIR}/${JAR_NAME}"

# After first run, ImfMigration moves the native helpers into the selected game
# directory. Clear only that instance's cache so deployment to the 26.2 test
# instance cannot disturb a running or retained older instance.
TARGET_NATIVE_CACHE_DIR="${TARGET_GAME_DIR}/config/imaginemorefun/native"

# Rebuild native helper binaries (must happen before gradlew build so the JAR includes them).
# macOS helpers are built with swiftc; the two Windows helpers are dotnet cross-compiles,
# best-effort (skipped if dotnet is missing). The binaries are NOT committed to git, so this
# local build is the source of truth for a shippable cross-platform JAR — CI on Linux can't
# produce the macOS Swift helper. (native/build-all.sh assumes a mods/<version>/ monorepo
# layout and does NOT work in this standalone repo, so do not rely on it here.)
echo "Rebuilding macOS native WebView helper..."
swiftc -O \
    -o "${PROJECT_DIR}/src/main/resources/native/macos/webview-helper" \
    "${PROJECT_DIR}/native/macos/WebViewHelper.swift" \
    -framework WebKit -framework AppKit

echo "Rebuilding macOS native Status helper..."
swiftc -O \
    -o "${PROJECT_DIR}/src/main/resources/native/macos/status-helper" \
    "${PROJECT_DIR}/native/macos/StatusHelper.swift" \
    -framework AppKit

if command -v dotnet &>/dev/null; then
    echo "Rebuilding Windows native WebView helper (dotnet cross-compile)..."
    (
        cd "${PROJECT_DIR}/native/windows"
        dotnet publish WebViewHelper.csproj -c Release -r win-x64 --no-self-contained \
            -p:PublishSingleFile=true -o publish 2>&1 | grep -v "warning MSB3277" || true
    )
    WEBVIEW_EXE="${PROJECT_DIR}/native/windows/publish/webview-helper.exe"
    # .NET 10 used the runtimes path; newer SDKs may publish the loader at the root.
    WEBVIEW2_DLL="${PROJECT_DIR}/native/windows/publish/WebView2Loader.dll"
    if [ ! -f "${WEBVIEW2_DLL}" ]; then
        WEBVIEW2_DLL="${PROJECT_DIR}/native/windows/publish/runtimes/win-x64/native/WebView2Loader.dll"
    fi
    if [ -f "${WEBVIEW_EXE}" ]; then
        cp "${WEBVIEW_EXE}" "${PROJECT_DIR}/src/main/resources/native/windows/webview-helper.exe"
        # WebView2Loader.dll is the unmanaged loader webview-helper.exe needs at runtime;
        # WebViewBridge extracts it alongside the exe on Windows.
        if [ -f "${WEBVIEW2_DLL}" ]; then
            cp "${WEBVIEW2_DLL}" "${PROJECT_DIR}/src/main/resources/native/windows/WebView2Loader.dll"
            echo "Copied webview-helper.exe (+ WebView2Loader.dll) into resources."
        else
            echo "WARNING: webview-helper.exe was produced, but WebView2Loader.dll was not found in either publish location."
        fi
    else
        echo "WARNING: webview-helper.exe not produced; Windows OpenAudioMc audio will be unavailable."
    fi

    echo "Rebuilding Windows native Status helper (dotnet cross-compile)..."
    (
        cd "${PROJECT_DIR}/native/windows/status"
        dotnet publish StatusHelper.csproj -c Release -r win-x64 --no-self-contained \
            -p:PublishSingleFile=true -o publish 2>&1 | grep -v "warning MSB3277" || true
    )
    STATUS_EXE="${PROJECT_DIR}/native/windows/status/publish/status-helper.exe"
    if [ -f "${STATUS_EXE}" ]; then
        cp "${STATUS_EXE}" "${PROJECT_DIR}/src/main/resources/native/windows/status-helper.exe"
        echo "Copied status-helper.exe into resources."
    else
        echo "WARNING: status-helper.exe not produced; skipping."
    fi
else
    echo "dotnet not found; skipping Windows helper builds (webview + status)."
fi

echo "Building ImagineMoreFun mod..."
cd "${PROJECT_DIR}"
./gradlew spotlessCheck
./gradlew build

if [ ! -f "${SOURCE_JAR}" ]; then
    echo "Error: Build artifact not found at ${SOURCE_JAR}"
    exit 1
fi

# Clear cached native binaries so the updated ones from the JAR get extracted on next launch.
if [ -d "${TARGET_NATIVE_CACHE_DIR}" ]; then
    echo "Clearing cached native binaries: ${TARGET_NATIVE_CACHE_DIR}"
    rm -rf "${TARGET_NATIVE_CACHE_DIR}"
fi

echo "Creating target directory if it doesn't exist..."
mkdir -p "${TARGET_DIR}"

# Remove the three old independent jars that this merged mod replaces.
# Their code now lives inside imaginemorefun-*.jar; keeping both loaded would
# cause mixins and entrypoints to run twice.
remove_old_jar() {
    local pattern="$1"
    # NUL-separate find output so paths with spaces (TARGET_DIR contains
    # "Application Support") survive the round-trip — the previous
    # `xargs rm -f` silently failed because xargs split on whitespace.
    local found_count
    found_count=$(find "${TARGET_DIR}" -maxdepth 1 -type f -name "${pattern}" 2>/dev/null | wc -l | tr -d '[:space:]')
    if [ "${found_count}" != "0" ]; then
        echo "Removing superseded jar(s) matching ${pattern}:"
        find "${TARGET_DIR}" -maxdepth 1 -type f -name "${pattern}" -print 2>/dev/null | sed 's|^|  - |'
        find "${TARGET_DIR}" -maxdepth 1 -type f -name "${pattern}" -delete 2>/dev/null
    fi
}

remove_old_jar "not-riding-alert-*.jar"
remove_old_jar "pim-*.jar"
remove_old_jar "pim2-*.jar"
remove_old_jar "skin-cache-mod-*.jar"

# Wipe any prior imaginemorefun-*.jar EXCEPT the current-version filename, so
# a prior mod_version doesn't sit alongside the new one (Fabric refuses to
# start with duplicate mod IDs) and stray -sources jars don't pollute mods/.
# The current-version jar is intentionally left in place — the atomic
# `mv -f ${TEMP_JAR} ${TARGET_JAR}` below replaces it via rename(2), which
# preserves the old inode for any running JVM's open ZipFile handle. Deleting
# it here first would leave a brief window where the target path doesn't
# exist, breaking a freshly-launching JVM that opens the file in that window.
remove_old_jar_except_current() {
    local pattern="$1"
    local keep="$2"
    local found_count
    found_count=$(find "${TARGET_DIR}" -maxdepth 1 -type f -name "${pattern}" -not -name "${keep}" 2>/dev/null | wc -l | tr -d '[:space:]')
    if [ "${found_count}" != "0" ]; then
        echo "Removing superseded jar(s) matching ${pattern} (keeping ${keep}):"
        find "${TARGET_DIR}" -maxdepth 1 -type f -name "${pattern}" -not -name "${keep}" -print 2>/dev/null | sed 's|^|  - |'
        find "${TARGET_DIR}" -maxdepth 1 -type f -name "${pattern}" -not -name "${keep}" -delete 2>/dev/null
    fi
}

remove_old_jar_except_current "imaginemorefun-*.jar" "${JAR_NAME}"

verify_jar() {
    local jar_file="$1"
    unzip -tq "${jar_file}" 2>/dev/null
}

# Write to a temp file in the SAME directory as the target, then atomically
# rename it over the target. POSIX rename(2) is atomic and preserves the old
# inode for any already-running JVM (whose open ZipFile handle holds cached
# offsets into the old central directory), while new launches pick up the new
# inode. An in-place truncate-and-rewrite corrupts the file from the running
# JVM's perspective and triggers "invalid zip signature" crashes.
#
# The temp file MUST live on the same filesystem/volume as the destination,
# otherwise `mv` silently falls back to a non-atomic copy+unlink. Using the
# target directory guarantees this on Linux and macOS (APFS/HFS+).
#
# On Windows this pattern does not work: the OS refuses to rename over a file
# that another process has open. That case needs versioned filenames or a
# pre-launch swap hook — out of scope for this macOS deploy script.
TEMP_JAR="${TARGET_JAR}.new"

MAX_RETRIES=3
RETRY_COUNT=0

while [ $RETRY_COUNT -lt $MAX_RETRIES ]; do
    echo "Copying jar to ${TEMP_JAR}..."
    cp -f "${SOURCE_JAR}" "${TEMP_JAR}"

    echo "Verifying copied jar integrity..."
    if verify_jar "${TEMP_JAR}"; then
        echo "Jar verification successful! Atomically swapping into place..."
        mv -f "${TEMP_JAR}" "${TARGET_JAR}"
        break
    else
        RETRY_COUNT=$((RETRY_COUNT + 1))
        rm -f "${TEMP_JAR}"
        if [ $RETRY_COUNT -lt $MAX_RETRIES ]; then
            echo "Warning: Jar verification failed (attempt $RETRY_COUNT/$MAX_RETRIES). Retrying..."
            sleep 1
        else
            echo "Error: Failed to copy a valid jar after $MAX_RETRIES attempts"
            echo "Source: ${SOURCE_JAR}"
            echo "Target: ${TARGET_JAR}"
            exit 1
        fi
    fi
done

echo "Build and deployment complete!"
echo "Jar copied to: ${TARGET_JAR}"
