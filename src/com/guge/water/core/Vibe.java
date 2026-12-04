package com.guge.water.core;

import android.Manifest;
import android.content.Context;
import android.content.pm.PackageManager;
import android.media.AudioManager;
import android.os.Build;
import android.os.VibrationAttributes;
import android.os.VibrationEffect;
import android.os.Vibrator;

/**
 * 振动由 App 直接驱动，完全绕开通知渠道。
 * 关键：不要用 USAGE_NOTIFICATION —— 静音/勿扰模式、或系统把「通知振动强度」调低时，
 * 系统会静默丢弃这类振动（调用不抛异常、返回成功，但马达不动）。
 * 这里改用闹钟级振动（API 33+），旧系统用不带属性的调用，波形去掉前导 0 以兼容部分 ROM。
 */
public class Vibe {
    private static final long[][] PATTERNS = {
            {150, 100, 150},
            {250, 120, 250},
            {400, 150, 400, 150, 400}
    };

    public static boolean hasPermission(Context c) {
        return c.checkSelfPermission(Manifest.permission.VIBRATE)
                == PackageManager.PERMISSION_GRANTED;
    }

    public static String strengthText() {
        switch (Db.I.vibrateStrength) {
            case 0: return "轻柔";
            case 2: return "强";
            default: return "标准";
        }
    }

    private static long[] pattern() {
        int s = Db.I.vibrateStrength;
        if (s < 0 || s >= PATTERNS.length) s = 1;
        long[] src = PATTERNS[s];
        long[] out = new long[src.length];
        System.arraycopy(src, 0, out, 0, src.length);
        return out;
    }

    /** @return 是否成功调用了振动器；系统仍可能因静音 / ROM 策略静默丢弃。 */
    public static boolean play(Context c) {
        if (!Db.I.vibrate) return false;
        try {
            if (!hasPermission(c)) return false;
            Vibrator v = (Vibrator) c.getSystemService(Context.VIBRATOR_SERVICE);
            if (v == null || !v.hasVibrator()) return false;
            long[] p = pattern();
            if (Build.VERSION.SDK_INT >= 26) {
                VibrationEffect e = effect(v, p);
                if (!vibrateAsAlarm(v, e)) v.vibrate(e);
            } else {
                v.vibrate(p, -1);
            }
            return true;
        } catch (Throwable t) {
            return fallback(c);
        }
    }

    private static VibrationEffect effect(Vibrator v, long[] p) {
        try {
            if (v.hasAmplitudeControl()) {
                int[] amp = new int[p.length];
                for (int i = 0; i < p.length; i++) amp[i] = (i % 2 == 0) ? 255 : 0;
                return VibrationEffect.createWaveform(p, amp, -1);
            }
        } catch (Throwable ignored) { }
        return VibrationEffect.createWaveform(p, -1);
    }

    /** 闹钟级振动：静音 / 勿扰 / 「通知振动强度」都不会抑制它。 */
    private static boolean vibrateAsAlarm(Vibrator v, VibrationEffect e) {
        if (Build.VERSION.SDK_INT < 33) return false;
        try {
            VibrationAttributes at = new VibrationAttributes.Builder()
                    .setUsage(VibrationAttributes.USAGE_ALARM).build();
            v.vibrate(e, at);
            return true;
        } catch (Throwable t) {
            return false;
        }
    }

    private static boolean fallback(Context c) {
        try {
            Vibrator v = (Vibrator) c.getSystemService(Context.VIBRATOR_SERVICE);
            if (v == null || !v.hasVibrator()) return false;
            if (Build.VERSION.SDK_INT >= 26)
                v.vibrate(VibrationEffect.createOneShot(600, 255));
            else v.vibrate(600);
            return true;
        } catch (Throwable t) { return false; }
    }

    /** 振动没生效时给出可自查的原因；一切正常返回 null。 */
    public static String problem(Context c) {
        if (!Db.I.vibrate) return "「提醒振动」开关没打开";
        if (!hasPermission(c)) return "系统未授予振动权限（部分国产 ROM 需单独允许）";
        Vibrator v = (Vibrator) c.getSystemService(Context.VIBRATOR_SERVICE);
        if (v == null || !v.hasVibrator()) return "这台设备没有振动马达";
        AudioManager am = (AudioManager) c.getSystemService(Context.AUDIO_SERVICE);
        if (am != null && am.getRingerMode() == AudioManager.RINGER_MODE_SILENT)
            return "手机处于静音模式，部分 ROM 会屏蔽振动";
        return null;
    }
}
