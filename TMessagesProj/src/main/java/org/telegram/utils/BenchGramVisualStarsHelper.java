package org.telegram.utils;

import android.app.Activity;
import android.content.SharedPreferences;
import android.text.InputType;
import android.text.TextUtils;
import android.util.Base64;
import android.util.TypedValue;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

import org.json.JSONArray;
import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.FileLog;
import org.telegram.messenger.LocaleController;
import org.telegram.messenger.MessageObject;
import org.telegram.messenger.MessagesController;
import org.telegram.messenger.MessagesStorage;
import org.telegram.messenger.NotificationCenter;
import org.telegram.messenger.R;
import org.telegram.messenger.UserConfig;
import org.telegram.tgnet.ConnectionsManager;
import org.telegram.tgnet.SerializedData;
import org.telegram.tgnet.TLObject;
import org.telegram.tgnet.TLRPC;
import org.telegram.tgnet.tl.TL_stars;
import org.telegram.ui.ActionBar.AlertDialog;
import org.telegram.ui.ActionBar.Theme;
import org.telegram.ui.LaunchActivity;
import org.telegram.utils.settings.SharedSettings;

import java.util.ArrayList;

/** Local visual-only Telegram Stars, Gifts, and NFT sandbox helper for BenchGram. */
public final class BenchGramVisualStarsHelper {

    public static final long DEFAULT_STARS = 10_000_000L;
    private static final String KEY_BALANCE_PREFIX = "benchgram_visual_stars_bal_";
    private static final String KEY_GIFTS_PREFIX = "benchgram_visual_gifts_";

    private BenchGramVisualStarsHelper() {
    }

    public static long getStars(int account) {
        SharedPreferences prefs = MessagesController.getGlobalMainSettings();
        String key = KEY_BALANCE_PREFIX + account;
        if (!prefs.contains(key)) {
            prefs.edit().putLong(key, DEFAULT_STARS).apply();
            return DEFAULT_STARS;
        }
        return Math.max(0L, prefs.getLong(key, DEFAULT_STARS));
    }

    public static void setStars(int account, long amount) {
        long clamped = Math.max(0L, amount);
        MessagesController.getGlobalMainSettings().edit().putLong(KEY_BALANCE_PREFIX + account, clamped).apply();
        NotificationCenter.getInstance(account).postNotificationName(NotificationCenter.starBalanceUpdated);
    }

    public static void addStars(int account, long delta) {
        long current = getStars(account);
        long next = current + delta;
        if (next < 0) next = Long.MAX_VALUE / 2;
        setStars(account, next);
    }

    public static boolean deductStars(int account, long cost) {
        if (cost <= 0) return true;
        long current = getStars(account);
        if (current < cost) {
            return false;
        }
        setStars(account, current - cost);
        return true;
    }

    public static long getResellStarsPrice(TL_stars.StarGift gift) {
        if (gift == null) return 0;
        if (gift.resell_amount != null) {
            for (int i = 0; i < gift.resell_amount.size(); i++) {
                TL_stars.StarsAmount amt = gift.resell_amount.get(i);
                if (amt != null && !(amt instanceof TL_stars.TL_starsTonAmount) && amt.amount > 0) {
                    return amt.amount;
                }
            }
        }
        if (gift.stars > 0) return gift.stars;
        if (gift.resell_min_stars > 0) return gift.resell_min_stars;
        return 1000L;
    }

    public static TL_stars.SavedStarGift createSavedGift(int account, TL_stars.StarGift gift, boolean anonymous, TLRPC.TL_textWithEntities message, int msgId) {
        TL_stars.TL_savedStarGift saved = new TL_stars.TL_savedStarGift();
        saved.date = ConnectionsManager.getInstance(account).getCurrentTime();
        saved.gift = gift;
        saved.name_hidden = anonymous;
        saved.unsaved = false;
        saved.can_upgrade = gift != null && gift.can_upgrade;
        saved.saved_id = System.currentTimeMillis();
        saved.flags |= TLObject.FLAG_11;
        saved.msg_id = msgId;
        if (msgId != 0) {
            saved.flags |= 8;
        }
        if (!anonymous) {
            saved.from_id = MessagesController.getInstance(account).getPeer(UserConfig.getInstance(account).getClientUserId());
            if (saved.from_id != null) {
                saved.flags |= 2;
            }
        }
        if (message != null && !TextUtils.isEmpty(message.text)) {
            saved.message = message;
            saved.flags |= 4;
        }
        if (gift != null && gift.convert_stars > 0) {
            saved.convert_stars = gift.convert_stars;
            saved.flags |= 16;
        }
        return saved;
    }

