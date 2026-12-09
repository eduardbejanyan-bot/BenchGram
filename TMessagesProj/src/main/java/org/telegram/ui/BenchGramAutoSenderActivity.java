package org.telegram.ui;

import static org.telegram.messenger.LocaleController.formatString;
import static org.telegram.messenger.LocaleController.getString;

import android.content.Context;
import android.os.Bundle;
import android.text.Editable;
import android.text.InputType;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.ChatObject;
import org.telegram.messenger.LocaleController;
import org.telegram.messenger.MessagesController;
import org.telegram.messenger.MessagesStorage;
import org.telegram.messenger.R;
import org.telegram.messenger.UserConfig;
import org.telegram.messenger.UserObject;
import org.telegram.tgnet.TLRPC;
import org.telegram.ui.ActionBar.AlertDialog;
import org.telegram.ui.ActionBar.Theme;
import org.telegram.ui.Components.BulletinFactory;
import org.telegram.ui.Components.EditTextBoldCursor;
import org.telegram.ui.Components.LayoutHelper;
import org.telegram.ui.Components.NumberPicker;
import org.telegram.ui.Components.OutlineTextContainerView;
import org.telegram.ui.Components.RecyclerListView;
import org.telegram.ui.Components.UItem;
import org.telegram.ui.Components.UniversalAdapter;
import org.telegram.ui.Components.UniversalFragment;
import org.telegram.utils.BenchGramAutoSender;
import org.telegram.utils.settings.SharedSettings;

import java.util.ArrayList;

/** Native Telegram-styled screen for managing scheduled Auto-Sender rules. */
public class BenchGramAutoSenderActivity extends UniversalFragment {

    private static final int ID_MASTER_TOGGLE = 1;
    private static final int ID_ADD_RULE = 2;
    private static final int ID_RULE_BASE = 1000;

    private ArrayList<BenchGramAutoSender.AutoSendRule> currentRules = new ArrayList<>();
    private boolean resumed = false;

    private final Runnable refreshRunnable = new Runnable() {
        @Override
        public void run() {
            if (!resumed) return;
            if (listView != null && listView.adapter != null) {
                listView.adapter.update(false);
            }
            AndroidUtilities.runOnUIThread(this, 2000);
        }
    };

    @Override
    protected boolean useSimpleActionBar() {
        return true;
    }

    @Override
    public View createView(Context context) {
        setHasOwnBackground(true);
        fragmentView = super.createView(context);
        listView.setSections();
        listView.setSectionsDrawBackground(true);
        return fragmentView;
    }

    @Override
    protected RecyclerListView getListViewForSimpleGlass() {
        return listView;
    }

    @Override
    public boolean isSupportEdgeToEdge() {
        return true;
    }

    @Override
    protected CharSequence getTitle() {
        return getString(R.string.BenchGramManageAutoSender);
    }

    @Override
    public void onResume() {
        super.onResume();
        resumed = true;
        BenchGramAutoSender.setUiListener(() -> {
            if (resumed && listView != null && listView.adapter != null) {
                listView.adapter.update(true);
            }
        });
        if (listView != null && listView.adapter != null) {
            listView.adapter.update(false);
        }
        AndroidUtilities.cancelRunOnUIThread(refreshRunnable);
        AndroidUtilities.runOnUIThread(refreshRunnable, 2000);
    }

    @Override
    public void onPause() {
        super.onPause();
        resumed = false;
        BenchGramAutoSender.setUiListener(null);
        AndroidUtilities.cancelRunOnUIThread(refreshRunnable);
    }

