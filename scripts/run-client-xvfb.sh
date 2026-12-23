#!/usr/bin/env bash
# Client correctness tests with no GPU: Xvfb + Mesa llvmpipe (OpenGL on the CPU).
# Frame times here measure the CPU rasterizer, not the game, so treat them as meaningless.
# What this run is good for: crashes, mixin failures, wrong behaviour, screenshots.
#   scripts/run-client-xvfb.sh fabric       runs every client check on Fabric
#   scripts/run-client-xvfb.sh neoforge     the same checks on NeoForge
# SHIPPED=1 runs them on the built jar instead of the source.
set -euo pipefail
root=$(cd "$(dirname "$0")/.." && pwd)
loader=${1:-fabric}
[ $# -gt 0 ] && shift
# 1.21.1 runs on Java 21; use this machine's copy when it has one (CI sets JAVA_HOME itself).
if [ -x /usr/lib/jvm/java-21-openjdk-amd64/bin/java ]; then export JAVA_HOME=/usr/lib/jvm/java-21-openjdk-amd64; fi
export LIBGL_ALWAYS_SOFTWARE=1 GALLIUM_DRIVER=llvmpipe

task=runClientTest
runs=$root/$loader/runs/clienttest
if [ -n "${SHIPPED:-}" ]; then
  task=runShippedClientTest
  [ "$loader" = neoforge ] && runs=$root/$loader/runs/shipped
fi
mkdir -p "$runs"
printf 'onboardAccessibility:false\npauseOnLostFocus:false\ntutorialStep:none\nguiScale:2\nrenderDistance:4\nmaxFps:260\nenableVsync:false\nsoundCategory_master:0.0\n' > "$runs/options.txt"

cd "$root"
xvfb-run -a -s "-screen 0 1280x720x24 +extension GLX +render -noreset" ./gradlew ":$loader:$task" --console=plain "$@"
echo "Screenshots: $runs/screenshots/"