    public static void addVisualGift(int account, long dialogId, TL_stars.SavedStarGift gift) {
        if (gift == null) return;
        long targetDid = dialogId == 0 ? UserConfig.getInstance(account).getClientUserId() : dialogId;
        try {
            SerializedData data = new SerializedData();
            gift.serializeToStream(data);
            byte[] bytes = data.toByteArray();
            data.cleanup();
            String b64 = Base64.encodeToString(bytes, Base64.NO_WRAP);

            String key = KEY_GIFTS_PREFIX + account + "_" + targetDid;
            SharedPreferences prefs = MessagesController.getGlobalMainSettings();
            JSONArray arr = new JSONArray(prefs.getString(key, "[]"));
            JSONArray next = new JSONArray();
            next.put(b64);
            for (int i = 0; i < arr.length() && i < 100; i++) {
                next.put(arr.getString(i));
            }
            prefs.edit().putString(key, next.toString()).apply();
        } catch (Exception e) {
            FileLog.e(e);
        }
    }

    public static void removeVisualGift(int account, long dialogId, long savedId, long giftId) {
        long targetDid = dialogId == 0 ? UserConfig.getInstance(account).getClientUserId() : dialogId;
        try {
            String key = KEY_GIFTS_PREFIX + account + "_" + targetDid;
            SharedPreferences prefs = MessagesController.getGlobalMainSettings();
            JSONArray arr = new JSONArray(prefs.getString(key, "[]"));
            JSONArray next = new JSONArray();
            for (int i = 0; i < arr.length(); i++) {
                String b64 = arr.getString(i);
                TL_stars.SavedStarGift g = deserializeSavedGift(b64);
                if (g != null && ((savedId != 0 && g.saved_id == savedId) || (giftId != 0 && g.gift != null && g.gift.id == giftId))) {
                    continue;
                }
                next.put(b64);
            }
            prefs.edit().putString(key, next.toString()).apply();
        } catch (Exception e) {
            FileLog.e(e);
        }
    }

    public static ArrayList<TL_stars.SavedStarGift> getVisualGifts(int account, long dialogId) {
        long targetDid = dialogId == 0 ? UserConfig.getInstance(account).getClientUserId() : dialogId;
        ArrayList<TL_stars.SavedStarGift> list = new ArrayList<>();
        try {
            String key = KEY_GIFTS_PREFIX + account + "_" + targetDid;
            JSONArray arr = new JSONArray(MessagesController.getGlobalMainSettings().getString(key, "[]"));
            for (int i = 0; i < arr.length(); i++) {
                TL_stars.SavedStarGift g = deserializeSavedGift(arr.getString(i));
                if (g != null && g.gift != null) {
                    list.add(g);
                }
            }
        } catch (Exception e) {
            FileLog.e(e);
        }
        return list;
    }

    public static void clearAllVisualGifts(int account) {
        SharedPreferences prefs = MessagesController.getGlobalMainSettings();
        SharedPreferences.Editor editor = prefs.edit();
        String prefix = KEY_GIFTS_PREFIX + account + "_";
        for (String key : prefs.getAll().keySet()) {
            if (key.startsWith(prefix)) {
                editor.remove(key);
            }
        }
        editor.apply();
    }

    private static TL_stars.SavedStarGift deserializeSavedGift(String b64) {
        if (TextUtils.isEmpty(b64)) return null;
        try {
            byte[] bytes = Base64.decode(b64, Base64.NO_WRAP);
            SerializedData data = new SerializedData(bytes);
            TL_stars.SavedStarGift gift = TL_stars.SavedStarGift.TLdeserialize(data, data.readInt32(false), false);
            data.cleanup();
            return gift;
        } catch (Exception e) {
            return null;
        }
    }