    @Override
    protected void fillItems(ArrayList<UItem> items, UniversalAdapter adapter) {
        items.add(UItem.asHeader(getString(R.string.BenchGramAutoSender)));
        items.add(
            UItem.asCheck(ID_MASTER_TOGGLE, getString(R.string.BenchGramAutoSender))
                .setChecked(SharedSettings.benchGramAutoSender.get())
        );
        items.add(UItem.asShadow(getString(R.string.BenchGramAutoSenderInfo)));

        items.add(UItem.asButton(ID_ADD_RULE, R.drawable.msg_addbot, getString(R.string.BenchGramAddAutoSenderRule)).accent());

        currentRules = BenchGramAutoSender.getRules();
        items.add(UItem.asHeader(getString(R.string.BenchGramAutoSenderRulesHeader)));
        if (currentRules.isEmpty()) {
            items.add(UItem.asShadow(getString(R.string.BenchGramNoAutoSenderRules)));
        } else {
            for (int i = 0; i < currentRules.size(); i++) {
                BenchGramAutoSender.AutoSendRule rule = currentRules.get(i);
                String title = !TextUtils.isEmpty(rule.chatTitle) ? rule.chatTitle : String.valueOf(rule.dialogId);
                String schedule = BenchGramAutoSender.formatSchedule(rule);
                String countdown = BenchGramAutoSender.formatCountdown(rule);
                String previewText = rule.text.replace('\n', ' ');
                if (previewText.length() > 42) {
                    previewText = previewText.substring(0, 42) + "...";
                }
                String subtext = schedule + " • " + countdown + " • " + rule.sentCount + "x\n" + previewText;
                items.add(
                    UItem.asButtonCheck(ID_RULE_BASE + i, title, subtext)
                        .setChecked(rule.enabled)
                );
            }
        }
    }

    @Override
    protected void onClick(UItem item, View view, int position, float x, float y) {
        if (item.id == ID_MASTER_TOGGLE) {
            SharedSettings.benchGramAutoSender.toggle();
            listView.adapter.update(true);
        } else if (item.id == ID_ADD_RULE) {
            presentFragment(new RuleEditorFragment(null));
        } else if (item.id >= ID_RULE_BASE && item.id < ID_RULE_BASE + currentRules.size()) {
            int index = item.id - ID_RULE_BASE;
            BenchGramAutoSender.AutoSendRule rule = currentRules.get(index);
            if (x > view.getWidth() - AndroidUtilities.dp(72)) {
                rule.enabled = !rule.enabled;
                if (rule.enabled) {
                    rule.lastSentMs = System.currentTimeMillis();
                }
                BenchGramAutoSender.saveRules(currentRules);
                listView.adapter.update(true);
            } else {
                presentFragment(new RuleEditorFragment(rule));
            }
        }
    }

    @Override
    protected boolean onLongClick(UItem item, View view, int position, float x, float y) {
        if (item.id >= ID_RULE_BASE && item.id < ID_RULE_BASE + currentRules.size()) {
            int index = item.id - ID_RULE_BASE;
            BenchGramAutoSender.AutoSendRule rule = currentRules.get(index);
            rule.enabled = !rule.enabled;
            BenchGramAutoSender.saveRules(currentRules);
            listView.adapter.update(true);
            return true;
        }
        return false;
    }

    /** Native rule editor screen with Telegram chat picker, outline text field, and H/M/S wheels. */
    public static class RuleEditorFragment extends UniversalFragment {
        private static final int ID_SELECT_CHAT = 1;
        private static final int ID_TEXT_INPUT = 2;
        private static final int ID_MODE = 3;
        private static final int ID_TIME = 4;
        private static final int ID_SILENT = 5;
        private static final int ID_NO_PREVIEW = 6;
        private static final int ID_MAX_REPEATS = 7;
        private static final int ID_SEND_IMMEDIATELY = 8;
        private static final int ID_SAVE = 9;
        private static final int ID_TEST_SEND = 10;
        private static final int ID_DELETE = 11;
        private static final int ID_ENABLED = 12;

        private final BenchGramAutoSender.AutoSendRule workingRule;
        private final boolean isNew;
        private boolean sendImmediately = true;
        private View textInputContainer;
        private EditTextBoldCursor messageEditText;

