#!/usr/bin/env bash
# Plays scenes in the real game on a virtual display and takes pictures of them.
# For machines without a screen, such as cloud sessions. On 4 cores, play at most two at the same time.
# Usage: tools/play.sh [scene.txt ...]     (without a scene: all of tools/scenes)
# The pictures end up in build/scene/screenshots, and what the game said in build/scene/game.log.
#
# A scene has one step per line, and # starts a comment:
#   world 1 survival   make a new world with this seed and game mode (commands are allowed)
#   wait 5             let the game run for 5 seconds, or longer if the land around isn't on the screen yet
#   look 90 20         turn to this yaw and pitch
#   turn 3             turn around for 3 seconds, like with the mouse
#   hold attack 3      hold a key for 3 seconds: attack, use, forward, sneak, jump, inventory, ...
#   hold use 0.1       one right-click. From 0.2 seconds on, Minecraft clicks again and again
#   down sneak         press a key and keep it down, for example while other keys are held
#   up sneak           let it go again
#   press j            press a key once: j, e, escape, tab, right, enter, ... This also works while a screen is open
#   mouse 640 360      move the mouse to this point of the picture, while a screen is open
#   click              click with the left mouse button there
#   click right        the same with the right button, which puts down only one item of a stack
#   window 640 480     change the size of the window. The next world starts with 1280 by 720 again
#   /time set noon     any command. If it changes something you want to see, put a wait after it
#   shot name          save a picture as name.png
#   tutorial           start Minecraft's tutorial from the beginning. Without this step it's switched off
#   leave              save the world and go back to the title screen
#   delete data/x.dat  delete a file of the world, after leaving it
#   open               open the world again
set -u
cd "$(dirname "$0")/.." || exit 1
[ $# -gt 0 ] || set -- tools/scenes/*.txt
game_dir=build/scene
log="$game_dir/game.log"
mkdir -p "$game_dir"
cat "$@" >"$game_dir/steps.txt" || exit 1
# Scenes wait for the land within 5 chunks of the player. Minecraft only sends all of it with a view distance of 6 or more
printf 'onboardAccessibility:false\npauseOnLostFocus:false\nguiScale:2\nrenderDistance:6\nsoundCategory_master:0.0\ntutorialStep:none\n' >"$game_dir/options.txt"

export DISPLAY=":${PLAY_DISPLAY:-98}"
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

# The game has started but hasn't written anything for 30 seconds
hung() { grep -q '^> Task :runScene' "$log" && [ $(($(date +%s) - $(stat -c %Y "$log"))) -gt 30 ]; }

for attempt in 1 2 3; do
  rm -rf "$game_dir/saves" "$game_dir/screenshots"
  : >"$log"
  ./gradlew --no-daemon --console=plain runScene >"$log" 2>&1 &
  game=$!
  while kill -0 "$game" 2>/dev/null && ! hung; do sleep 1; done
  if ! kill -0 "$game" 2>/dev/null; then
    wait "$game" || { echo "The game stopped with an error. End of $log:"; tail -30 "$log"; exit 1; }
    game=
    ls "$game_dir"/screenshots/*.png
    exit
  fi
  stop_game
  echo "The game hung (try $attempt of 3). This happens now and then, see docs/DEV_NOTES.md."
done
exit 1
