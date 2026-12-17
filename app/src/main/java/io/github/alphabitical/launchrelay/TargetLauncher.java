package io.github.alphabitical.launchrelay;

import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import launchrelay.core.LaunchMapping;

final class TargetLauncher {
    private TargetLauncher() {}

    static final class Target {
        final String packageName;
        final String label;

        Target(String packageName, String label) {
            this.packageName = packageName;
            this.label = label;
        }

        @Override
        public String toString() {
            return label + "  (" + packageName + ")";
        }
    }

    static List<Target> discover(Context context) {
        PackageManager packages = context.getPackageManager();
        Intent filter = new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LEANBACK_LAUNCHER);
        Map<String, Target> targets = new TreeMap<>();
        for (ResolveInfo result : packages.queryIntentActivities(filter, 0)) {
            if (result.activityInfo == null) {
                continue;
            }
            String name = result.activityInfo.packageName;
            if (targets.containsKey(name) || launchIntent(context, name) == null) {
                continue;
            }
            CharSequence label = result.activityInfo.applicationInfo.loadLabel(packages);
            targets.put(name, new Target(name, label.toString()));
        }
        List<Target> list = new ArrayList<>(targets.values());
        list.sort(Comparator.comparing((Target target) -> target.label, String.CASE_INSENSITIVE_ORDER)
                .thenComparing(target -> target.packageName));
        return list;
    }

    private static Intent launchIntent(Context context, String name) {
        if (!LaunchMapping.isPackageName(name) || context.getPackageName().equals(name)) {
            return null;
        }
        PackageManager packages = context.getPackageManager();
        Intent intent = packages.getLeanbackLaunchIntentForPackage(name);
        if (intent == null || intent.getComponent() == null
                || !name.equals(intent.getComponent().getPackageName())) {
            return null;
        }
        ResolveInfo resolved = packages.resolveActivity(intent, 0);
        if (resolved == null || resolved.activityInfo == null
                || !name.equals(resolved.activityInfo.packageName)
                || !resolved.activityInfo.enabled || !resolved.activityInfo.exported
                || !resolved.activityInfo.applicationInfo.enabled) {
            return null;
        }
        return intent;
    }

    static boolean launch(Activity activity, String name) {
        try {
            Intent intent = launchIntent(activity, name);
            if (intent == null) {
                return false;
            }
            activity.startActivity(intent);
            return true;
        } catch (ActivityNotFoundException | SecurityException exception) {
            return false;
        }
    }
}
