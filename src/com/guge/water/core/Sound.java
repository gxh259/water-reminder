package com.guge.water.core;

import android.content.Context;
import android.media.AudioManager;
import android.media.ToneGenerator;
import android.os.Handler;
import android.os.Looper;

public class Sound {
    private static ToneGenerator drink, remind;
    private static int drinkStream = -1, remindStream = -1;

    /** 优先闹钟流（静音 / 勿扰下仍可响）；闹钟音量为 0 时退回媒体流。 */
    private static int bestStream(Context c) {
        try {
            AudioManager am = (AudioManager) c.getSystemService(Context.AUDIO_SERVICE);
            if (am != null && am.getStreamVolume(AudioManager.STREAM_ALARM) == 0)
                return AudioManager.STREAM_MUSIC;
        } catch (Throwable ignored) { }
        return AudioManager.STREAM_ALARM;
    }

    private static ToneGenerator tone(ToneGenerator cur, int curStream, int stream, int vol)
            throws Exception {
        if (cur != null && curStream == stream) return cur;
        if (cur != null) { try { cur.release(); } catch (Throwable ignored) { } }
        return new ToneGenerator(stream, vol);
    }

    private static void beep(ToneGenerator t, int ms) {
        try { t.startTone(ToneGenerator.TONE_PROP_BEEP, ms); }
        catch (Throwable ignored) { }
    }

    /** 打卡成功的轻提示音。 */
    public static void play(Context c) {
        if (!Db.I.drinkSound) return;
        try {
            int stream = bestStream(c);
            drink = tone(drink, drinkStream, stream, 55);
            drinkStream = stream;
            beep(drink, 110);
        } catch (Throwable ignored) { }
    }

    /** 提醒音：两声短 beep；走闹钟音频流，不依赖通知渠道。 */
    public static void playReminder(Context c) {
        if (!Db.I.sound) return;
        try {
            int stream = bestStream(c);
            remind = tone(remind, remindStream, stream, 100);
            remindStream = stream;
            beep(remind, 220);
            new Handler(Looper.getMainLooper()).postDelayed(new Runnable() {
                public void run() { beep(remind, 220); }
            }, 300);
        } catch (Throwable ignored) { }
    }

    public static String volumeText(Context c) {
        try {
            AudioManager am = (AudioManager) c.getSystemService(Context.AUDIO_SERVICE);
            if (am == null) return "音量：读取失败";
            return "音量：闹钟 " + am.getStreamVolume(AudioManager.STREAM_ALARM) + "/"
                    + am.getStreamMaxVolume(AudioManager.STREAM_ALARM)
                    + " · 通知 " + am.getStreamVolume(AudioManager.STREAM_NOTIFICATION) + "/"
                    + am.getStreamMaxVolume(AudioManager.STREAM_NOTIFICATION)
                    + " · 媒体 " + am.getStreamVolume(AudioManager.STREAM_MUSIC) + "/"
                    + am.getStreamMaxVolume(AudioManager.STREAM_MUSIC);
        } catch (Throwable t) { return "音量：读取失败"; }
    }
}