    public static int insertLocalGiftMessage(int account, long dialogId, TLRPC.MessageAction action) {
        if (action == null || dialogId == 0) return 0;
        long selfId = UserConfig.getInstance(account).getClientUserId();
        int msgId = UserConfig.getInstance(account).getNewMessageId();
        UserConfig.getInstance(account).saveConfig(false);

        TLRPC.TL_messageService msg = new TLRPC.TL_messageService();
        msg.id = msgId;
        msg.out = true;
        msg.local_id = msgId;
        msg.date = ConnectionsManager.getInstance(account).getCurrentTime();
        msg.from_id = MessagesController.getInstance(account).getPeer(selfId);
        msg.peer_id = MessagesController.getInstance(account).getPeer(dialogId);
        msg.dialog_id = dialogId;
        msg.action = action;
        msg.flags |= TLRPC.MESSAGE_FLAG_HAS_FROM_ID;

        ArrayList<TLRPC.Message> rawMsgs = new ArrayList<>();
        rawMsgs.add(msg);
        MessagesStorage.getInstance(account).putMessages(rawMsgs, true, true, false, 0, false, 0, 0);

        ArrayList<MessageObject> objList = new ArrayList<>();
        objList.add(new MessageObject(account, msg, true, false));
        MessagesController.getInstance(account).updateInterfaceWithMessages(dialogId, objList, 0);
        return msgId;
    }

    public static void showTopUpDialog(Activity activity, int account, Theme.ResourcesProvider resourcesProvider, Runnable onUpdated) {
        if (activity == null || activity.isFinishing()) return;

        LinearLayout layout = new LinearLayout(activity);
        layout.setOrientation(LinearLayout.VERTICAL);
        int pad = AndroidUtilities.dp(20);
        layout.setPadding(pad, AndroidUtilities.dp(8), pad, 0);

        TextView balText = new TextView(activity);
        balText.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 15);
        balText.setTextColor(Theme.getColor(Theme.key_dialogTextBlack, resourcesProvider));
        balText.setText(LocaleController.formatString(
            R.string.BenchGramVisualStarsBalance,
            LocaleController.formatNumber(getStars(account), ' ')
        ));
        balText.setPadding(0, 0, 0, AndroidUtilities.dp(12));
        layout.addView(balText);

        EditText customInput = new EditText(activity);
        customInput.setHint(LocaleController.getString(R.string.BenchGramVisualStarsCustomAmount));
        customInput.setInputType(InputType.TYPE_CLASS_NUMBER);
        customInput.setSingleLine(true);
        customInput.setText("10000000");
        layout.addView(customInput);

        AlertDialog.Builder builder = new AlertDialog.Builder(activity, resourcesProvider);
        builder.setTitle(LocaleController.getString(R.string.BenchGramVisualStarsTopUp));
        builder.setView(layout);
        builder.setPositiveButton(LocaleController.getString(R.string.BenchGramVisualStarsAddTenMillion), (d, w) -> {
            long add = 10_000_000L;
            try {
                String txt = customInput.getText().toString().trim();
                if (!txt.isEmpty()) {
                    add = Math.max(1L, Long.parseLong(txt));
                }
            } catch (Exception ignore) {}
            addStars(account, add);
            if (LaunchActivity.instance != null && LaunchActivity.instance.getFireworksOverlay() != null) {
                LaunchActivity.instance.getFireworksOverlay().start(true);
            }
            if (onUpdated != null) onUpdated.run();
        });
        builder.setNeutralButton(LocaleController.getString(R.string.BenchGramVisualStarsAddMillion), (d, w) -> {
            addStars(account, 1_000_000L);
            if (LaunchActivity.instance != null && LaunchActivity.instance.getFireworksOverlay() != null) {
                LaunchActivity.instance.getFireworksOverlay().start(true);
            }
            if (onUpdated != null) onUpdated.run();
        });
        builder.setNegativeButton(LocaleController.getString(R.string.BenchGramVisualStarsClearGifts), (d, w) -> {
            clearAllVisualGifts(account);
            if (onUpdated != null) onUpdated.run();
        });
        builder.show();
    }
}
