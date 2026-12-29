#!/usr/bin/env bash
# Собирает mods/sts_numismatics_fix-<версия>.jar. Нужен JDK 21.
# Использование: build.sh <папка клиента или сервера NeoForge 1.21.1 с libraries/ и mods/> [еще папка с библиотеками ...]
set -euo pipefail
cd "$(dirname "$0")"
version=$(sed -n 's/^version = "\(.*\)"/\1/p' res/META-INF/neoforge.mods.toml)
out=$(mktemp -d)
lib=$(mktemp -d)
trap 'rm -rf "$out" "$lib"' EXIT
# LangBuilder лежит в jar ponder, который вложен в jar Create
unzip -qoj "$(find -L "$@" -name 'create-1.21.1-*.jar' -print -quit)" 'META-INF/jarjar/ponder-*.jar' -d "$lib"
cp=$(find -L "$@" "$lib" \( -name 'sponge-mixin-*.jar' -o -name 'loader-4*.jar' -o -name 'ponder-*.jar' -o -name 'CreateNumismatics-*.jar' \
  -o -name 'client-1.21.1-*-srg.jar' -o -name 'server-1.21.1-*-srg.jar' -o -name 'neoforge-21.1.*-universal.jar' -o -name 'neoforge-21.1.*-server.jar' -o -name 'neoforge-21.1.*-client.jar' -o -name 'datafixerupper-*.jar' -o -name 'brigadier-*.jar' \) -print \
  | awk '/neoforge-/ {print; next} {rest = rest $0 "\n"} END {printf "%s", rest}' | tr '\n' ':') # пропатченные классы NeoForge раньше ванильных
javac -proc:none --release 21 -cp "$cp" -d "$out" $(find src -name '*.java')
cp -r res/. "$out"
jar --create --file "../../mods/sts_numismatics_fix-$version.jar" -C "$out" .
echo "mods/sts_numismatics_fix-$version.jar"
