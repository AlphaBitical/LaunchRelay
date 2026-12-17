package launchrelay.core;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

public final class LaunchMappingTest {
    private static int assertions;

    public static void main(String[] args) {
        String self = "launchrelay.prototype";
        String pkg = "org.example.tv";
        Map<String, Object> data = new HashMap<>();
        expect(true, LaunchMapping.canSave(data, null, "movies"));
        LaunchMapping mapping = new LaunchMapping("movies", pkg, true);
        data.put(mapping.alias, mapping.encode());
        expect("1:" + pkg, mapping.encode());
        expect(Optional.of(pkg), LaunchMapping.resolve(data, "launchrelay://launch/movies", self));
        expect(false, LaunchMapping.canSave(data, null, "movies"));
        expect(true, LaunchMapping.canSave(data, "movies", "movies"));
        expect(true, LaunchMapping.canSave(data, "movies", "films"));
        expect(false, LaunchMapping.canSave(data, "missing", "films"));
        data.put("films", "1:org.other.tv");
        expect(false, LaunchMapping.canSave(data, "movies", "films"));
        expect(false, LaunchMapping.canSave(data, "movies", "bad/alias"));
        data.put("movies", new LaunchMapping("movies", pkg, false).encode());
        expect(Optional.empty(), LaunchMapping.resolve(data, "launchrelay://launch/movies", self));
        data.put("movies", "1:" + self);
        expect(Optional.empty(), LaunchMapping.resolve(data, "launchrelay://launch/movies", self));
        for (Object bad : new Object[]{null, 1, "", "2:" + pkg, "1:", "1:bad/path", "1:org.example.tv?extra", "1:org..tv"}) {
            data.put("movies", bad);
            expect(Optional.empty(), LaunchMapping.resolve(data, "launchrelay://launch/movies", self));
        }
        data.put("movies", "1:" + pkg);
        expect(Optional.empty(), LaunchMapping.resolve(data, "launchrelay://launch/movies?enabled=1", self));
        expect(Optional.empty(), LaunchMapping.resolve(data, "launchrelay://launch/missing", self));
        data.remove("movies");
        expect(Optional.empty(), LaunchMapping.resolve(data, "launchrelay://launch/movies", self));
        data.clear();
        for (int i = 0; i < LaunchMapping.MAX_MAPPINGS; i++) {
            data.put("app" + i, "1:" + pkg);
        }
        expect(false, LaunchMapping.canSave(data, null, "new-app"));
        expect(true, LaunchMapping.canSave(data, "app0", "new-app"));
        expect(false, LaunchMapping.isPackageName("org.example.tv\n"));
        expect(true, LaunchMapping.isPackageName("com.Example.app_2"));
        System.out.println("Passed " + assertions + " mapping cases.");
    }

    private static void expect(Object expected, Object actual) {
        assertions++;
        if (!expected.equals(actual)) {
            throw new AssertionError("Expected " + expected + ", got " + actual);
        }
    }
}
