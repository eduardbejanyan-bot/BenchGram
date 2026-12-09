package org.telegram.utils;

import org.json.JSONArray;
import org.json.JSONObject;
import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.MessagesController;
import org.telegram.messenger.SendMessagesHelper;
import org.telegram.messenger.UserConfig;
import org.telegram.utils.settings.SharedSettings;

import java.util.ArrayList;

/** Periodic message auto-sender for selected groups/chats in BenchGram. */
public final class BenchGramAutoSender {

    public static class AutoSendRule {
        public long id;
        public long dialogId;
        public String chatTitle;
        public String text;
        public int intervalMinutes;
        public long lastSentMs;
        public boolean enabled;
    }

    private static final String PREF_KEY = "benchgram_auto_sender_rules";
    private static boolean started = false;

    private static final Runnable TICK_RUNNABLE = new Runnable() {
        @Override
        public void run() {
            try {
                checkAndSend();
            } catch (Throwable ignore) {}
            AndroidUtilities.runOnUIThread(this, 15000);
        }
    };

    private BenchGramAutoSender() {
    }

    public static synchronized void start() {
        if (started) {
            return;
        }
        started = true;
        AndroidUtilities.runOnUIThread(TICK_RUNNABLE, 5000);
    }

    public static ArrayList<AutoSendRule> getRules() {
        ArrayList<AutoSendRule> list = new ArrayList<>();
        try {
            String raw = MessagesController.getGlobalMainSettings().getString(PREF_KEY, "[]");
            JSONArray arr = new JSONArray(raw);
            for (int i = 0; i < arr.length(); i++) {
                JSONObject obj = arr.optJSONObject(i);
                if (obj == null) continue;
                AutoSendRule rule = new AutoSendRule();
                rule.id = obj.optLong("id", System.currentTimeMillis() + i);
                rule.dialogId = obj.optLong("dialogId", 0);
                rule.chatTitle = obj.optString("chatTitle", "");
                rule.text = obj.optString("text", "");
                rule.intervalMinutes = Math.max(1, obj.optInt("intervalMinutes", 10));
                rule.lastSentMs = obj.optLong("lastSentMs", 0);
                rule.enabled = obj.optBoolean("enabled", true);
                if (rule.dialogId != 0 && !rule.text.isEmpty()) {
                    list.add(rule);
                }
            }
        } catch (Exception ignore) {}
        return list;
    }

    public static void saveRules(ArrayList<AutoSendRule> rules) {
        try {
            JSONArray arr = new JSONArray();
            for (AutoSendRule rule : rules) {
                JSONObject obj = new JSONObject();
                obj.put("id", rule.id);
                obj.put("dialogId", rule.dialogId);
                obj.put("chatTitle", rule.chatTitle != null ? rule.chatTitle : "");
                obj.put("text", rule.text != null ? rule.text : "");
                obj.put("intervalMinutes", Math.max(1, rule.intervalMinutes));
                obj.put("lastSentMs", rule.lastSentMs);
                obj.put("enabled", rule.enabled);
                arr.put(obj);
            }
            MessagesController.getGlobalMainSettings().edit().putString(PREF_KEY, arr.toString()).apply();
        } catch (Exception ignore) {}
    }

    public static void checkAndSend() {
        if (!SharedSettings.benchGramAutoSender.get()) {
            return;
        }
        int account = UserConfig.selectedAccount;
        if (!UserConfig.getInstance(account).isClientActivated()) {
            return;
        }
        ArrayList<AutoSendRule> rules = getRules();
        if (rules.isEmpty()) {
            return;
        }
        long now = System.currentTimeMillis();
        boolean changed = false;
        for (AutoSendRule rule : rules) {
            if (!rule.enabled || rule.dialogId == 0 || rule.text.isEmpty()) {
                continue;
            }
            long intervalMs = rule.intervalMinutes * 60_000L;
            if (now - rule.lastSentMs >= intervalMs) {
                rule.lastSentMs = now;
                changed = true;
                SendMessagesHelper.SendMessageParams params = SendMessagesHelper.SendMessageParams.of(
                    rule.text, rule.dialogId, null, null, null, true, null, null, null, true, 0, 0, null, false
                );
                SendMessagesHelper.getInstance(account).sendMessage(params);
            }
        }
        if (changed) {
            saveRules(rules);
        }
    }
}
