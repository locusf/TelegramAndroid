# QuietChat for Android

This unofficial Forkgram build installs as `io.github.locusf.quietchat`.
Only the configured production Telegram account can sign in or reopen a
session in a QuietChat build. Other accounts, test servers and signups are
not supported. Set `QUIETCHAT_OWNER_ID` to your numeric Telegram **user ID**,
not your phone number, username, GitHub ID or Telegram API ID. Use the same
value for the Flatpak. Changing it requires a new build. To find the ID
without a bot, export your account information as JSON in Telegram Desktop
and read `personal_information.user_id` in `result.json`. Keep the export private.

This controls account access in the unmodified app, not downloads. APKs
contain the Telegram API credentials and a hash of the owner ID. Someone
can inspect or change a public binary or build their own client.

Choose **Ignore locally** in a user's profile menu, or open **Fork Client
Settings > Privacy > Locally ignored users** and enter numeric user IDs
separated by commas, spaces or newlines. Remove an ID or select **Stop
ignoring locally** to restore the messages.

The list belongs to one account on this device and clears on logout. It hides
incoming messages and direct replies to ignored users, including their chat
list previews and notifications. Chat and topic rows subtract identified
ignored messages and direct replies from the unread count and @ badge.
Unloaded messages can still count until the app knows their senders.
Your own messages and other replies in the thread remain visible. This
does not block anyone, delete history, change server unread counts or filter
exports.

## Install via F-Droid

