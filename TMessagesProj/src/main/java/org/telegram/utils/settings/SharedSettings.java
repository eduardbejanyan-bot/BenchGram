package org.telegram.utils.settings;

import org.telegram.messenger.BuildConfig;
import org.telegram.ui.ActionBar.SimpleActionBarDoneButton;
import org.telegram.utils.recorder.round.RoundVideoSession;
import org.telegram.utils.recorder.audio.AudioRecordingSession;

public final class SharedSettings {

    public static final BooleanSetting experimentalSettingsAllowed =
        BooleanSetting.of("experimental_settings_allowed", BuildConfig.DEBUG_VERSION);

    public static final BooleanSetting audioRecorderV2Enabled =
        BooleanSetting.of("audio_recorder_v2_enabled", BuildConfig.DEBUG_VERSION);

    public static final EnumSetting<AudioRecordingSession.NoiseSuppression> audioRecorderNoiseSuppression =
        EnumSetting.of("audio_recorder_noise_suppression", AudioRecordingSession.NoiseSuppression.DISABLED);

    public static final BooleanSetting roundVideoCamera2Enabled =
        BooleanSetting.of("round_video_camera2_enabled", BuildConfig.DEBUG_VERSION);

    public static final EnumSetting<RoundVideoSession.OutputResolution> roundVideoOutputResolution =
        EnumSetting.of("round_video_output_resolution", RoundVideoSession.OutputResolution.P480);

    public static final EnumSetting<RoundVideoSession.CameraResolution> roundVideoCameraResolution =
        EnumSetting.of("round_video_camera_resolution", RoundVideoSession.CameraResolution.HIGH);

    public static final EnumSetting<RoundVideoSession.FrameRate> roundVideoFrameRate =
        EnumSetting.of("round_video_frame_rate", RoundVideoSession.FrameRate.FPS_30);

    public static final IntSetting roundVideoVideoBitrate =
        IntSetting.of("round_video_video_bitrate", 1_200_000);

    public static final BooleanSetting roundVideoComposition =
        BooleanSetting.of("round_video_composition", true);

    public static final EnumSetting<RoundVideoSession.CameraFacing> roundVideoLastCamera =
        EnumSetting.of("round_video_last_camera", RoundVideoSession.CameraFacing.FRONT);

    public static final EnumSetting<SimpleActionBarDoneButton.Style> headerDoneButtonStyle =
        EnumSetting.of("header_done_button_style", SimpleActionBarDoneButton.Style.GLASS);

    public static final EnumSetting<SimpleActionBarDoneButton.Shape> headerDoneButtonShape =
        EnumSetting.of("header_done_button_shape", SimpleActionBarDoneButton.Shape.TEXT);

    public static final BooleanSetting benchGramGhostStories =
        BooleanSetting.of("benchgram_ghost_stories", true);

    public static final BooleanSetting benchGramSaveStories =
        BooleanSetting.of("benchgram_save_stories", true);

    public static final BooleanSetting benchGramSaveDeletedMessages =
        BooleanSetting.of("benchgram_save_deleted_messages", true);

    public static final BooleanSetting benchGramSaveViewOnceMedia =
        BooleanSetting.of("benchgram_save_view_once_media", true);

    public static final BooleanSetting benchGramGhostRead =
        BooleanSetting.of("benchgram_ghost_read", true);

    public static final BooleanSetting benchGramGhostTyping =
        BooleanSetting.of("benchgram_ghost_typing", true);

    public static final BooleanSetting benchGramGhostOnline =
        BooleanSetting.of("benchgram_ghost_online", true);

    public static final BooleanSetting benchGramTrackOnlineStatus =
        BooleanSetting.of("benchgram_track_online_status", true);

    public static final BooleanSetting benchGramGhostListen =
        BooleanSetting.of("benchgram_ghost_listen", true);

    public static final BooleanSetting benchGramBlockAds =
        BooleanSetting.of("benchgram_block_ads", true);

    public static final BooleanSetting benchGramSaveRestrictedMedia =
        BooleanSetting.of("benchgram_save_restricted_media", true);

    public static final BooleanSetting benchGramGotoFirstMessage =
        BooleanSetting.of("benchgram_goto_first_message", true);

    public static final BooleanSetting benchGramMessageEditHistory =
        BooleanSetting.of("benchgram_message_edit_history", true);

    public static final BooleanSetting benchGramUnlimitedAccounts =
        BooleanSetting.of("benchgram_unlimited_accounts", true);

    public static final BooleanSetting benchGramUnlimitedPins =
        BooleanSetting.of("benchgram_unlimited_pins", true);

    public static final BooleanSetting benchGramShowSeconds =
        BooleanSetting.of("benchgram_show_seconds", true);

    public static final BooleanSetting benchGramMentionAll =
        BooleanSetting.of("benchgram_mention_all", true);

    public static final BooleanSetting benchGramHideStories =
        BooleanSetting.of("benchgram_hide_stories", false);

    public static final BooleanSetting benchGramFastMode =
        BooleanSetting.of("benchgram_fast_mode", true);

    public static final BooleanSetting benchGramQuickReplies =
        BooleanSetting.of("benchgram_quick_replies", true);

    public static final BooleanSetting benchGramCutMessage =
        BooleanSetting.of("benchgram_cut_message", true);

    public static final BooleanSetting benchGramAutoSender =
        BooleanSetting.of("benchgram_auto_sender", true);

    public static final BooleanSetting benchGramTermsAccepted =
        BooleanSetting.of("benchgram_terms_accepted", false);

    public static final BooleanSetting benchGramVisualStarsMode =
        BooleanSetting.of("benchgram_visual_stars_mode", true);

    public static java.util.LinkedHashMap<String, String> getBenchGramQuickReplies() {
        java.util.LinkedHashMap<String, String> map = new java.util.LinkedHashMap<>();
        try {
            String json = SettingsPreferences.get().getString("benchgram_quick_replies_map", "[]");
            org.json.JSONArray arr = new org.json.JSONArray(json);
            for (int i = 0; i < arr.length(); i++) {
                org.json.JSONObject obj = arr.optJSONObject(i);
                if (obj != null) {
                    String k = obj.optString("k", "");
                    String v = obj.optString("v", "");
                    if (!k.isEmpty() && !v.isEmpty()) {
                        map.put(k, v);
                    }
                }
            }
        } catch (Exception ignore) {}
        return map;
    }

    public static void saveBenchGramQuickReplies(java.util.LinkedHashMap<String, String> map) {
        try {
            org.json.JSONArray arr = new org.json.JSONArray();
            for (java.util.Map.Entry<String, String> e : map.entrySet()) {
                org.json.JSONObject obj = new org.json.JSONObject();
                obj.put("k", e.getKey());
                obj.put("v", e.getValue());
                arr.put(obj);
            }
            SettingsPreferences.get().edit().putString("benchgram_quick_replies_map", arr.toString()).apply();
        } catch (Exception ignore) {}
    }

    private SharedSettings() {
    }
}
