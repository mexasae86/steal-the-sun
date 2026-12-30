#!/usr/bin/env bash
# Собирает mods/sts_researchd_sync-<версия>.jar. Нужен JDK 21.
# Использование: build.sh <папка клиента или сервера NeoForge 1.21.1 с libraries/ и mods/> [еще папка с библиотеками ...]
set -euo pipefail
cd "$(dirname "$0")"
version=$(sed -n 's/^version = "\(.*\)"/\1/p' res/META-INF/neoforge.mods.toml)
cp=$(find -L "$@" \( -name 'sponge-mixin-*.jar' -o -name 'loader-4*.jar' -o -name 'researchd-*.jar' -o -iname 'portingdeadlibs-*.jar' -o -name 'tacz-neoforge-*.jar' -o -name 'sophisticatedcore-*.jar' \
  -o -name 'client-1.21.1-*-srg.jar' -o -name 'server-1.21.1-*-srg.jar' -o -name 'neoforge-21.1.*-universal.jar' -o -name 'neoforge-21.1.*-server.jar' -o -name 'neoforge-21.1.*-client.jar' -o -name 'datafixerupper-*.jar' -o -name 'brigadier-*.jar' -o -name 'netty-buffer-*.jar' -o -name 'netty-common-*.jar' -o -name 'joml-*.jar' -o -name 'bus-8*.jar' -o -name 'mergetool-*.jar' \) -print \
  | awk '/neoforge-/ {print; next} {rest = rest $0 "\n"} END {printf "%s", rest}' | tr '\n' ':') # пропатченные классы NeoForge раньше ванильных
out=$(mktemp -d)
trap 'rm -rf "$out"' EXIT
javac -proc:none --release 21 -cp "$cp" -d "$out" $(find src -name '*.java')
cp -r res/. "$out"
jar --create --file "../../mods/sts_researchd_sync-$version.jar" -C "$out" .
echo "mods/sts_researchd_sync-$version.jar"
