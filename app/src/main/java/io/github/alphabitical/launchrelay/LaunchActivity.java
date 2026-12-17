package io.github.alphabitical.launchrelay;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.widget.FrameLayout;

public final class LaunchActivity extends Activity {
    private String target;
    private boolean pending;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Intent request = getIntent();
        if (request != null && Intent.ACTION_VIEW.equals(request.getAction())) {
            target = new MappingStore(this).resolve(request.getDataString());
        }
        setContentView(new FrameLayout(this));
        if (savedInstanceState != null) {
            finish();
        } else if (target == null) {
            showFailure(R.string.invalid_request);
        } else {
            pending = true;
        }
    }

    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);
        // Keep foreground dispatch: a transparent window is not a background-launch exemption.
        if (!hasFocus || !pending || isFinishing()) {
            return;
        }
        pending = false;
        if (TargetLauncher.launch(this, target)) {
            finish();
        } else {
            showFailure(R.string.launch_unavailable);
        }
    }

    private void showFailure(int message) {
        AlertDialog dialog = new AlertDialog.Builder(this, R.style.Theme_LaunchRelay_Dialog)
                .setTitle(R.string.app_name)
                .setMessage(message)
                .setPositiveButton(R.string.close, (ignored, which) -> finish())
                .create();
        dialog.setOnDismissListener(ignored -> finish());
        dialog.show();
    }
}
