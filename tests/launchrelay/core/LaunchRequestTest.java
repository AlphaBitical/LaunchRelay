package launchrelay.core;

import java.util.Optional;

public final class LaunchRequestTest {
    private static int assertions;

    public static void main(String[] args) {
        accepts("launchrelay://launch/jellyfin", "jellyfin");
        accepts("launchrelay://launch/smarttube", "smarttube");
        accepts("launchrelay://launch/twitch", "twitch");
        accepts("launchrelay://launch/a", "a");
        accepts("launchrelay://launch/a1-b2", "a1-b2");
        accepts("launchrelay://launch/" + "a".repeat(32), "a".repeat(32));

        String[] invalid = {
            null, "", "launchrelay://launch/", "launchrelay://launch",
            "launchrelay://launch/1abc", "launchrelay://launch/-abc",
            "launchrelay://launch/a_b", "launchrelay://launch/A",
            "launchrelay://launch/é", "launchrelay://launch/abc ",
            " launchrelay://launch/abc", "launchrelay://launch/abc\n",
            "launchrelay://launch/abc/def", "launchrelay://launch/abc/",
            "launchrelay://launch/../abc", "launchrelay://launch/%61bc",
            "launchrelay://launch/a%2Fb", "launchrelay://launch/abc?target=other",
            "launchrelay://launch/abc#fragment", "launchrelay://launch:80/abc",
            "launchrelay://user@launch/abc", "launchrelay://launch.evil/abc",
            "LaunchRelay://launch/abc", "launchrelay://LAUNCH/abc",
            "launchrelay:/launch/abc", "launchrelay:launch/abc",
            "intent://launch/abc#Intent;end", "market://launch?id=abc",
            "https://launch/abc", "launchrelay://launch/" + "a".repeat(33),
            "launchrelay://launch/" + "a".repeat(4096)
        };
        for (String value : invalid) {
            expect(Optional.empty(), LaunchRequest.parse(value), "invalid request");
        }
        System.out.println("Passed " + assertions + " launch request cases.");
    }

    private static void accepts(String uri, String alias) {
        expect(Optional.of(alias), LaunchRequest.parse(uri), uri);
    }

    private static void expect(Optional<String> expected, Optional<String> actual, String message) {
        assertions++;
        if (!expected.equals(actual)) {
            throw new AssertionError(message + ": expected " + expected + ", got " + actual);
        }
    }
}