        public RuleEditorFragment(BenchGramAutoSender.AutoSendRule existing) {
            isNew = existing == null;
            workingRule = new BenchGramAutoSender.AutoSendRule();
            if (existing != null) {
                workingRule.id = existing.id;
                workingRule.account = existing.account;
                workingRule.dialogId = existing.dialogId;
                workingRule.chatTitle = existing.chatTitle;
                workingRule.text = existing.text;
                workingRule.scheduleMode = existing.scheduleMode;
                workingRule.hours = existing.hours;
                workingRule.minutes = existing.minutes;
                workingRule.seconds = existing.seconds;
                workingRule.dailyHour = existing.dailyHour;
                workingRule.dailyMinute = existing.dailyMinute;
                workingRule.silent = existing.silent;
                workingRule.disablePreview = existing.disablePreview;
                workingRule.maxRepeats = existing.maxRepeats;
                workingRule.sentCount = existing.sentCount;
                workingRule.lastSentMs = existing.lastSentMs;
                workingRule.lastDailyDayKey = existing.lastDailyDayKey;
                workingRule.enabled = existing.enabled;
                sendImmediately = false;
            } else {
                workingRule.id = System.currentTimeMillis();
                workingRule.account = UserConfig.selectedAccount;
                workingRule.text = "";
                workingRule.chatTitle = "";
            }
        }

        @Override
        protected boolean useSimpleActionBar() {
            return true;
        }

        @Override
        public View createView(Context context) {
            setHasOwnBackground(true);
            buildTextInput(context);
            fragmentView = super.createView(context);
            listView.setSections();
            listView.setSectionsDrawBackground(true);
            return fragmentView;
        }

