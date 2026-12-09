package org.telegram.utils;

import org.json.JSONArray;
import org.json.JSONObject;
import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.FileLog;
import org.telegram.messenger.LocaleController;
import org.telegram.messenger.MessagesController;
import org.telegram.messenger.R;
import org.telegram.messenger.SendMessagesHelper;
import org.telegram.messenger.UserConfig;
import org.telegram.tgnet.ConnectionsManager;
import org.telegram.tgnet.TLRPC;
import org.telegram.utils.settings.SharedSettings;

import java.util.ArrayList;
import java.util.Calendar;

/** Reliable periodic message auto-sender for selected groups and chats in BenchGram. */
public final class BenchGramAutoSender {

    public static final int MODE_INTERVAL = 0;
    public static final int MODE_DAILY_TIME = 1;

    public static class AutoSendRule {
        public long id;
        public int account;
        public long dialogId;
        public String chatTitle;
        public String text;
        public int scheduleMode = MODE_INTERVAL;
        public int hours = 0;
        public int minutes = 10;
        public int seconds = 0;
        public int dailyHour = 9;
        public int dailyMinute = 0;
        public boolean silent = false;
        public boolean disablePreview = false;
        public int maxRepeats = 0;
        public int sentCount = 0;
        public long lastSentMs = 0;
        public int lastDailyDayKey = 0;
        public boolean enabled = true;

        public long getIntervalMillis() {
            long totalSec = hours * 3600L + minutes * 60L + seconds;
            if (totalSec < 5) {
                totalSec = 5;
            }
            return totalSec * 1000L;
        }
    }

    private static final String PREF_KEY = "benchgram_auto_sender_rules_v2";
    private static final String LEGACY_PREF_KEY = "benchgram_auto_sender_rules";
    private static boolean started = false;
    private static Runnable uiListener = null;

    private static final Runnable TICK_RUNNABLE = new Runnable() {
        @Override
        public void run() {
            try {
                checkAndSend();
            } catch (Throwable e) {
                FileLog.e(e);
            }
            AndroidUtilities.runOnUIThread(this, 2000);
        }
    };

    private BenchGramAutoSender() {
    }

    public static synchronized void start() {
        if (started) {
            return;
        }
        started = true;
        AndroidUtilities.runOnUIThread(TICK_RUNNABLE, 2000);
    }

    public static void setUiListener(Runnable listener) {
        uiListener = listener;
    }

    public static ArrayList<AutoSendRule> getRules() {
        ArrayList<AutoSendRule> list = new ArrayList<>();
        try {
            String raw = MessagesController.getGlobalMainSettings().getString(PREF_KEY, null);
            if (raw == null) {
                raw = MessagesController.getGlobalMainSettings().getString(LEGACY_PREF_KEY, "[]");
            }
            JSONArray arr = new JSONArray(raw);
            for (int i = 0; i < arr.length(); i++) {
                JSONObject obj = arr.optJSONObject(i);
                if (obj == null) continue;
                AutoSendRule rule = new AutoSendRule();
                rule.id = obj.optLong("id", System.currentTimeMillis() + i);
                rule.account = obj.optInt("account", UserConfig.selectedAccount);
                if (rule.account < 0 || rule.account >= UserConfig.MAX_ACCOUNT_COUNT) {
                    rule.account = UserConfig.selectedAccount;
                }
                rule.dialogId = obj.optLong("dialogId", 0);
                rule.chatTitle = obj.optString("chatTitle", "");
                rule.text = obj.optString("text", "");
                rule.scheduleMode = obj.optInt("scheduleMode", MODE_INTERVAL);
                if (obj.has("hours") || obj.has("minutes") || obj.has("seconds")) {
                    rule.hours = Math.max(0, obj.optInt("hours", 0));
                    rule.minutes = Math.max(0, Math.min(59, obj.optInt("minutes", 10)));
                    rule.seconds = Math.max(0, Math.min(59, obj.optInt("seconds", 0)));
                } else {
                    int legacyMin = Math.max(1, obj.optInt("intervalMinutes", 10));
                    rule.hours = legacyMin / 60;
                    rule.minutes = legacyMin % 60;
                    rule.seconds = 0;
                }
                if (rule.hours == 0 && rule.minutes == 0 && rule.seconds < 5) {
                    rule.seconds = 5;
                }
                rule.dailyHour = Math.max(0, Math.min(23, obj.optInt("dailyHour", 9)));
                rule.dailyMinute = Math.max(0, Math.min(59, obj.optInt("dailyMinute", 0)));
                rule.silent = obj.optBoolean("silent", false);
                rule.disablePreview = obj.optBoolean("disablePreview", false);
                rule.maxRepeats = Math.max(0, obj.optInt("maxRepeats", 0));
                rule.sentCount = Math.max(0, obj.optInt("sentCount", 0));
                rule.lastSentMs = obj.optLong("lastSentMs", 0);
                rule.lastDailyDayKey = obj.optInt("lastDailyDayKey", 0);
                rule.enabled = obj.optBoolean("enabled", true);
                if (rule.dialogId != 0 && !rule.text.isEmpty()) {
                    list.add(rule);
                }
            }
        } catch (Exception e) {
            FileLog.e(e);
        }
        return list;
    }

