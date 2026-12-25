#!/usr/bin/env bash
# Opens the real game on a virtual display and saves a screenshot.
# For machines without a screen, such as cloud sessions.
# Usage: tools/screenshot.sh [picture.png] [seconds to wait once the game has loaded]
set -u
out="$(realpath -m "${1:-build/screenshot.png}")"
settle="${2:-20}"
log="${out%.png}.log"
cd "$(dirname "$0")/.." || exit 1
mkdir -p "$(dirname "$out")"
: >"$log"

export DISPLAY=":${SCREENSHOT_DISPLAY:-98}"
export SDL_VIDEO_FORCE_EGL=1 # without this, Minecraft 26.4 finds no usable display on Xvfb
XDG_RUNTIME_DIR="$(mktemp -d)"
export XDG_RUNTIME_DIR

Xvfb "$DISPLAY" -screen 0 1280x720x24 +extension GLX +render -noreset >/dev/null 2>&1 &
xvfb=$!
game=

descendants() { local child; for child in $(pgrep -P "$1"); do descendants "$child"; echo "$child"; done; }

stop_game() {
  [ -n "$game" ] || return 0
  local all
  all="$(descendants "$game") $game"
  kill $all 2>/dev/null
  sleep 2
  kill -9 $all 2>/dev/null # a hung game ignores the first signal
  wait "$game" 2>/dev/null
  game=
}
trap 'stop_game; kill "$xvfb" 2>/dev/null; rm -rf "$XDG_RUNTIME_DIR"' EXIT

loaded() { grep -q 'minecraft:textures/atlas/' "$log"; }

# The game has started but hasn't written anything for 30 seconds
hung() { grep -q '^> Task :runClient' "$log" && [ $(($(date +%s) - $(stat -c %Y "$log"))) -gt 30 ]; }

for attempt in 1 2 3; do
  ./gradlew --no-daemon --console=plain runClient >"$log" 2>&1 &
  game=$!
  until loaded || hung; do
    kill -0 "$game" 2>/dev/null || { echo "The game stopped early. End of $log:"; tail -20 "$log"; exit 1; }
    sleep 1
  done
  if loaded; then
    sleep "$settle"
    import -window root "$out" || exit 1
    echo "Saved $out"
    exit 0
  fi
  stop_game
  echo "The game hung while starting (try $attempt of 3). This happens now and then, see docs/DEV_NOTES.md."
done
exit 1
