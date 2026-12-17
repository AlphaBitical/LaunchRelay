package launchrelay.core;

import java.util.Optional;
import java.util.regex.Pattern;

public final class LaunchRequest {
    public static final String PREFIX = "launchrelay://launch/";
    private static final Pattern ALIAS = Pattern.compile("[a-z][a-z0-9-]{0,31}");

    private LaunchRequest() {}

    public static boolean isAlias(String value) {
        return value != null && value.length() <= 32 && ALIAS.matcher(value).matches();
    }

    public static Optional<String> parse(String value) {
        if (value == null || !value.startsWith(PREFIX)
                || value.length() > PREFIX.length() + 32) {
            return Optional.empty();
        }
        String alias = value.substring(PREFIX.length());
        return isAlias(alias) ? Optional.of(alias) : Optional.empty();
    }
}
