# Security model

LaunchRelay exposes a foreground Android activity, not a network service. Any local application capable of invoking the exported activity may request a configured, enabled alias. Home Assistant's paired remote transport does not authenticate every possible caller on the TV.

- Only canonical `launchrelay://launch/<alias>` links are accepted. No query parameters, extras, encoded paths, commands, arbitrary intents or caller-selected activities are forwarded.
- Mappings are created, edited, enabled/disabled and removed through the local configuration UI. No incoming intent changes mapping data. A clean install has no mappings. Preferences are private to the app; invalid records fail closed. The 1.0.0 candidate is non-debug and release-signed; no independent audit is claimed.
- The app queries MAIN/LEANBACK_LAUNCHER activities, excludes itself and obtains a fresh explicit TV launch intent from PackageManager. It checks the resolved package, enabled/exported activity and enabled application; an absent or unavailable app produces an error, not another launch. No broad package visibility or normal phone-only launcher fallback.
- The transparent dispatch window still waits for focus before launching. The theme was accepted on a Google TV Streamer in the development build. If Android will not reliably launch from this theme on other hardware, use the proven opaque foreground activity rather than bypassing OS restrictions.
- No Android permissions, background listener/service, Accessibility, Notification Access, storage or network permissions are declared. Backups and device-transfer extraction are disabled for mapping data using the legacy and modern manifest rules.

Limits: custom-scheme links are not cryptographically authenticated and another installed app can register the same scheme. Mapping targets are user-selected package identities, not publisher certificate allowlists. Do not use this mechanism for privileged commands or sensitive actions. Verify the final non-debug release manifest/signature and actual device behaviour before distribution.
