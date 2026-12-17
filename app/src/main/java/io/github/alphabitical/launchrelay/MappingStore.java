package io.github.alphabitical.launchrelay;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import launchrelay.core.LaunchMapping;

final class MappingStore {
    private final SharedPreferences preferences;
    private final String self;

    MappingStore(Context context) {
        preferences = context.getSharedPreferences("launch_mappings", Context.MODE_PRIVATE);
        self = context.getPackageName();
    }

    List<LaunchMapping> list() {
        List<LaunchMapping> result = new ArrayList<>();
        for (Map.Entry<String, ?> entry : new TreeMap<>(preferences.getAll()).entrySet()) {
            LaunchMapping.decode(entry.getKey(), entry.getValue())
                    .filter(mapping -> !self.equals(mapping.packageName))
                    .ifPresent(result::add);
        }
        return result;
    }

    boolean canSave(String previous, String alias) {
        return LaunchMapping.canSave(preferences.getAll(), previous, alias);
    }

    boolean save(String previous, LaunchMapping mapping) {
        if (self.equals(mapping.packageName) || !canSave(previous, mapping.alias)) {
            return false;
        }
        SharedPreferences.Editor editor = preferences.edit();
        if (previous != null && !previous.equals(mapping.alias)) {
            editor.remove(previous);
        }
        return editor.putString(mapping.alias, mapping.encode()).commit();
    }

    boolean remove(String alias) {
        return preferences.edit().remove(alias).commit();
    }

    String resolve(String request) {
        return LaunchMapping.resolve(preferences.getAll(), request, self).orElse(null);
    }
}
