#!/bin/bash
# Download Inter font files from Google Fonts
# Run this script to populate the font directory

FONT_DIR="app/src/main/res/font"
mkdir -p "$FONT_DIR"

cd "$FONT_DIR"

# Download Inter font weights from GitHub (Google Fonts)
BASE_URL="https://github.com/google/fonts/raw/main/ofl/inter"

declare -A FONTS=(
    ["inter_thin.ttf"]="Inter-Thin.ttf"
    ["inter_extralight.ttf"]="Inter-ExtraLight.ttf"
    ["inter_light.ttf"]="Inter-Light.ttf"
    ["inter_regular.ttf"]="Inter-Regular.ttf"
    ["inter_medium.ttf"]="Inter-Medium.ttf"
    ["inter_semibold.ttf"]="Inter-SemiBold.ttf"
    ["inter_bold.ttf"]="Inter-Bold.ttf"
    ["inter_extrabold.ttf"]="Inter-ExtraBold.ttf"
    ["inter_black.ttf"]="Inter-Black.ttf"
)

for local_name in "${!FONTS[@]}"; do
    remote_name="${FONTS[$local_name]}"
    if [ ! -f "$local_name" ]; then
        echo "Downloading $remote_name -> $local_name"
        curl -L -o "$local_name" "$BASE_URL/$remote_name"
    else
        echo "$local_name already exists"
    fi
done

echo "Font download complete!"