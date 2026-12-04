package com.guge.water.core;

import android.Manifest;
import android.app.AlertDialog;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.Context;
import android.content.pm.PackageManager;
import android.media.AudioManager;
import android.os.Build;

/** 把「为什么听不到 / 感觉不到」一次性摆出来，方便自查。 */
public class Diagnose {

    public static String text(Context c, boolean vibOk) {
        StringBuilder s = new StringBuilder();
        s.append("提醒提示音 ").append(Db.I.sound ? "开" : "关")
                .append(" · 提醒振动 ").append(Db.I.vibrate ? "开" : "关")
                .append("（").append(Vibe.strengthText()).append("）\n");

        if (Build.VERSION.SDK_INT >= 33) {
            boolean ok = c.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)
                    == PackageManager.PERMISSION_GRANTED;
            s.append("通知权限：").append(ok ? "已允许" : "未允许 ← 通知不会弹出").append("\n");
        }
        if (Build.VERSION.SDK_INT >= 26) {
            try {
                NotificationManager nm = (NotificationManager)
                        c.getSystemService(Context.NOTIFICATION_SERVICE);
                NotificationChannel ch = nm == null ? null
                        : nm.getNotificationChannel(Remind.CHANNEL);
                if (ch == null) s.append("通知渠道：未创建\n");
                else s.append("通知渠道：").append(
                        ch.getImportance() == NotificationManager.IMPORTANCE_NONE
                                ? "已被关闭 ← 通知不会弹出"
                                : "重要性 " + ch.getImportance()).append("\n");
            } catch (Throwable t) { s.append("通知渠道：读取失败\n"); }
        }
        try {
            AudioManager am = (AudioManager) c.getSystemService(Context.AUDIO_SERVICE);
            if (am != null) {
                int r = am.getRingerMode();
                s.append("响铃模式：").append(
                        r == AudioManager.RINGER_MODE_SILENT ? "静音 ← 可能屏蔽声音"
                                : r == AudioManager.RINGER_MODE_VIBRATE ? "仅振动" : "正常")
                        .append("\n");
            }
        } catch (Throwable ignored) { }
        if (Build.VERSION.SDK_INT >= 23) {
            try {
                NotificationManager nm = (NotificationManager)
                        c.getSystemService(Context.NOTIFICATION_SERVICE);
                if (nm != null) {
                    int f = nm.getCurrentInterruptionFilter();
                    s.append("勿扰模式：").append(
                            f == NotificationManager.INTERRUPTION_FILTER_NONE
                                    ? "完全静音 ← 声音和振动都可能被屏蔽"
                                    : f == NotificationManager.INTERRUPTION_FILTER_ALARMS
                                    ? "仅限闹钟"
                                    : f == NotificationManager.INTERRUPTION_FILTER_PRIORITY
                                    ? "优先模式"
                                    : f == NotificationManager.INTERRUPTION_FILTER_ALL
                                    ? "关闭" : "未知(" + f + ")").append("\n");
                }
            } catch (Throwable ignored) { }
        }
        s.append(Sound.volumeText(c)).append("\n");
        String p = Vibe.problem(c);
        s.append("振动器调用：").append(vibOk ? "成功（不代表系统一定执行）" : "失败")
                .append(p == null ? "" : " · " + p).append("\n");

        s.append("\n提示音与振动已改由 App 直接播放（闹钟音频流 / 闹钟级振动），不再走通知渠道。\n")
                .append("若仍听不到或感觉不到，重点看上面标 ← 的项；\n")
                .append("闹钟音量为 0 时会自动改用媒体音量，两者都为 0 才无声；部分国产 ROM 另有")
                .append("「应用振动」「通知振动强度」总开关，需在系统设置里打开。");
        return s.toString();
    }

    public static void show(Context c, boolean vibOk) {
        try {
            new AlertDialog.Builder(c)
                    .setTitle("提示音与振动诊断")
                    .setMessage(text(c, vibOk))
                    .setPositiveButton("知道了", null)
                    .show();
        } catch (Throwable ignored) { }
    }

    /** 设置页自检：先播一声、振一次，再展示诊断。 */
    public static void selfTest(Context c) {
        boolean vib = Vibe.play(c);
        Sound.playReminder(c);
        show(c, vib);
    }
}
