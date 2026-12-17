# LaunchRelay

A small Android TV app that lets Home Assistant open other apps using custom links.

The Android TV Remote integration works well for navigation and playback controls, but launching an app by its package name doesn't always work. LaunchRelay gives each app a short alias, then opens it using Android's TV launcher interface. It works with sideloaded apps too, as long as they provide an Android TV launcher activity.

No ADB, root access, server, or additional Home Assistant integration required. LaunchRelay doesn't request any Android permissions.

## Getting started

You'll need an Android TV or Google TV device (Android 8.0 or later) and Home Assistant's [Android TV Remote integration](https://www.home-assistant.io/integrations/androidtv_remote/) set up.

1. Install the release APK on your TV using your preferred sideloading method.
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

The aliases are configured independently on each TV. You might use `jellyfin`, `smarttube` and `spotify` on one TV and completely different apps on another. Nothing is hardcoded in the APK.

See the [Home Assistant guide](docs/home-assistant.md) for dashboard examples and troubleshooting.

## How it works

Android TV Remote delivers the link to LaunchRelay. LaunchRelay looks up the alias in its local list, resolves the installed app's TV launcher activity and opens it. The dispatch activity is translucent and finishes once the launch request has been made.

Aliases must start with a lowercase letter and can contain lowercase letters, digits and hyphens (up to 32 characters). Unknown or disabled aliases don't launch anything. No query parameters, arbitrary package names or intent extras are passed through.

## Compatibility

The minimum SDK is 26 (Android 8.0). That is a build requirement, not a guarantee that every TV or remote service version supports custom links.

The development build was tested on a Google TV Streamer with Jellyfin, SmartTube and Twitch. Version 1.0.0 has been installed on a Google TV Streamer and Chromecast with Google TV (HD); full physical acceptance of the permanent build is still in progress. Phone-only apps are not listed by the picker.

## Building

See [building from source](docs/build.md) for the toolchain, tests and signing notes.

## Security

There is no listening port or background service. Any local application able to invoke LaunchRelay can request one of your enabled aliases, so don't treat the URL as a password or an authenticated command. The app does not accept remote changes to mappings.

[Security details](docs/security.md) Â· [Changelog](CHANGELOG.md)
