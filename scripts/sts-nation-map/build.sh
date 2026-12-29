#!/usr/bin/env bash
# Собирает mods/sts_nation_map-<версия>.jar. Нужен JDK 21.
# Использование: build.sh <папка клиента или сервера NeoForge 1.21.1 с libraries/ и mods/> [еще папка с библиотеками ...]
set -euo pipefail
cd "$(dirname "$0")"
version=$(sed -n 's/^version = "\(.*\)"/\1/p' res/META-INF/neoforge.mods.toml)
out=$(mktemp -d)
lib=$(mktemp -d)
trap 'rm -rf "$out" "$lib"' EXIT
# xaerolib вложен в jar карты
unzip -qoj "$(find -L "$@" -name 'xaeroworldmap-*.jar' -print -quit)" 'META-INF/jarjar/xaerolib-*.jar' -d "$lib"
cp=$(find -L "$@" "$lib" \( -name 'xaerolib-*.jar' -o -name 'sponge-mixin-*.jar' -o -name 'loader-4*.jar' -o -name 'ftb-teams-*.jar' -o -name 'ftb-library-*.jar' -o -name 'xaeroworldmap-*.jar' -o -name 'bus-8*.jar' -o -name 'logging-1*.jar' -o -name 'slf4j-api-*.jar' -o -name 'authlib-*.jar' -o -name 'netty-*.jar' -o -name 'mergetool-*-api.jar' -o -name 'fastutil-*.jar' \
  -o -name 'client-1.21.1-*-srg.jar' -o -name 'server-1.21.1-*-srg.jar' -o -name 'neoforge-21.1.*-universal.jar' -o -name 'neoforge-21.1.*-server.jar' -o -name 'neoforge-21.1.*-client.jar' -o -name 'datafixerupper-*.jar' -o -name 'brigadier-*.jar' \) -print \
  | awk '/neoforge-/ {print; next} {rest = rest $0 "\n"} END {printf "%s", rest}' | tr '\n' ':') # пропатченные классы NeoForge раньше ванильных
javac -proc:none --release 21 -cp "$cp" -d "$out" $(find src -name '*.java')
cp -r res/. "$out"
jar --create --file "${OUT_DIR:-../../mods}/sts_nation_map-$version.jar" -C "$out" .
echo "mods/sts_nation_map-$version.jar"
