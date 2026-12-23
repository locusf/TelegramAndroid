#!/usr/bin/env bash
set -euo pipefail

: "${FDROID_KEYSTORE_BASE64:?Missing F-Droid signing keystore}"
: "${FDROID_STORE_PASSWORD:?Missing F-Droid signing password}"
: "${RUNNER_TEMP:?Missing runner temporary directory}"

app=io.github.locusf.quietchat
url=https://locusf.github.io/TelegramAndroid/fdroid/repo
apk="$PWD/QuietChat.apk"
site="$PWD/_site/fdroid"
work=$(mktemp -d "$RUNNER_TEMP/quietchat-fdroid.XXXXXX")
trap 'rm -f -- "$work/repo.p12"' EXIT
umask 077
printf '%s' "$FDROID_KEYSTORE_BASE64" | base64 --decode > "$work/repo.p12"
unset FDROID_KEYSTORE_BASE64

apksigner verify "$apk"
package=$(aapt dump badging "$apk" | sed -n '/^package: /p')
if [[ "$package" != "package: name='$app' "* ]]; then
    echo 'Expected the signed QuietChat Android package.' >&2
    exit 1
fi
code=$(sed -n "s/.*versionCode='\([0-9]*\)'.*/\1/p" <<< "$package")
version=$(sed -n "s/.*versionName='\([0-9.]*\)'.*/\1/p" <<< "$package")
if [[ ! "$code" =~ ^[1-9][0-9]*$ || ! "$version" =~ ^[0-9]+\.[0-9]+\.[0-9]+\.[0-9]+$ ]]; then
    echo 'Invalid QuietChat APK version metadata.' >&2
    exit 1
fi
digest=$(sha256sum "$apk" | cut -d' ' -f1)
install -m 644 TMessagesProj/src/main/res/mipmap-xxxhdpi/ic_launcher.png "$work/icon.png"
cd "$work"
cat > config.yml <<EOF
repo_url: $url
repo_name: QuietChat
repo_description: Unofficial Forkgram builds with local ignore and direct reply filtering.
repo_icon: icon.png
repo_keyalias: fdroid
keystore: repo.p12
keystorepass: {env: FDROID_STORE_PASSWORD}
keypass: {env: FDROID_STORE_PASSWORD}
EOF
umask 022
mkdir -p "$site"
mkdir metadata repo
install -m 644 "$apk" "repo/${app}_${code}.apk"
cat > "metadata/$app.yml" <<EOF
Name: QuietChat
Summary: Chat on Telegram with a device-local ignore list
Description: Hide messages from selected users and direct replies to them without blocking anyone.
Categories: [Internet]
AntiFeatures: [NonFreeNet]
License: GPL-2.0-or-later
SourceCode: https://github.com/locusf/TelegramAndroid/tree/$GITHUB_SHA
CurrentVersion: '$version'
CurrentVersionCode: $code
EOF
fdroid update
test -s repo/index-v1.jar
test -s repo/index.png
fingerprint=$(keytool -exportcert -alias fdroid -keystore repo.p12 -storepass:env FDROID_STORE_PASSWORD |
    sha256sum | cut -d' ' -f1 | tr '[:lower:]' '[:upper:]')
/usr/bin/python3 - "$fingerprint" <<'PY'
import hashlib
import sys
from pathlib import Path
from fdroidserver import common, index

common.read_config()
entry, _, _ = index.get_index_from_jar("repo/entry.jar", sys.argv[1])
if entry["index"]["sha256"] != hashlib.sha256(Path("repo/index-v2.json").read_bytes()).hexdigest():
    sys.exit("F-Droid repository index does not match its signed entry")
PY
jq -e --arg app "$app" --arg digest "$digest" --arg url "$url" --argjson code "$code" '
    .repo.address == $url and (.packages | keys) == [$app] and
    .packages[$app].versions[$digest].manifest.versionCode == $code
' repo/index-v2.json
grep -Fq "$url?fingerprint=$fingerprint" repo/index.html
mv repo "$site/"
printf 'Add QuietChat in F-Droid: %s?fingerprint=%s\n' "$url" "$fingerprint" >> "$GITHUB_STEP_SUMMARY"
