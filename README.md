# LaunchRelay

A small Android TV app that lets Home Assistant open other apps using custom links.

The Android TV Remote integration works well for navigation and playback controls, but launching an app by its package name doesn't always work. LaunchRelay gives each app a short alias, then opens it using Android's TV launcher interface. It works with sideloaded apps too, as long as they provide an Android TV launcher activity.

No ADB, root access, server, or additional Home Assistant integration required. LaunchRelay doesn't request any Android permissions.

[Download LaunchRelay 1.0.0](https://github.com/AlphaBitical/LaunchRelay/releases/tag/v1.0.0)

## Screenshots

<p align="center">
  <img src="docs/screenshots/mappings.png" alt="LaunchRelay with Jellyfin, Live TV and VLC mappings" width="720">
  <br>
  <img src="docs/screenshots/add-mapping.png" alt="Adding a Live TV mapping with a custom alias" width="720">
</p>

LaunchRelay 1.0.0 running on the Android TV emulator (1080p, Android 16).

## Getting started

You'll need an Android TV or Google TV device (Android 8.0 or later) and Home Assistant's [Android TV Remote integration](https://www.home-assistant.io/integrations/androidtv_remote/) set up.

1. Download `launchrelay-1.0.0.apk` from [v1.0.0](https://github.com/AlphaBitical/LaunchRelay/releases/tag/v1.0.0) and sideload it on your TV.
2. Open LaunchRelay from the TV's apps screen.
3. Select **Add mapping**, pick an installed app, enter an alias (for example, `jellyfin`), and save it.
4. Select **Test** to make sure the app opens.
5. In Home Assistant, send the following action to the TV's Android TV Remote media player.

```yaml
action: media_player.play_media
target:
  entity_id: media_player.my_tv
data:
  media_content_type: url
  media_content_id: launchrelay://launch/jellyfin
```

Replace `media_player.my_tv` with your entity ID. You can use the same action in a dashboard button, script or automation.

The aliases are configured independently on each TV. You might use `jellyfin`, `smarttube` and `spotify` on one TV and completely different apps on another. No app mappings are bundled.

See the [Home Assistant guide](docs/home-assistant.md) for dashboard examples and troubleshooting.

## How it works

Android TV Remote delivers the link to LaunchRelay. LaunchRelay looks up the alias in its local list, resolves the installed app's TV launcher activity and opens it. The dispatch activity is translucent and finishes once the launch request has been made.

Aliases must start with a lowercase letter and can contain lowercase letters, digits and hyphens (up to 32 characters). Unknown or disabled aliases don't launch anything. No query parameters, arbitrary package names or intent extras are passed through.

## Compatibility

The minimum SDK is 26 (Android 8.0). That is a build requirement, not a guarantee that every TV or remote service version supports custom links.

Tested with Jellyfin, SmartTube and Twitch on a Google TV Streamer. The Android 16 TV emulator also successfully opened Jellyfin using a LaunchRelay link. Version 1.0.0 is also installed on a Chromecast with Google TV (HD), but launch testing on that device is not complete. Apps without a TV launcher activity won't appear in the picker.

## Building

See [building from source](docs/build.md) for the toolchain, tests and signing notes.

## Security

There is no listening port or background service. Any local application able to invoke LaunchRelay can request one of your enabled aliases, so don't treat the URL as a password or an authenticated command. The app does not accept remote changes to mappings.

[Security details](docs/security.md) | [Changelog](CHANGELOG.md)

## Licence

LaunchRelay's original source code and documentation, including version 1.0.0, are available under the [MIT License](LICENSE). The bundled Gradle wrapper retains its upstream Apache 2.0 licence; see [gradle/wrapper/LICENSE](gradle/wrapper/LICENSE).