    public static void saveRules(ArrayList<AutoSendRule> rules) {
        try {
            JSONArray arr = new JSONArray();
            for (AutoSendRule rule : rules) {
                JSONObject obj = new JSONObject();
                obj.put("id", rule.id);
                obj.put("account", rule.account);
                obj.put("dialogId", rule.dialogId);
                obj.put("chatTitle", rule.chatTitle != null ? rule.chatTitle : "");
                obj.put("text", rule.text != null ? rule.text : "");
                obj.put("scheduleMode", rule.scheduleMode);
                obj.put("hours", rule.hours);
                obj.put("minutes", rule.minutes);
                obj.put("seconds", rule.seconds);
                obj.put("dailyHour", rule.dailyHour);
                obj.put("dailyMinute", rule.dailyMinute);
                obj.put("silent", rule.silent);
                obj.put("disablePreview", rule.disablePreview);
                obj.put("maxRepeats", rule.maxRepeats);
                obj.put("sentCount", rule.sentCount);
                obj.put("lastSentMs", rule.lastSentMs);
                obj.put("lastDailyDayKey", rule.lastDailyDayKey);
                obj.put("enabled", rule.enabled);
                arr.put(obj);
            }
            MessagesController.getGlobalMainSettings().edit().putString(PREF_KEY, arr.toString()).apply();
        } catch (Exception e) {
            FileLog.e(e);
        }
    }

    public static boolean sendNow(AutoSendRule rule) {
        if (rule == null || rule.dialogId == 0 || rule.text == null || rule.text.isEmpty()) {
            return false;
        }
        int account = rule.account;
        if (account < 0 || account >= UserConfig.MAX_ACCOUNT_COUNT || !UserConfig.getInstance(account).isClientActivated()) {
            account = UserConfig.selectedAccount;
        }
        if (!UserConfig.getInstance(account).isClientActivated()) {
            return false;
        }
        MessagesController mc = MessagesController.getInstance(account);
        TLRPC.InputPeer inputPeer = mc.getInputPeer(rule.dialogId);
        if (inputPeer instanceof TLRPC.TL_inputPeerEmpty) {
            mc.loadDialogs(0, 0, 100, true);
            return false;
        }
        ConnectionsManager.getInstance(account).checkConnection();
        SendMessagesHelper.SendMessageParams params = SendMessagesHelper.SendMessageParams.of(
            rule.text,
            rule.dialogId,
            null,
            null,
            null,
            !rule.disablePreview,
            null,
            null,
            null,
            !rule.silent,
            0,
            0,
            null,
            false
        );
        SendMessagesHelper.getInstance(account).sendMessage(params);
        return true;
    }

