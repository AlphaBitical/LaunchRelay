package launchrelay.core;

import java.util.Map;
import java.util.Optional;
import java.util.regex.Pattern;

public final class LaunchMapping {
    private static final Pattern PACKAGE = Pattern.compile(
            "[A-Za-z][A-Za-z0-9_]*(\\.[A-Za-z][A-Za-z0-9_]*)+");
    public static final int MAX_MAPPINGS = 64;

    public final String alias;
    public final String packageName;
    public final boolean enabled;

    public LaunchMapping(String alias, String packageName, boolean enabled) {
        if (!LaunchRequest.isAlias(alias) || !isPackageName(packageName)) {
            throw new IllegalArgumentException("Invalid launch mapping");
        }
        this.alias = alias;
        this.packageName = packageName;
        this.enabled = enabled;
    }

    public static boolean isPackageName(String value) {
        return value != null && value.length() <= 255 && PACKAGE.matcher(value).matches();
    }

    public String encode() {
        return (enabled ? "1:" : "0:") + packageName;
    }

    public static Optional<LaunchMapping> decode(String alias, Object value) {
        if (!(value instanceof String)) {
            return Optional.empty();
        }
        String stored = (String) value;
        if ((!stored.startsWith("1:") && !stored.startsWith("0:"))
                || !LaunchRequest.isAlias(alias) || !isPackageName(stored.substring(2))) {
            return Optional.empty();
        }
        return Optional.of(new LaunchMapping(alias, stored.substring(2), stored.charAt(0) == '1'));
    }

    public static boolean canSave(Map<String, ?> entries, String previous, String alias) {
        if (!LaunchRequest.isAlias(alias) || (previous != null && !entries.containsKey(previous))) {
            return false;
        }
        if (!alias.equals(previous) && entries.containsKey(alias)) {
            return false;
        }
        return previous != null || entries.size() < MAX_MAPPINGS;
    }

    public static Optional<String> resolve(Map<String, ?> entries, String request, String self) {
        return LaunchRequest.parse(request)
                .flatMap(alias -> decode(alias, entries.get(alias)))
                .filter(mapping -> mapping.enabled && !mapping.packageName.equals(self))
                .map(mapping -> mapping.packageName);
    }
}
