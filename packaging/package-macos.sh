#!/usr/bin/env bash
# 构建 macOS 可执行包：dist/app-macos/GaussDB备份工具.app + dist/GaussDB备份工具-1.0.dmg
# 依赖：JDK 21（jpackage）、ImageMagick（magick，用于把 SVG 图标转成 PNG）
#
# 用法：
#   bash packaging/package-macos.sh
#
# 产物说明：
#   - .app 自带裁剪后的 JRE，目标机器无需安装 Java，直接双击即可运行。
#   - 配置目录 CONF 位于 .app 内部 Contents/app/CONF（与 JAR 同级），
#     构建时会复制项目根目录已有的 CONF/；不存在则首次运行时自动释放默认配置。
#   - 首次打开如被 macOS Gatekeeper 拦截，右键 .app → 打开 即可。
set -euo pipefail

usage() {
  cat <<'EOF'
用法：bash packaging/package-macos.sh [--help]

功能：构建 macOS 应用包（.app 内置 JRE）和安装镜像（.dmg）。

依赖：JDK 17+（提供 jpackage）、Maven、ImageMagick（magick）。

产物：
  dist/app-macos/GaussDB备份工具.app  可直接运行，或拖入「应用程序」
  dist/GaussDB备份工具-1.0.dmg        安装镜像
  dist/GaussDBBackup.icns             应用图标

示例：
  bash packaging/package-macos.sh
  bash packaging/package-macos.sh --help

注意：
  - 项目根目录若存在 CONF/，会被复制进 .app/Contents/app/CONF，可能包含真实凭据，勿外传。
  - jpackage 不能跨平台构建，Windows 包需在 Windows 上构建。
EOF
}

case "${1:-}" in
  -h|--help) usage; exit 0 ;;
  "") ;;
  *) echo "未知参数: $1"; usage; exit 1 ;;
esac

ROOT="$(cd "$(dirname "$0")/.." && pwd)"
cd "$ROOT"

APP_NAME="GaussDB备份工具"
APP_VERSION="1.0"
APP_IDENTIFIER="com.example.gkzx.dbbackup"
JAR="gkzx-dbbackup.jar"
MAIN_CLASS="com.example.Main"
DIST="$ROOT/dist/app-macos"
ICON_SRC="$ROOT/src/main/resources/icons/database.svg"
ICNS="$ROOT/dist/GaussDBBackup.icns"

command -v jpackage >/dev/null || { echo "缺少 jpackage，请安装 JDK 17+"; exit 1; }
command -v magick >/dev/null || { echo "缺少 ImageMagick（magick）"; exit 1; }

echo "[1/4] 构建 fat jar"
mvn -q -DskipTests clean package
[ -f "target/$JAR" ] || { echo "未找到构建产物 target/$JAR"; exit 1; }

echo "[2/4] 生成 .icns 图标"
WORK="$(mktemp -d)"
trap 'rm -rf "$WORK"' EXIT
mkdir -p "$ROOT/dist"

# 蓝色圆角底板 + 白色 database 图标
magick -size 1024x1024 gradient:'#4DA3FF-#1E7BE6' -alpha set \
  \( -size 1024x1024 xc:none -fill white -draw 'roundrectangle 56,56,968,968,210,210' \) \
  -compose DstIn -composite "$WORK/bg.png"
magick -background none -density 576 "$ICON_SRC" -resize 600x600 -fill white -colorize 100 "$WORK/glyph.png"
magick "$WORK/bg.png" "$WORK/glyph.png" -gravity center -compose Over -composite "$WORK/base.png"

ICONSET="$WORK/GaussDBBackup.iconset"
mkdir -p "$ICONSET"
for size in 16 32 128 256 512; do
  sips -z "$size" "$size" "$WORK/base.png" --out "$ICONSET/icon_${size}x${size}.png" >/dev/null
  sips -z "$((size * 2))" "$((size * 2))" "$WORK/base.png" --out "$ICONSET/icon_${size}x${size}@2x.png" >/dev/null
done
iconutil -c icns "$ICONSET" -o "$ICNS"

echo "[3/4] 打包 .app（自带 JRE）"
INPUT="$ROOT/target/jpackage-input"
rm -rf "$INPUT" "$DIST"
mkdir -p "$INPUT" "$DIST"
cp "target/$JAR" "$INPUT/"
jpackage --type app-image \
  --name "$APP_NAME" --app-version "$APP_VERSION" \
  --input "$INPUT" --main-jar "$JAR" --main-class "$MAIN_CLASS" \
  --java-options "-Dfile.encoding=UTF-8" \
  --java-options "-Dapple.awt.application.name=$APP_NAME" \
  --mac-package-identifier "$APP_IDENTIFIER" \
  --mac-package-name "$APP_NAME" \
  --icon "$ICNS" \
  --dest "$DIST"

# 配置目录：CONF 与 JAR 同级，复制当前项目的 CONF/（若存在）
APP_CONF="$DIST/$APP_NAME.app/Contents/app/CONF"
mkdir -p "$APP_CONF"
if [ -d "$ROOT/CONF" ]; then
  cp -R "$ROOT/CONF/." "$APP_CONF/"
  find "$APP_CONF" -name .DS_Store -delete
  echo "已打包当前 CONF/（数据源与 SSH 配置）"
fi

echo "[4/4] 生成 .dmg"
rm -f "$ROOT/dist/$APP_NAME-$APP_VERSION.dmg"
jpackage --type dmg \
  --name "$APP_NAME" --app-version "$APP_VERSION" \
  --app-image "$DIST/$APP_NAME.app" \
  --icon "$ICNS" \
  --dest "$ROOT/dist"

echo "完成："
echo "  $DIST/$APP_NAME.app"
echo "  $ROOT/dist/$APP_NAME-$APP_VERSION.dmg"