    public static void checkAndSend() {
        if (!SharedSettings.benchGramAutoSender.get()) {
            return;
        }
        ArrayList<AutoSendRule> rules = getRules();
        if (rules.isEmpty()) {
            return;
        }
        long now = System.currentTimeMillis();
        Calendar cal = Calendar.getInstance();
        cal.setTimeInMillis(now);
        int todayKey = cal.get(Calendar.YEAR) * 10000 + (cal.get(Calendar.MONTH) + 1) * 100 + cal.get(Calendar.DAY_OF_MONTH);
        int currentMinutesOfDay = cal.get(Calendar.HOUR_OF_DAY) * 60 + cal.get(Calendar.MINUTE);

        boolean changed = false;
        for (AutoSendRule rule : rules) {
            if (!rule.enabled || rule.dialogId == 0 || rule.text.isEmpty()) {
                continue;
            }
            if (rule.maxRepeats > 0 && rule.sentCount >= rule.maxRepeats) {
                rule.enabled = false;
                changed = true;
                continue;
            }
            boolean shouldSend = false;
            if (rule.scheduleMode == MODE_DAILY_TIME) {
                int targetMinutesOfDay = rule.dailyHour * 60 + rule.dailyMinute;
                if (rule.lastDailyDayKey != todayKey && currentMinutesOfDay >= targetMinutesOfDay && currentMinutesOfDay <= targetMinutesOfDay + 30) {
                    shouldSend = true;
                }
            } else {
                long intervalMs = rule.getIntervalMillis();
                if (rule.lastSentMs == 0 || now - rule.lastSentMs >= intervalMs) {
                    shouldSend = true;
                }
            }
            if (shouldSend && sendNow(rule)) {
                rule.lastSentMs = now;
                rule.lastDailyDayKey = todayKey;
                rule.sentCount++;
                if (rule.maxRepeats > 0 && rule.sentCount >= rule.maxRepeats) {
                    rule.enabled = false;
                }
                changed = true;
            }
        }
        if (changed) {
            saveRules(rules);
            if (uiListener != null) {
                uiListener.run();
            }
        }
    }

    public static String formatSchedule(AutoSendRule rule) {
        if (rule.scheduleMode == MODE_DAILY_TIME) {
            return LocaleController.formatString(R.string.BenchGramAutoSenderDailyAt, rule.dailyHour, rule.dailyMinute);
        }
        StringBuilder sb = new StringBuilder();
        if (rule.hours > 0) {
            sb.append(rule.hours).append(" ").append(LocaleController.getString(R.string.BenchGramAutoSenderHoursShort));
        }
        if (rule.minutes > 0) {
            if (sb.length() > 0) sb.append(" ");
            sb.append(rule.minutes).append(" ").append(LocaleController.getString(R.string.BenchGramAutoSenderMinutesShort));
        }
        if (rule.seconds > 0 || sb.length() == 0) {
            if (sb.length() > 0) sb.append(" ");
            sb.append(rule.seconds).append(" ").append(LocaleController.getString(R.string.BenchGramAutoSenderSecondsShort));
        }
        return sb.toString();
    }

    public static String formatCountdown(AutoSendRule rule) {
        if (!rule.enabled) {
            return LocaleController.getString(R.string.BenchGramAutoSenderPaused);
        }
        long now = System.currentTimeMillis();
        long remainSec;
        if (rule.scheduleMode == MODE_DAILY_TIME) {
            Calendar next = Calendar.getInstance();
            next.setTimeInMillis(now);
            next.set(Calendar.HOUR_OF_DAY, rule.dailyHour);
            next.set(Calendar.MINUTE, rule.dailyMinute);
            next.set(Calendar.SECOND, 0);
            next.set(Calendar.MILLISECOND, 0);
            int todayKey = next.get(Calendar.YEAR) * 10000 + (next.get(Calendar.MONTH) + 1) * 100 + next.get(Calendar.DAY_OF_MONTH);
            if (next.getTimeInMillis() <= now || rule.lastDailyDayKey == todayKey) {
                next.add(Calendar.DAY_OF_MONTH, 1);
            }
            remainSec = Math.max(0, (next.getTimeInMillis() - now) / 1000L);
        } else {
            long targetMs = rule.lastSentMs == 0 ? now : rule.lastSentMs + rule.getIntervalMillis();
            remainSec = Math.max(0, (targetMs - now) / 1000L);
        }
        long h = remainSec / 3600L;
        long m = (remainSec % 3600L) / 60L;
        long s = remainSec % 60L;
        String t = h > 0
            ? String.format(java.util.Locale.US, "%d:%02d:%02d", h, m, s)
            : String.format(java.util.Locale.US, "%02d:%02d", m, s);
        return LocaleController.formatString(R.string.BenchGramAutoSenderNextIn, t);
    }
}
