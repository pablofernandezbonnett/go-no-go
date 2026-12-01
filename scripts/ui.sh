#!/bin/sh
set -eu

script_dir=$(CDPATH= cd -- "$(dirname "$0")" && pwd)
repo_root=$(CDPATH= cd -- "$script_dir/.." && pwd)

usage() {
  echo "Usage: ./scripts/ui.sh {ops-ui|reports-ui} {pub|analyze|serve|clean|build} [args...]" >&2
  exit 2
}

[ "$#" -ge 2 ] || usage

case "$1" in
  ops-ui) app_dir="$repo_root/services/engine/ops-ui" ;;
  reports-ui) app_dir="$repo_root/apps/reports-ui" ;;
  *) usage ;;
esac

case "$2" in
  pub|analyze) tool=dart ;;
  serve|clean|build) tool=jaspr ;;
  *) usage ;;
esac

if [ "$(uname -s)" = Darwin ]; then
  sdk_bin="${HOME:-}/Library/Application Support/Dart/sdks/3.13.7/bin"
  if [ -x "$sdk_bin/dart" ]; then
    # Jaspr locates Dart on PATH. This change applies only to this process.
    export PATH="$sdk_bin:$PATH"
  fi
fi

case "$(dart --version 2>&1)" in
  "Dart SDK version: 3.13."*) ;;
  *)
    echo "The UI toolchain requires Dart 3.13.x. See docs/quickstart.md." >&2
    exit 1
    ;;
esac

cd "$app_dir"
shift
exec "$tool" "$@"
