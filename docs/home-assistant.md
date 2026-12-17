# Using LaunchRelay with Home Assistant

## Pair the TV

Add the [Android TV Remote integration](https://www.home-assistant.io/integrations/androidtv_remote/) and complete the pairing prompt. Use its **media player** entity, not the entity from Google Cast or another integration.

Install LaunchRelay and add a mapping on the TV. The app has no default mappings. Choose an installed TV app, enter a short alias, and save it with Enabled checked.

## Try a launch

Open Developer Tools > Actions in Home Assistant, switch to YAML mode and run:

```yaml
action: media_player.play_media
target:
  entity_id: media_player.my_tv
data:
  media_content_type: url
  media_content_id: launchrelay://launch/jellyfin
```

The TV should be awake. Check the actual screen, or the Android TV Remote entity's current activity. Home Assistant accepting the action does not by itself mean the app opened.

## Dashboard button

A standard dashboard button is enough. Add this as a manual card and replace the entity ID and alias:

```yaml
type: button
name: Jellyfin
icon: mdi:jellyfin
show_state: false
tap_action:
  action: perform-action
  perform_action: media_player.play_media
  target:
    entity_id: media_player.my_tv
  data:
    media_content_type: url
    media_content_id: launchrelay://launch/jellyfin
```

For another app, change the name, icon and final part of the URI. The same alias can map to different installed packages on different TVs. There is no need to rebuild LaunchRelay.

## Scripts and automations

Add the same media_player.play_media action to a script or automation. If the TV may be asleep, wake it with the existing Android TV Remote integration and wait for it to become available before requesting the launch. LaunchRelay itself does not turn a TV on or start playback.

## Troubleshooting

**The app is missing from the picker.** Check that it is installed and enabled, and that it has an Android TV launcher entry. LaunchRelay intentionally excludes phone-only launchers.

**Nothing opens.** Test the mapping from LaunchRelay first. Check the alias spelling, Enabled checkbox, TV power state and correct media player entity. Use media_content_type: url (not app). If local Test works but Home Assistant does not, the remote service may not deliver custom schemes on that device.

**Android asks which app to use.** Remove any older prototype installation or other conflicting handler for the same custom scheme. The prototype package was launchrelay.prototype; the permanent application is io.github.alphabitical.launchrelay.

**An update won't install.** Android requires the same package identity and signing certificate for in-place updates. Use the official signed build. A debug build or the old prototype is not an in-place upgrade. Uninstalling deletes the mappings, so note them down first.

**The mapping stops working after an app update.** Open LaunchRelay and choose the installed app again if its package changed.

When reporting a problem, include the TV model, Android version, Android TV Remote integration version, LaunchRelay version, and whether the local Test button works. Don't include access tokens, private IP addresses or other sensitive configuration.
