package org.telegram.utils;

import android.app.Activity;
import android.content.DialogInterface;
import android.util.TypedValue;
import android.view.KeyEvent;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.LocaleController;
import org.telegram.messenger.R;
import org.telegram.ui.ActionBar.AlertDialog;
import org.telegram.ui.ActionBar.Theme;
import org.telegram.ui.Cells.CheckBoxCell;
import org.telegram.ui.Components.LayoutHelper;
import org.telegram.utils.settings.SharedSettings;

/** Mandatory Terms of Service gate displayed before using BenchGram. */
public final class BenchGramTermsHelper {

    private static AlertDialog activeDialog = null;

    private BenchGramTermsHelper() {
    }

    public static void showIfNeeded(Activity activity) {
        if (activity == null || activity.isFinishing() || SharedSettings.benchGramTermsAccepted.get()) {
            return;
        }
        if (activeDialog != null && activeDialog.isShowing()) {
            return;
        }
        showDialog(activity, true, null);
    }

    public static void showReadOnly(Activity activity, Theme.ResourcesProvider resourcesProvider) {
        if (activity == null || activity.isFinishing()) {
            return;
        }
        showDialog(activity, false, resourcesProvider);
    }

    private static void showDialog(Activity activity, boolean mandatory, Theme.ResourcesProvider resourcesProvider) {
        LinearLayout container = new LinearLayout(activity);
        container.setOrientation(LinearLayout.VERTICAL);

        ScrollView scrollView = new ScrollView(activity);
        TextView bodyView = new TextView(activity);
        bodyView.setText(LocaleController.getString(R.string.BenchGramTermsBody));
        bodyView.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 14);
        bodyView.setLineSpacing(AndroidUtilities.dp(2), 1.0f);
        bodyView.setTextColor(Theme.getColor(Theme.key_dialogTextBlack, resourcesProvider));
        int padH = AndroidUtilities.dp(22);
        int padV = AndroidUtilities.dp(8);
        bodyView.setPadding(padH, padV, padH, padV);
        scrollView.addView(bodyView, LayoutHelper.createFrame(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT));
        container.addView(scrollView, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, AndroidUtilities.dp(290)));

        CheckBoxCell checkBoxCell = mandatory ? new CheckBoxCell(activity, 1, 21, resourcesProvider) : null;
        if (checkBoxCell != null) {
            checkBoxCell.setBackground(Theme.getSelectorDrawable(false));
            checkBoxCell.setText(LocaleController.getString(R.string.BenchGramTermsAgree), "", false, false);
            checkBoxCell.setMultiline(true);
            container.addView(checkBoxCell, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 8, 0, 0));
        }

        AlertDialog.Builder builder = new AlertDialog.Builder(activity, resourcesProvider);
        builder.setTitle(LocaleController.getString(R.string.BenchGramTermsTitle));
        builder.setView(container);

        if (mandatory) {
            builder.setCancelable(false);
            builder.setPositiveButton(LocaleController.getString(R.string.BenchGramTermsAccept), (dialog, which) -> {
                if (checkBoxCell != null && checkBoxCell.isChecked()) {
                    SharedSettings.benchGramTermsAccepted.set(true);
                    dialog.dismiss();
                    activeDialog = null;
                }
            });
            builder.setNegativeButton(LocaleController.getString(R.string.BenchGramTermsDecline), (dialog, which) -> {
                activeDialog = null;
                dialog.dismiss();
                activity.finishAffinity();
            });
        } else {
            builder.setPositiveButton(LocaleController.getString(R.string.OK), null);
        }

        AlertDialog dialog = builder.create();
        if (mandatory) {
            dialog.setCancelable(false);
            dialog.setCanceledOnTouchOutside(false);
            dialog.setDismissDialogByButtons(false);
            dialog.setOnKeyListener((d, keyCode, event) -> keyCode == KeyEvent.KEYCODE_BACK);
            dialog.setOnShowListener(d -> {
                View posBtn = dialog.getButton(DialogInterface.BUTTON_POSITIVE);
                if (posBtn != null && checkBoxCell != null) {
                    posBtn.setEnabled(false);
                    posBtn.setAlpha(0.4f);
                    checkBoxCell.setOnClickListener(v -> {
                        boolean next = !checkBoxCell.isChecked();
                        checkBoxCell.setChecked(next, true);
                        posBtn.setEnabled(next);
                        posBtn.setAlpha(next ? 1.0f : 0.4f);
                    });
                }
            });
            activeDialog = dialog;
        }
        dialog.show();
    }
}