        private void buildTextInput(Context context) {
            FrameLayout wrapper = new FrameLayout(context);
            wrapper.setPadding(AndroidUtilities.dp(16), AndroidUtilities.dp(10), AndroidUtilities.dp(16), AndroidUtilities.dp(10));

            OutlineTextContainerView outline = new OutlineTextContainerView(context, getResourceProvider());
            outline.setText(getString(R.string.BenchGramAutoSenderMessageText));

            messageEditText = new EditTextBoldCursor(context);
            messageEditText.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 16);
            messageEditText.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteBlackText, getResourceProvider()));
            messageEditText.setHintTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteHintText, getResourceProvider()));
            messageEditText.setCursorColor(Theme.getColor(Theme.key_windowBackgroundWhiteInputFieldActivated, getResourceProvider()));
            messageEditText.setCursorSize(AndroidUtilities.dp(20));
            messageEditText.setCursorWidth(1.5f);
            messageEditText.setBackgroundDrawable(null);
            messageEditText.setGravity(Gravity.TOP | Gravity.LEFT);
            messageEditText.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE | InputType.TYPE_TEXT_FLAG_CAP_SENTENCES);
            messageEditText.setMinLines(3);
            messageEditText.setMaxLines(8);
            int padH = AndroidUtilities.dp(14);
            int padV = AndroidUtilities.dp(14);
            messageEditText.setPadding(padH, padV, padH, padV);
            if (!TextUtils.isEmpty(workingRule.text)) {
                messageEditText.setText(workingRule.text);
            }
            messageEditText.addTextChangedListener(new TextWatcher() {
                @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
                @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
                @Override public void afterTextChanged(Editable s) {
                    workingRule.text = s != null ? s.toString() : "";
                }
            });
            messageEditText.setOnFocusChangeListener((v, hasFocus) -> outline.animateSelection(hasFocus ? 1f : 0f));

            outline.addView(messageEditText, LayoutHelper.createFrame(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT));
            outline.attachEditText(messageEditText);
            wrapper.addView(outline, LayoutHelper.createFrame(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT));
            textInputContainer = wrapper;
        }

        @Override
        protected RecyclerListView getListViewForSimpleGlass() {
            return listView;
        }

        @Override
        public boolean isSupportEdgeToEdge() {
            return true;
        }

        @Override
        protected CharSequence getTitle() {
            return getString(isNew ? R.string.BenchGramAddAutoSenderRule : R.string.BenchGramManageAutoSender);
        }

        @Override
        protected void fillItems(ArrayList<UItem> items, UniversalAdapter adapter) {
            items.add(UItem.asHeader(getString(R.string.BenchGramAutoSenderSelectChat)));
            String chatName = workingRule.dialogId != 0
                ? (!TextUtils.isEmpty(workingRule.chatTitle) ? workingRule.chatTitle : String.valueOf(workingRule.dialogId))
                : getString(R.string.BenchGramAutoSenderNotSelected);
            items.add(UItem.asButton(ID_SELECT_CHAT, getString(R.string.BenchGramAutoSenderSelectChat), chatName).accent());

            items.add(UItem.asHeader(getString(R.string.BenchGramAutoSenderMessageText)));
            items.add(UItem.asCustom(ID_TEXT_INPUT, textInputContainer));

            items.add(UItem.asHeader(getString(R.string.BenchGramAutoSenderSetInterval)));
            items.add(UItem.asButton(
                ID_MODE,
                getString(R.string.BenchGramAutoSenderMode),
                workingRule.scheduleMode == BenchGramAutoSender.MODE_DAILY_TIME
                    ? getString(R.string.BenchGramAutoSenderModeDaily)
                    : getString(R.string.BenchGramAutoSenderModeInterval)
            ));
            items.add(UItem.asButton(
                ID_TIME,
                workingRule.scheduleMode == BenchGramAutoSender.MODE_DAILY_TIME
                    ? getString(R.string.BenchGramAutoSenderSetDailyTime)
                    : getString(R.string.BenchGramAutoSenderSetInterval),
                BenchGramAutoSender.formatSchedule(workingRule)
            ));

            items.add(UItem.asHeader(getString(R.string.BenchGramAutoSenderDetailsHeader)));
            items.add(UItem.asCheck(ID_ENABLED, getString(R.string.BenchGramAutoSenderToggle)).setChecked(workingRule.enabled));
            items.add(UItem.asCheck(ID_SILENT, getString(R.string.BenchGramAutoSenderSilent)).setChecked(workingRule.silent));
            items.add(UItem.asCheck(ID_NO_PREVIEW, getString(R.string.BenchGramAutoSenderNoPreview)).setChecked(workingRule.disablePreview));
            String repeatStr = workingRule.maxRepeats <= 0
                ? getString(R.string.BenchGramAutoSenderUnlimited)
                : String.valueOf(workingRule.maxRepeats);
            items.add(UItem.asButton(ID_MAX_REPEATS, getString(R.string.BenchGramAutoSenderMaxRepeats), repeatStr));
            if (isNew) {
                items.add(UItem.asCheck(ID_SEND_IMMEDIATELY, getString(R.string.BenchGramAutoSenderSendImmediately)).setChecked(sendImmediately));
            } else {
                items.add(UItem.asButton(ID_TEST_SEND, getString(R.string.BenchGramAutoSenderSentCount), String.valueOf(workingRule.sentCount)));
            }

            items.add(UItem.asButton(ID_SAVE, getString(R.string.Save)).accent());
            items.add(UItem.asButton(ID_TEST_SEND, getString(R.string.BenchGramAutoSenderTestSend)));
            if (!isNew) {
                items.add(UItem.asButton(ID_DELETE, getString(R.string.Delete)).red());
            }
        }

        @Override
        protected void onClick(UItem item, View view, int position, float x, float y) {
            if (item.id == ID_SELECT_CHAT) {
                Bundle args = new Bundle();
                args.putBoolean("onlySelect", true);
                args.putBoolean("canSelectTopics", false);
                DialogsActivity dialogsFragment = new DialogsActivity(args);
                dialogsFragment.setDelegate((fragment, dids, message, param, notify, scheduleDate, scheduleRepeatPeriod, topicsFragment) -> {
                    if (dids != null && !dids.isEmpty()) {
                        long did = dids.get(0).dialogId;
                        workingRule.dialogId = did;
                        workingRule.account = UserConfig.selectedAccount;
                        workingRule.chatTitle = resolveDialogTitle(did);
                        fragment.finishFragment();
                        if (listView != null && listView.adapter != null) {
                            listView.adapter.update(true);
                        }
                    }
                    return true;
                });
                presentFragment(dialogsFragment);
            } else if (item.id == ID_MODE) {
                workingRule.scheduleMode = workingRule.scheduleMode == BenchGramAutoSender.MODE_INTERVAL
                    ? BenchGramAutoSender.MODE_DAILY_TIME
                    : BenchGramAutoSender.MODE_INTERVAL;
                listView.adapter.update(true);
            } else if (item.id == ID_TIME) {
                showTimePickerDialog();
            } else if (item.id == ID_ENABLED) {
                workingRule.enabled = !workingRule.enabled;
                listView.adapter.update(true);
            } else if (item.id == ID_SILENT) {
                workingRule.silent = !workingRule.silent;
                listView.adapter.update(true);
            } else if (item.id == ID_NO_PREVIEW) {
                workingRule.disablePreview = !workingRule.disablePreview;
                listView.adapter.update(true);
            } else if (item.id == ID_SEND_IMMEDIATELY) {
                sendImmediately = !sendImmediately;
                listView.adapter.update(true);
            } else if (item.id == ID_MAX_REPEATS) {
                showRepeatLimitDialog();
            } else if (item.id == ID_TEST_SEND) {
                if (workingRule.dialogId == 0 || TextUtils.isEmpty(workingRule.text.trim())) {
                    BulletinFactory.of(this).createErrorBulletin(getString(R.string.BenchGramAutoSenderValidation)).show();
                    return;
                }
                if (BenchGramAutoSender.sendNow(workingRule)) {
                    BulletinFactory.of(this).createSuccessBulletin(getString(R.string.BenchGramAutoSenderTestSent)).show();
                }
            } else if (item.id == ID_SAVE) {
                saveRule();
            } else if (item.id == ID_DELETE) {
                ArrayList<BenchGramAutoSender.AutoSendRule> rules = BenchGramAutoSender.getRules();
                for (int i = 0; i < rules.size(); i++) {
                    if (rules.get(i).id == workingRule.id) {
                        rules.remove(i);
                        break;
                    }
                }
                BenchGramAutoSender.saveRules(rules);
                finishFragment();
            }
        }

        private String resolveDialogTitle(long did) {
            if (did < 0) {
                TLRPC.Chat chat = getMessagesController().getChat(-did);
                if (chat != null && !TextUtils.isEmpty(chat.title)) {
                    return chat.title;
                }
            } else {
                TLRPC.User user = getMessagesController().getUser(did);
                if (user != null) {
                    return UserObject.getUserName(user);
                }
            }
            return String.valueOf(did);
        }

        private void saveRule() {
            String txt = messageEditText != null ? messageEditText.getText().toString().trim() : workingRule.text.trim();
            if (workingRule.dialogId == 0 || TextUtils.isEmpty(txt)) {
                BulletinFactory.of(this).createErrorBulletin(getString(R.string.BenchGramAutoSenderValidation)).show();
                return;
            }
            workingRule.text = txt;
            if (workingRule.scheduleMode == BenchGramAutoSender.MODE_INTERVAL && workingRule.hours == 0 && workingRule.minutes == 0 && workingRule.seconds < 5) {
                workingRule.seconds = 5;
            }
            if (isNew) {
                workingRule.lastSentMs = sendImmediately ? 0 : System.currentTimeMillis();
            }
            ArrayList<BenchGramAutoSender.AutoSendRule> rules = BenchGramAutoSender.getRules();
            boolean updated = false;
            for (int i = 0; i < rules.size(); i++) {
                if (rules.get(i).id == workingRule.id) {
                    rules.set(i, workingRule);
                    updated = true;
                    break;
                }
            }
            if (!updated) {
                rules.add(workingRule);
            }
            BenchGramAutoSender.saveRules(rules);
            BenchGramAutoSender.checkAndSend();
            finishFragment();
        }

        private void showTimePickerDialog() {
            if (getParentActivity() == null) return;
            Context ctx = getParentActivity();
            LinearLayout root = new LinearLayout(ctx);
            root.setOrientation(LinearLayout.VERTICAL);
            root.setPadding(AndroidUtilities.dp(16), AndroidUtilities.dp(8), AndroidUtilities.dp(16), AndroidUtilities.dp(8));

            LinearLayout wheelsRow = new LinearLayout(ctx);
            wheelsRow.setOrientation(LinearLayout.HORIZONTAL);
            wheelsRow.setGravity(Gravity.CENTER);

            if (workingRule.scheduleMode == BenchGramAutoSender.MODE_DAILY_TIME) {
                NumberPicker hourPicker = createWheel(ctx, 0, 23, workingRule.dailyHour);
                NumberPicker minPicker = createWheel(ctx, 0, 59, workingRule.dailyMinute);
                wheelsRow.addView(wrapWheel(ctx, getString(R.string.BenchGramAutoSenderHours), hourPicker), LayoutHelper.createLinear(0, LayoutHelper.WRAP_CONTENT, 1f));
                wheelsRow.addView(wrapWheel(ctx, getString(R.string.BenchGramAutoSenderMinutes), minPicker), LayoutHelper.createLinear(0, LayoutHelper.WRAP_CONTENT, 1f));
                root.addView(wheelsRow);

                AlertDialog.Builder b = new AlertDialog.Builder(ctx, getResourceProvider());
                b.setTitle(getString(R.string.BenchGramAutoSenderSetDailyTime));
                b.setView(root);
                b.setPositiveButton(getString(R.string.Save), (d, w) -> {
                    workingRule.dailyHour = hourPicker.getValue();
                    workingRule.dailyMinute = minPicker.getValue();
                    listView.adapter.update(true);
                });
                b.setNegativeButton(getString(R.string.Cancel), null);
                showDialog(b.create());
            } else {
                NumberPicker hourPicker = createWheel(ctx, 0, 168, workingRule.hours);
                NumberPicker minPicker = createWheel(ctx, 0, 59, workingRule.minutes);
                NumberPicker secPicker = createWheel(ctx, 0, 59, workingRule.seconds);
                wheelsRow.addView(wrapWheel(ctx, getString(R.string.BenchGramAutoSenderHours), hourPicker), LayoutHelper.createLinear(0, LayoutHelper.WRAP_CONTENT, 1f));
                wheelsRow.addView(wrapWheel(ctx, getString(R.string.BenchGramAutoSenderMinutes), minPicker), LayoutHelper.createLinear(0, LayoutHelper.WRAP_CONTENT, 1f));
                wheelsRow.addView(wrapWheel(ctx, getString(R.string.BenchGramAutoSenderSeconds), secPicker), LayoutHelper.createLinear(0, LayoutHelper.WRAP_CONTENT, 1f));
                root.addView(wheelsRow);

                LinearLayout presets = new LinearLayout(ctx);
                presets.setOrientation(LinearLayout.HORIZONTAL);
                presets.setGravity(Gravity.CENTER);
                presets.setPadding(0, AndroidUtilities.dp(10), 0, 0);
                int[][] presetValues = {{0, 0, 30}, {0, 5, 0}, {0, 15, 0}, {1, 0, 0}, {6, 0, 0}};
                String[] presetLabels = {"30" + getString(R.string.BenchGramAutoSenderSecondsShort), "5" + getString(R.string.BenchGramAutoSenderMinutesShort), "15" + getString(R.string.BenchGramAutoSenderMinutesShort), "1" + getString(R.string.BenchGramAutoSenderHoursShort), "6" + getString(R.string.BenchGramAutoSenderHoursShort)};
                for (int i = 0; i < presetValues.length; i++) {
                    final int[] pv = presetValues[i];
                    TextView chip = new TextView(ctx);
                    chip.setText(presetLabels[i]);
                    chip.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 13);
                    chip.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteBlueText2, getResourceProvider()));
                    chip.setBackground(Theme.createRoundRectDrawable(AndroidUtilities.dp(14), Theme.multAlpha(Theme.getColor(Theme.key_windowBackgroundWhiteBlueText2, getResourceProvider()), 0.14f)));
                    chip.setPadding(AndroidUtilities.dp(10), AndroidUtilities.dp(6), AndroidUtilities.dp(10), AndroidUtilities.dp(6));
                    chip.setOnClickListener(v -> {
                        hourPicker.setValue(pv[0]);
                        minPicker.setValue(pv[1]);
                        secPicker.setValue(pv[2]);
                    });
                    LinearLayout.LayoutParams lp = LayoutHelper.createLinear(LayoutHelper.WRAP_CONTENT, LayoutHelper.WRAP_CONTENT);
                    lp.leftMargin = AndroidUtilities.dp(4);
                    lp.rightMargin = AndroidUtilities.dp(4);
                    presets.addView(chip, lp);
                }
                root.addView(presets);

                AlertDialog.Builder b = new AlertDialog.Builder(ctx, getResourceProvider());
                b.setTitle(getString(R.string.BenchGramAutoSenderSetInterval));
                b.setView(root);
                b.setPositiveButton(getString(R.string.Save), (d, w) -> {
                    workingRule.hours = hourPicker.getValue();
                    workingRule.minutes = minPicker.getValue();
                    workingRule.seconds = secPicker.getValue();
                    if (workingRule.hours == 0 && workingRule.minutes == 0 && workingRule.seconds < 5) {
                        workingRule.seconds = 5;
                    }
                    listView.adapter.update(true);
                });
                b.setNegativeButton(getString(R.string.Cancel), null);
                showDialog(b.create());
            }
        }

        private NumberPicker createWheel(Context ctx, int min, int max, int val) {
            NumberPicker picker = new NumberPicker(ctx, getResourceProvider());
            picker.setMinValue(min);
            picker.setMaxValue(max);
            picker.setValue(Math.max(min, Math.min(max, val)));
            picker.setFormatter(v -> String.format(java.util.Locale.US, "%02d", v));
            return picker;
        }

        private LinearLayout wrapWheel(Context ctx, String label, NumberPicker picker) {
            LinearLayout col = new LinearLayout(ctx);
            col.setOrientation(LinearLayout.VERTICAL);
            col.setGravity(Gravity.CENTER_HORIZONTAL);
            TextView tv = new TextView(ctx);
            tv.setText(label);
            tv.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 13);
            tv.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteGrayText, getResourceProvider()));
            tv.setGravity(Gravity.CENTER);
            col.addView(tv, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT));
            col.addView(picker, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT));
            return col;
        }

        private void showRepeatLimitDialog() {
            if (getParentActivity() == null) return;
            String[] labels = {getString(R.string.BenchGramAutoSenderUnlimited), "1", "3", "5", "10", "25", "50", "100"};
            int[] values = {0, 1, 3, 5, 10, 25, 50, 100};
            AlertDialog.Builder b = new AlertDialog.Builder(getParentActivity(), getResourceProvider());
            b.setTitle(getString(R.string.BenchGramAutoSenderMaxRepeats));
            b.setItems(labels, (d, w) -> {
                workingRule.maxRepeats = values[w];
                listView.adapter.update(true);
            });
            showDialog(b.create());
        }

        @Override
        protected boolean onLongClick(UItem item, View view, int position, float x, float y) {
            return false;
        }
    }
}
