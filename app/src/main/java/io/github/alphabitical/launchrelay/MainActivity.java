package io.github.alphabitical.launchrelay;

import android.app.Activity;
import android.app.AlertDialog;
import android.os.Bundle;
import android.text.InputFilter;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Spinner;
import android.widget.TextView;

import java.util.List;

import launchrelay.core.LaunchMapping;
import launchrelay.core.LaunchRequest;

public final class MainActivity extends Activity {
    private MappingStore store;
    private LinearLayout content;
    private TextView status;
    private Button add;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        store = new MappingStore(this);
        render();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (content != null) {
            refresh();
        }
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }

    private TextView text(CharSequence value, int size) {
        TextView view = new TextView(this);
        view.setText(value);
        view.setTextSize(size);
        return view;
    }

    private Button button(int label, View.OnClickListener listener) {
        Button button = new Button(this);
        button.setText(label);
        button.setAllCaps(false);
        button.setMinHeight(dp(48));
        button.setOnClickListener(listener);
        return button;
    }

    private void render() {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(48), dp(24), dp(48), dp(24));

        LinearLayout header = new LinearLayout(this);
        header.setGravity(Gravity.CENTER_VERTICAL);
        TextView title = text(getString(R.string.app_name), 30);
        header.addView(title, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        add = button(R.string.add_mapping, view -> edit(null));
        header.addView(add);
        root.addView(header);
        root.addView(text(getString(R.string.settings_description), 16));
        status = text("", 15);
        status.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE);
        status.setPadding(0, dp(8), 0, dp(4));
        root.addView(status);

        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        scroll.addView(content);
        root.addView(scroll, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1));
        setContentView(root);
        refresh();
        add.requestFocus();
    }

    private void refresh() {
        content.removeAllViews();
        List<LaunchMapping> mappings = store.list();
        List<TargetLauncher.Target> targets = TargetLauncher.discover(this);
        add.setEnabled(mappings.size() < LaunchMapping.MAX_MAPPINGS);
        if (mappings.isEmpty()) {
            TextView empty = text(getString(R.string.empty_mappings), 20);
            empty.setPadding(0, dp(24), 0, 0);
            content.addView(empty);
            return;
        }
        for (LaunchMapping mapping : mappings) {
            TargetLauncher.Target target = targets.stream()
                    .filter(item -> item.packageName.equals(mapping.packageName))
                    .findFirst().orElse(null);
            LinearLayout row = new LinearLayout(this);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setPadding(0, dp(10), 0, dp(10));

            LinearLayout info = new LinearLayout(this);
            info.setOrientation(LinearLayout.VERTICAL);
            String name = target == null ? mapping.packageName : target.label;
            info.addView(text(name, 22));
            info.addView(text(LaunchRequest.PREFIX + mapping.alias, 16));
            info.addView(text(getString(!mapping.enabled ? R.string.disabled
                    : target == null ? R.string.unavailable : R.string.enabled), 14));
            row.addView(info, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));

            Button test = button(R.string.test_launch, view -> {
                if (!TargetLauncher.launch(this, mapping.packageName)) {
                    status.setText(R.string.launch_unavailable);
                } else {
                    status.setText(R.string.launch_requested);
                }
            });
            test.setEnabled(mapping.enabled && target != null);
            row.addView(test);
            row.addView(button(R.string.edit_mapping, view -> edit(mapping)));
            row.addView(button(R.string.remove_mapping, view -> remove(mapping)));
            content.addView(row);
        }
    }

    private void edit(LaunchMapping original) {
        List<TargetLauncher.Target> targets = TargetLauncher.discover(this);
        if (original != null && targets.stream().noneMatch(
                item -> item.packageName.equals(original.packageName))) {
            targets.add(0, new TargetLauncher.Target(original.packageName,
                    getString(R.string.unavailable)));
        }
        if (targets.isEmpty()) {
            status.setText(R.string.no_apps);
            return;
        }
        LinearLayout fields = new LinearLayout(this);
        fields.setOrientation(LinearLayout.VERTICAL);
        fields.setPadding(dp(24), dp(8), dp(24), dp(8));
        fields.addView(text(getString(R.string.choose_app), 16));
        Spinner apps = new Spinner(this, Spinner.MODE_DIALOG);
        ArrayAdapter<TargetLauncher.Target> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, targets);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        apps.setAdapter(adapter);
        apps.setContentDescription(getString(R.string.choose_app));
        fields.addView(apps);
        fields.addView(text(getString(R.string.alias_label), 16));
        EditText alias = new EditText(this);
        alias.setSingleLine(true);
        alias.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
        alias.setFilters(new InputFilter[]{new InputFilter.LengthFilter(32)});
        alias.setHint(R.string.alias_hint);
        alias.setContentDescription(getString(R.string.alias_label));
        fields.addView(alias);
        CheckBox enabled = new CheckBox(this);
        enabled.setText(R.string.enabled);
        enabled.setChecked(original == null || original.enabled);
        fields.addView(enabled);
        fields.addView(text(getString(R.string.alias_help), 14));
        if (original != null) {
            alias.setText(original.alias);
            for (int i = 0; i < targets.size(); i++) {
                if (targets.get(i).packageName.equals(original.packageName)) {
                    apps.setSelection(i);
                    break;
                }
            }
        }
        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle(original == null ? R.string.add_mapping : R.string.edit_mapping)
                .setView(fields)
                .setNegativeButton(R.string.cancel, null)
                .setPositiveButton(R.string.save, null)
                .create();
        dialog.setOnShowListener(ignored -> {
            apps.requestFocus();
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(view -> {
                String value = alias.getText().toString();
                String previous = original == null ? null : original.alias;
                if (!LaunchRequest.isAlias(value)) {
                    alias.setError(getString(R.string.alias_help));
                    alias.requestFocus();
                    return;
                }
                if (!store.canSave(previous, value)) {
                    alias.setError(getString(R.string.duplicate_alias));
                    alias.requestFocus();
                    return;
                }
                TargetLauncher.Target selected = (TargetLauncher.Target) apps.getSelectedItem();
                if (selected == null) {
                    return;
                }
                LaunchMapping mapping = new LaunchMapping(value, selected.packageName, enabled.isChecked());
                if (!store.save(previous, mapping)) {
                    alias.setError(getString(R.string.save_failed));
                    return;
                }
                dialog.dismiss();
                refresh();
                status.setText(getString(R.string.saved_uri, LaunchRequest.PREFIX + value));
                add.requestFocus();
            });
        });
        dialog.show();
    }

    private void remove(LaunchMapping mapping) {
        new AlertDialog.Builder(this)
                .setTitle(R.string.remove_mapping)
                .setMessage(getString(R.string.remove_confirmation, mapping.alias))
                .setNegativeButton(R.string.cancel, null)
                .setPositiveButton(R.string.remove_mapping, (dialog, which) -> {
                    status.setText(store.remove(mapping.alias) ? R.string.removed : R.string.save_failed);
                    refresh();
                    add.requestFocus();
                }).show();
    }
}