After the first deployment, open the [QuietChat repository](https://locusf.github.io/TelegramAndroid/fdroid/repo/)
and scan its QR code in **F-Droid > Settings > Repositories > Add**.
Alternatively, paste the URL including `?fingerprint=...` from the successful
GitHub Actions run summary. Verify the fingerprint, refresh F-Droid, then
install **QuietChat**. This is a self-hosted repository, not the official
F-Droid catalog. It serves the latest signed APK.

### Publish the F-Droid repository

Maintainer setup, once:

1. Complete steps 1 and 2 of [APK setup](#build-and-install-the-apk).
2. Set [Pages > Build and deployment > Source](https://github.com/locusf/TelegramAndroid/settings/pages)
   to **GitHub Actions**. Do not create a Jekyll workflow. If the `github-pages`
   environment restricts branches, allow `local-ignore`.
3. Create a **separate** F-Droid index signing key on your trusted Linux
   machine using the commands below. Keep the key and password backed up.
   Replacing the key changes the repository fingerprint.

```bash
(
  set -euo pipefail
  umask 077
  cd "$HOME/.quietchat-android"
  read -rsp 'New F-Droid keystore password: ' FDROID_STORE_PASSWORD
  echo
  export FDROID_STORE_PASSWORD
  keytool -genkeypair -alias fdroid -keyalg RSA -keysize 3072 -validity 10000 \
    -dname 'CN=QuietChat F-Droid' -keystore fdroid.p12 -storetype PKCS12 \
    -storepass:env FDROID_STORE_PASSWORD
  printf '%s' "$FDROID_STORE_PASSWORD" | gh secret set FDROID_STORE_PASSWORD -R locusf/TelegramAndroid
  base64 -w0 fdroid.p12 | gh secret set FDROID_KEYSTORE_BASE64 -R locusf/TelegramAndroid
)
```

Run [Fork Client](https://github.com/locusf/TelegramAndroid/actions/workflows/tandroid.yml)
from `local-ignore` in `verify` mode. With both F-Droid secrets set, each
new manual run assigns a higher Android version code and publishes the
signed APK, indexes and QR code **publicly** to GitHub Pages. With neither
secret set, it produces only the APK artifact. Pushes do not publish.

## Build and install the APK

1. Enable [Actions in the fork](https://github.com/locusf/TelegramAndroid/actions)
   if prompted. Add your own [Telegram app credentials](https://my.telegram.org/apps)
   as [repository Actions secrets](https://github.com/locusf/TelegramAndroid/settings/secrets/actions)
   named `APP_ID` and `APP_HASH`. Add `QUIETCHAT_OWNER_ID` in the same
   repository. The APK embeds the API credentials, and artifacts
   on a public repository can be downloaded by other GitHub users.
2. Set up the [dedicated Android signing key](#android-signing-key) once.
3. Open [Fork Client](https://github.com/locusf/TelegramAndroid/actions/workflows/tandroid.yml),
   select **Run workflow**, choose branch **local-ignore** and mode **verify**.
   This branch builds a separately signed APK without publishing to Telegram.
4. Download the **QuietChat** artifact from the completed run, extract the
   ZIP, and open **QuietChat.apk** on Android. Do not install the unsigned
   intermediate artifact. Sign in separately from Forkgram.

### Android signing key

Keep the same keystore and password for updates. On a trusted Linux machine
with the GitHub CLI signed in to the fork and a JDK installed, run once:

```bash
(
  set -euo pipefail
  umask 077
  mkdir "$HOME/.quietchat-android"
  cd "$HOME/.quietchat-android"
  read -rsp 'New keystore password (save it in your password manager): ' QUIETCHAT_STORE_PASSWORD
  echo
  export QUIETCHAT_STORE_PASSWORD
  keytool -genkeypair -alias quietchat -keyalg RSA -keysize 3072 -validity 10000 \
    -dname 'CN=QuietChat' -keystore quietchat.p12 -storetype PKCS12 \
    -storepass:env QUIETCHAT_STORE_PASSWORD
  printf '%s' "$QUIETCHAT_STORE_PASSWORD" | gh secret set QUIETCHAT_STORE_PASSWORD -R locusf/TelegramAndroid
  base64 -w0 quietchat.p12 | gh secret set QUIETCHAT_KEYSTORE_BASE64 -R locusf/TelegramAndroid
)
```

For a local build, follow [BUILDING.md](BUILDING.md), export `QUIETCHAT_OWNER_ID`
and pass `-PquietChat=true` and `-PCHECK_UPDATES=0` to
`:TMessagesProj_App:assembleAfatRelease`. Without `-PquietChat=true`, you
are building regular Forkgram, not an owner-locked QuietChat APK. Use your
own release keystore, not the upstream test key.

## Fork Client — Unofficial Telegram Messenger for Android
![image](https://raw.githubusercontent.com/Forkgram/TelegramAndroid/58938f6bbe4159b90c38d9b94c9a70d57bedf3e0/TMessagesProj/src/main/res/drawable-xxhdpi/ic_launcher.png)  
Fork Client is a fork of the official Telegram for Android application.  
[<img src="https://f-droid.org/badge/get-it-on.png"
      alt="Get it on F-Droid"
      height="80">](https://f-droid.org/app/org.forkgram.messenger)

![Build Status](https://travis-ci.org//Forkgram/TelegramAndroid.svg?branch=dev)
[![Github All Releases](https://img.shields.io/github/downloads/Forkgram/TelegramAndroid/total.svg)](https://github.com/Forkgram/TelegramAndroid/releases)

## Features:

- `Delete for everyone` option enabled by default.
- Removed pencil floating icon.
- Original message date for forwarded messages.
- Smaller header in the sidebar.
- Option to disable in-app camera.
- Option to keep unmuted unread chats right after pinned dialogs.
- See the correct full number of subscribers in groups/channels.
- Option to go to the first message of a chat.
- Quick share button for every media in private chats.
- Option to start recording video messages with the rear camera.
- Unlimited unarchived pinned chats (turns their sync off).
- Option to disable big emojis.
- Forward messages without quoting the original sender.
- Added a lot of self-destruct timer's options in secret chats.
  - Added 2, 3, 4, 5, 10, 15, 20, 30, 40 minutes.
  - Added 2, 3, 5, 8, 12, 16 hours.
  - Added 2, 3, 7 and 32 days.
- Tap on cloud GIF with pre-written text will send GIF with this text as caption.
- Tap on sticker with pre-written text will send both.
- Added upload date for profile photos.
- Added ability to see the profile info from the dialogs list via context menu.
- Added ability to see unread count when you want to mark as read multiple dialogs.
- Option to directly open the archive on pulldown
- PiP mode for YouTube's in-app player
- Added an option to show colored dots to quickly see when a person was last online  
  - Yellow dot: last seen 15 minutes ago or less  
  - Orange dot: last seen 30 minutes ago or less  
  - Red dot: last seen 60 minutes ago or less 

- Optional RSS podcasts in the chat list menu, with streaming in the native audio player and portable subscriptions and listening progress. Podcasts use direct HTTPS requests to feed and audio providers.

### Privacy Features:

- Hidden `Connecting to proxy...` string.
- Accounts names hidden from the side drawer.
- Menus to edit username/bio/name moved in the debug menu (two long tap on version section).
- Option to hide avatar/title of a chat from the dialogs list.
- Option to not send stickers information in photos.
- Some features are taken from the [Telegram FOSS](https://github.com/Telegram-FOSS-Team/Telegram-FOSS).

### Privacy:

Forkgram adds no telemetry, no analytics, no crash-reporting, and no third-party network endpoints on top of upstream Telegram for Android. All traffic goes only to Telegram's official servers.



## Downloads:
You can download binaries from Releases or from my [Telegram channel Forkgram](https://t.me/forkgram).

## Building instructions for Debian 13:
[BUILDING.md](BUILDING.md)
