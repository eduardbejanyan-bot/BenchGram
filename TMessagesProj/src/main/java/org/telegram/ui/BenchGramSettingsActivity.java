package org.telegram.ui;

import static org.telegram.messenger.LocaleController.getString;

import android.content.Context;
import android.view.View;

import org.telegram.messenger.R;
import org.telegram.ui.Components.RecyclerListView;
import org.telegram.ui.Components.UItem;
import org.telegram.ui.Components.UniversalAdapter;
import org.telegram.ui.Components.UniversalFragment;
import org.telegram.utils.settings.SharedSettings;

import java.util.ArrayList;

/** BenchGram privacy and customization settings screen (single unified screen). */
public class BenchGramSettingsActivity extends UniversalFragment {
    private static final int ID_GHOST_STORIES = 1;
    private static final int ID_SAVE_DELETED_MESSAGES = 2;
    private static final int ID_GHOST_READ = 3;
    private static final int ID_GHOST_TYPING = 4;
    private static final int ID_GHOST_ONLINE = 5;
    private static final int ID_SAVE_VIEW_ONCE_MEDIA = 6;
    private static final int ID_TRACK_ONLINE = 7;
    private static final int ID_SAVE_STORIES = 8;
    private static final int ID_GHOST_LISTEN = 9;
    private static final int ID_BLOCK_ADS = 10;
    private static final int ID_SAVE_RESTRICTED_MEDIA = 11;
    private static final int ID_GOTO_FIRST_MESSAGE = 12;
    private static final int ID_MESSAGE_EDIT_HISTORY = 14;
    private static final int ID_UNLIMITED_ACCOUNTS = 15;
    private static final int ID_UNLIMITED_PINS = 16;
    private static final int ID_SHOW_SECONDS = 17;
    private static final int ID_MENTION_ALL = 18;
    private static final int ID_HIDE_STORIES = 19;
    private static final int ID_FAST_MODE = 20;
    private static final int ID_QUICK_REPLIES = 21;
    private static final int ID_MANAGE_QUICK_REPLIES = 22;
    private static final int ID_CUT_MESSAGE = 23;
    private static final int ID_AUTO_SENDER = 24;
    private static final int ID_MANAGE_AUTO_SENDER = 25;
    private static final int ID_TERMS = 26;
    private static final int ID_VISUAL_STARS_MODE = 27;
    private static final int ID_VISUAL_STARS_TOPUP = 28;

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
        return getString(R.string.BenchGramSettings);
    }

    @Override
    protected void fillItems(ArrayList<UItem> items, UniversalAdapter adapter) {
        items.add(UItem.asHeader(getString(R.string.BenchGramGhostSection)));
        items.add(
            UItem.asCheck(ID_GHOST_READ, getString(R.string.BenchGramGhostRead))
                .setChecked(SharedSettings.benchGramGhostRead.get())
        );
        items.add(
            UItem.asCheck(ID_GHOST_LISTEN, getString(R.string.BenchGramGhostListen))
                .setChecked(SharedSettings.benchGramGhostListen.get())
        );
        items.add(
            UItem.asCheck(ID_GHOST_TYPING, getString(R.string.BenchGramGhostTyping))
                .setChecked(SharedSettings.benchGramGhostTyping.get())
        );
        items.add(
            UItem.asCheck(ID_GHOST_ONLINE, getString(R.string.BenchGramGhostOnline))
                .setChecked(SharedSettings.benchGramGhostOnline.get())
        );
        items.add(UItem.asShadow(getString(R.string.BenchGramGhostInfo)));

        items.add(UItem.asHeader(getString(R.string.BenchGramStoriesSection)));
        items.add(
            UItem.asCheck(ID_GHOST_STORIES, getString(R.string.BenchGramGhostStories))
                .setChecked(SharedSettings.benchGramGhostStories.get())
        );
        items.add(UItem.asShadow(getString(R.string.BenchGramGhostStoriesInfo)));
        items.add(
            UItem.asCheck(ID_SAVE_STORIES, getString(R.string.BenchGramSaveStories))
                .setChecked(SharedSettings.benchGramSaveStories.get())
        );
        items.add(UItem.asShadow(getString(R.string.BenchGramSaveStoriesInfo)));
        items.add(
            UItem.asCheck(ID_HIDE_STORIES, getString(R.string.BenchGramHideStories))
                .setChecked(SharedSettings.benchGramHideStories.get())
        );
        items.add(UItem.asShadow(getString(R.string.BenchGramHideStoriesInfo)));

        items.add(UItem.asHeader(getString(R.string.BenchGramMessagesSection)));
        items.add(
            UItem.asCheck(ID_SAVE_DELETED_MESSAGES, getString(R.string.BenchGramSaveDeletedMessages))
                .setChecked(SharedSettings.benchGramSaveDeletedMessages.get())
        );
        items.add(UItem.asShadow(getString(R.string.BenchGramSaveDeletedMessagesInfo)));
        items.add(
            UItem.asCheck(ID_MESSAGE_EDIT_HISTORY, getString(R.string.BenchGramMessageEditHistory))
                .setChecked(SharedSettings.benchGramMessageEditHistory.get())
        );
        items.add(UItem.asShadow(getString(R.string.BenchGramMessageEditHistoryInfo)));
        items.add(
            UItem.asCheck(ID_SAVE_VIEW_ONCE_MEDIA, getString(R.string.BenchGramSaveViewOnceMedia))
                .setChecked(SharedSettings.benchGramSaveViewOnceMedia.get())
        );
        items.add(UItem.asShadow(getString(R.string.BenchGramSaveViewOnceMediaInfo)));
        items.add(
            UItem.asCheck(ID_SAVE_RESTRICTED_MEDIA, getString(R.string.BenchGramSaveRestrictedMedia))
                .setChecked(SharedSettings.benchGramSaveRestrictedMedia.get())
        );
        items.add(UItem.asShadow(getString(R.string.BenchGramSaveRestrictedMediaInfo)));
        items.add(
            UItem.asCheck(ID_BLOCK_ADS, getString(R.string.BenchGramBlockAds))
                .setChecked(SharedSettings.benchGramBlockAds.get())
        );
        items.add(UItem.asShadow(getString(R.string.BenchGramBlockAdsInfo)));
        items.add(
            UItem.asCheck(ID_GOTO_FIRST_MESSAGE, getString(R.string.BenchGramGotoFirstMessage))
                .setChecked(SharedSettings.benchGramGotoFirstMessage.get())
        );
        items.add(UItem.asShadow(getString(R.string.BenchGramGotoFirstMessageInfo)));
        items.add(
            UItem.asCheck(ID_SHOW_SECONDS, getString(R.string.BenchGramShowSeconds))
                .setChecked(SharedSettings.benchGramShowSeconds.get())
        );
        items.add(UItem.asShadow(getString(R.string.BenchGramShowSecondsInfo)));
        items.add(
            UItem.asCheck(ID_MENTION_ALL, getString(R.string.BenchGramMentionAll))
                .setChecked(SharedSettings.benchGramMentionAll.get())
        );
        items.add(UItem.asShadow(getString(R.string.BenchGramMentionAllInfo)));
        items.add(
            UItem.asCheck(ID_CUT_MESSAGE, getString(R.string.BenchGramCutMessageSetting))
                .setChecked(SharedSettings.benchGramCutMessage.get())
        );
        items.add(UItem.asShadow(getString(R.string.BenchGramCutMessageSettingInfo)));
        items.add(
            UItem.asCheck(ID_QUICK_REPLIES, getString(R.string.BenchGramQuickReplies))
                .setChecked(SharedSettings.benchGramQuickReplies.get())
        );
        items.add(UItem.asShadow(getString(R.string.BenchGramQuickRepliesInfo)));
        items.add(UItem.asButton(ID_MANAGE_QUICK_REPLIES, getString(R.string.BenchGramManageQuickReplies)).accent());
        items.add(
            UItem.asCheck(ID_AUTO_SENDER, getString(R.string.BenchGramAutoSender))
                .setChecked(SharedSettings.benchGramAutoSender.get())
        );
        items.add(UItem.asShadow(getString(R.string.BenchGramAutoSenderInfo)));
        items.add(UItem.asButton(ID_MANAGE_AUTO_SENDER, getString(R.string.BenchGramManageAutoSender)).accent());

        items.add(UItem.asHeader(getString(R.string.BenchGramAccountsSection)));
        items.add(
            UItem.asCheck(ID_UNLIMITED_ACCOUNTS, getString(R.string.BenchGramUnlimitedAccounts))
                .setChecked(SharedSettings.benchGramUnlimitedAccounts.get())
        );
        items.add(UItem.asShadow(getString(R.string.BenchGramUnlimitedAccountsInfo)));
        items.add(
            UItem.asCheck(ID_UNLIMITED_PINS, getString(R.string.BenchGramUnlimitedPins))
                .setChecked(SharedSettings.benchGramUnlimitedPins.get())
        );
        items.add(UItem.asShadow(getString(R.string.BenchGramUnlimitedPinsInfo)));

        items.add(UItem.asHeader(getString(R.string.BenchGramTrackOnlineSection)));
        items.add(
            UItem.asCheck(ID_TRACK_ONLINE, getString(R.string.BenchGramTrackOnline))
                .setChecked(SharedSettings.benchGramTrackOnlineStatus.get())
        );
        items.add(UItem.asShadow(getString(R.string.BenchGramTrackOnlineInfo)));

        items.add(UItem.asHeader(getString(R.string.BenchGramVisualStarsSection)));
        items.add(
            UItem.asCheck(ID_VISUAL_STARS_MODE, getString(R.string.BenchGramVisualStarsMode))
                .setChecked(SharedSettings.benchGramVisualStarsMode.get())
        );
        items.add(UItem.asShadow(getString(R.string.BenchGramVisualStarsModeInfo)));
        items.add(
            UItem.asButton(
                ID_VISUAL_STARS_TOPUP,
                getString(R.string.BenchGramVisualStarsTopUp),
                org.telegram.messenger.LocaleController.formatNumber(org.telegram.utils.BenchGramVisualStarsHelper.getStars(currentAccount), ' ') + " ⭐"
            ).accent()
        );

        items.add(UItem.asHeader(getString(R.string.BenchGramPerformanceSection)));
        items.add(
            UItem.asCheck(ID_FAST_MODE, getString(R.string.BenchGramFastMode))
                .setChecked(SharedSettings.benchGramFastMode.get())
        );
        items.add(UItem.asShadow(getString(R.string.BenchGramFastModeInfo)));
        items.add(UItem.asButton(ID_TERMS, getString(R.string.BenchGramTermsButton)));
    }

    @Override
    protected void onClick(UItem item, View view, int position, float x, float y) {
        if (item.id == ID_GHOST_STORIES) {
            SharedSettings.benchGramGhostStories.toggle();
            listView.adapter.update(true);
        } else if (item.id == ID_SAVE_STORIES) {
            SharedSettings.benchGramSaveStories.toggle();
            listView.adapter.update(true);
        } else if (item.id == ID_HIDE_STORIES) {
            SharedSettings.benchGramHideStories.toggle();
            listView.adapter.update(true);
        } else if (item.id == ID_SAVE_DELETED_MESSAGES) {
            SharedSettings.benchGramSaveDeletedMessages.toggle();
            listView.adapter.update(true);
        } else if (item.id == ID_SAVE_VIEW_ONCE_MEDIA) {
            SharedSettings.benchGramSaveViewOnceMedia.toggle();
            listView.adapter.update(true);
        } else if (item.id == ID_GHOST_READ) {
            SharedSettings.benchGramGhostRead.toggle();
            listView.adapter.update(true);
        } else if (item.id == ID_GHOST_LISTEN) {
            SharedSettings.benchGramGhostListen.toggle();
            listView.adapter.update(true);
        } else if (item.id == ID_GHOST_TYPING) {
            SharedSettings.benchGramGhostTyping.toggle();
            listView.adapter.update(true);
        } else if (item.id == ID_GHOST_ONLINE) {
            SharedSettings.benchGramGhostOnline.toggle();
            listView.adapter.update(true);
        } else if (item.id == ID_TRACK_ONLINE) {
            SharedSettings.benchGramTrackOnlineStatus.toggle();
            listView.adapter.update(true);
        } else if (item.id == ID_BLOCK_ADS) {
            SharedSettings.benchGramBlockAds.toggle();
            listView.adapter.update(true);
        } else if (item.id == ID_SAVE_RESTRICTED_MEDIA) {
            SharedSettings.benchGramSaveRestrictedMedia.toggle();
            listView.adapter.update(true);
        } else if (item.id == ID_GOTO_FIRST_MESSAGE) {
            SharedSettings.benchGramGotoFirstMessage.toggle();
            listView.adapter.update(true);
        } else if (item.id == ID_MESSAGE_EDIT_HISTORY) {
            SharedSettings.benchGramMessageEditHistory.toggle();
            listView.adapter.update(true);
        } else if (item.id == ID_UNLIMITED_ACCOUNTS) {
            SharedSettings.benchGramUnlimitedAccounts.toggle();
            listView.adapter.update(true);
        } else if (item.id == ID_UNLIMITED_PINS) {
            SharedSettings.benchGramUnlimitedPins.toggle();
            listView.adapter.update(true);
        } else if (item.id == ID_SHOW_SECONDS) {
            SharedSettings.benchGramShowSeconds.toggle();
            listView.adapter.update(true);
        } else if (item.id == ID_MENTION_ALL) {
            SharedSettings.benchGramMentionAll.toggle();
            listView.adapter.update(true);
        } else if (item.id == ID_CUT_MESSAGE) {
            SharedSettings.benchGramCutMessage.toggle();
            listView.adapter.update(true);
        } else if (item.id == ID_FAST_MODE) {
            SharedSettings.benchGramFastMode.toggle();
            listView.adapter.update(true);
        } else if (item.id == ID_QUICK_REPLIES) {
            SharedSettings.benchGramQuickReplies.toggle();
            listView.adapter.update(true);
        } else if (item.id == ID_MANAGE_QUICK_REPLIES) {
            showQuickRepliesDialog();
        } else if (item.id == ID_AUTO_SENDER) {
            SharedSettings.benchGramAutoSender.toggle();
            listView.adapter.update(true);
        } else if (item.id == ID_MANAGE_AUTO_SENDER) {
            presentFragment(new BenchGramAutoSenderActivity());
        } else if (item.id == ID_TERMS) {
            org.telegram.utils.BenchGramTermsHelper.showReadOnly(getParentActivity(), getResourceProvider());
        } else if (item.id == ID_VISUAL_STARS_MODE) {
            SharedSettings.benchGramVisualStarsMode.toggle();
            org.telegram.ui.Stars.StarsController.getInstance(currentAccount).invalidateBalance();
            listView.adapter.update(true);
        } else if (item.id == ID_VISUAL_STARS_TOPUP) {
            org.telegram.utils.BenchGramVisualStarsHelper.showTopUpDialog(getParentActivity(), currentAccount, getResourceProvider(), () -> {
                org.telegram.ui.Stars.StarsController.getInstance(currentAccount).invalidateBalance();
                if (listView != null && listView.adapter != null) {
                    listView.adapter.update(true);
                }
            });
        }
    }

    private void showQuickRepliesDialog() {
        if (getParentActivity() == null) {
            return;
        }
        java.util.LinkedHashMap<String, String> map = SharedSettings.getBenchGramQuickReplies();
        org.telegram.ui.ActionBar.AlertDialog.Builder builder = new org.telegram.ui.ActionBar.AlertDialog.Builder(getParentActivity(), getResourceProvider());
        builder.setTitle(getString(R.string.BenchGramManageQuickReplies));
        if (map.isEmpty()) {
            builder.setMessage(getString(R.string.BenchGramNoQuickReplies));
        } else {
            final java.util.ArrayList<String> keys = new java.util.ArrayList<>(map.keySet());
            CharSequence[] rows = new CharSequence[keys.size()];
            for (int i = 0; i < keys.size(); i++) {
                String k = keys.get(i);
                rows[i] = "/" + k + " — " + map.get(k);
            }
            builder.setItems(rows, (dialog, which) -> showEditQuickReplyDialog(keys.get(which), map.get(keys.get(which))));
        }
        builder.setPositiveButton(getString(R.string.BenchGramAddQuickReply), (dialog, which) -> showEditQuickReplyDialog(null, null));
        builder.setNegativeButton(getString(R.string.Close), null);
        showDialog(builder.create());
    }

    private void showEditQuickReplyDialog(String existingKey, String existingVal) {
        if (getParentActivity() == null) {
            return;
        }
        android.widget.LinearLayout layout = new android.widget.LinearLayout(getParentActivity());
        layout.setOrientation(android.widget.LinearLayout.VERTICAL);
        int pad = org.telegram.messenger.AndroidUtilities.dp(20);
        layout.setPadding(pad, org.telegram.messenger.AndroidUtilities.dp(8), pad, 0);

        android.widget.EditText keyEdit = new android.widget.EditText(getParentActivity());
        keyEdit.setHint(getString(R.string.BenchGramQuickReplyShortcut));
        keyEdit.setSingleLine(true);
        if (existingKey != null) {
            keyEdit.setText(existingKey);
        }
        layout.addView(keyEdit);

        android.widget.EditText valEdit = new android.widget.EditText(getParentActivity());
        valEdit.setHint(getString(R.string.BenchGramQuickReplyText));
        if (existingVal != null) {
            valEdit.setText(existingVal);
        }
        layout.addView(valEdit);

        org.telegram.ui.ActionBar.AlertDialog.Builder builder = new org.telegram.ui.ActionBar.AlertDialog.Builder(getParentActivity(), getResourceProvider());
        builder.setTitle(getString(existingKey == null ? R.string.BenchGramAddQuickReply : R.string.BenchGramManageQuickReplies));
        builder.setView(layout);
        builder.setPositiveButton(getString(R.string.Save), (dialog, which) -> {
            String k = keyEdit.getText().toString().trim().replace("/", "").replace(" ", "");
            String v = valEdit.getText().toString().trim();
            if (!k.isEmpty() && !v.isEmpty()) {
                java.util.LinkedHashMap<String, String> map = SharedSettings.getBenchGramQuickReplies();
                if (existingKey != null && !existingKey.equals(k)) {
                    map.remove(existingKey);
                }
                map.put(k, v);
                SharedSettings.saveBenchGramQuickReplies(map);
            }
            showQuickRepliesDialog();
        });
        if (existingKey != null) {
            builder.setNeutralButton(getString(R.string.Delete), (dialog, which) -> {
                java.util.LinkedHashMap<String, String> map = SharedSettings.getBenchGramQuickReplies();
                map.remove(existingKey);
                SharedSettings.saveBenchGramQuickReplies(map);
                showQuickRepliesDialog();
            });
        }
        builder.setNegativeButton(getString(R.string.Cancel), null);
        showDialog(builder.create());
    }

    @Override
    protected boolean onLongClick(UItem item, View view, int position, float x, float y) {
        return false;
    }
}
