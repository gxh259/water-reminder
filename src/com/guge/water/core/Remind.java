package com.guge.water.core;

import android.app.AlarmManager;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Build;

import com.guge.water.MainActivity;
import com.guge.water.QuickDrinkReceiver;
import com.guge.water.R;
import com.guge.water.RemindReceiver;
import com.guge.water.SnoozeReceiver;
import com.guge.water.WaterWidget;

import java.util.Calendar;

public class Remind {
    public static final String ACTION_REMIND = "com.guge.water.REMIND";
    public static final String ACTION_QUICK = "com.guge.water.QUICK";
    public static final String ACTION_SNOOZE = "com.guge.water.SNOOZE";
    // v3：渠道彻底静音、不振动，声音与振动全部由 App 自己触发。
    public static final String CHANNEL = "water_remind_v3";
    private static final String[] OLD_CHANNELS = {"water_remind", "water_remind_v2"};
    public static final int NOTIFY_ID = 1001;
    private static final int REQ_ALARM = 1;

    private static final String PREF = "alarm_state";
    private static final String KEY_NEXT = "next_at";
    private static final String KEY_LAST = "last_fire";

    public static int flags() {
        int f = PendingIntent.FLAG_UPDATE_CURRENT;
        if (Build.VERSION.SDK_INT >= 23) f |= PendingIntent.FLAG_IMMUTABLE;
        return f;
    }

    private static SharedPreferences prefs(Context c) {
        return c.getApplicationContext().getSharedPreferences(PREF, Context.MODE_PRIVATE);
    }

    public static long nextAt(Context c) { return prefs(c).getLong(KEY_NEXT, 0); }
    public static long lastFire(Context c) { return prefs(c).getLong(KEY_LAST, 0); }

    public static PendingIntent alarmPi(Context c) {
        Intent i = new Intent(c, RemindReceiver.class).setAction(ACTION_REMIND);
        return PendingIntent.getBroadcast(c, REQ_ALARM, i, flags());
    }

    public static PendingIntent quickPi(Context c) {
        Intent i = new Intent(c, QuickDrinkReceiver.class).setAction(ACTION_QUICK);
        return PendingIntent.getBroadcast(c, 11, i, flags());
    }

    public static PendingIntent snoozePi(Context c) {
        Intent i = new Intent(c, SnoozeReceiver.class).setAction(ACTION_SNOOZE);
        return PendingIntent.getBroadcast(c, 12, i, flags());
    }

    public static void cancel(Context c) {
        AlarmManager am = (AlarmManager) c.getSystemService(Context.ALARM_SERVICE);
        if (am != null) am.cancel(alarmPi(c));
        prefs(c).edit().remove(KEY_NEXT).apply();
    }

    /**
     * 恢复已排定的闹钟：时间保持不变，只把闹钟重新挂上。
     * 旧实现每次都 computeNext(now)，导致每次打开 App 都把提醒往后推一个间隔，永远不响。
     */
    public static void schedule(Context c) { schedule(c, false); }

    /**
     * @param force true = 设置改变 / 刚触发过 / 开机，按当前时间重新计算下一次；
     *              false = 沿用已排定时间（若已过期则重算）。
     */
    public static void schedule(Context c, boolean force) {
        Db.init(c);
        if (!Db.I.remindOn) { cancel(c); return; }
        long now = System.currentTimeMillis();
        long stored = prefs(c).getLong(KEY_NEXT, 0);
        long target = (force || stored <= now + 1000L)
                ? computeNext(now) : stored;
        prefs(c).edit().putLong(KEY_NEXT, target).apply();
        setAt(c, target);   // 每次都重设，保证系统闹钟还在（同时间重复设置是幂等的）
    }

    public static void scheduleAt(Context c, long t) {
        Db.init(c);
        prefs(c).edit().putLong(KEY_NEXT, t).apply();
        setAt(c, t);
    }

    /** 提醒真正触发后调用：记录触发时间并排下一次。 */
    public static void onFired(Context c) {
        prefs(c).edit().putLong(KEY_LAST, System.currentTimeMillis()).apply();
        schedule(c, true);
    }

    private static void setAt(Context c, long t) {
        AlarmManager am = (AlarmManager) c.getSystemService(Context.ALARM_SERVICE);
        if (am == null) return;
        PendingIntent pi = alarmPi(c);
        PendingIntent show = PendingIntent.getActivity(c, 40,
                new Intent(c, MainActivity.class), flags());
        try {
            am.setAlarmClock(new AlarmManager.AlarmClockInfo(t, show), pi);
        } catch (Exception e) {
            try {
                am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, t, pi);
            } catch (Exception e2) {
                am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, t, pi);
            }
        }
    }

    private static boolean inRange(int v, int a, int b) {
        return a <= b ? (v >= a && v < b) : (v >= a || v < b);
    }

    public static long computeNext(long now) {
        Db d = Db.I;
        long min = now + Math.max(5, d.intervalMin) * 60000L;
        long t = min - (min % 60000L);
        int start = d.startHour * 60, end = d.endHour * 60;
        for (int i = 0; i < 400; i++) {
            Calendar cal = Calendar.getInstance();
            cal.setTimeInMillis(t);
            int mod = cal.get(Calendar.HOUR_OF_DAY) * 60 + cal.get(Calendar.MINUTE);
            // allDay=true 时忽略时段限制；免打扰始终生效。
            boolean active = d.allDay
                    || (start <= end ? (mod >= start && mod < end) : (mod >= start || mod < end));
            boolean dnd = d.dndOn && inRange(mod, d.dndStart * 60, d.dndEnd * 60);
            if (active && !dnd) return t;
            t += 15 * 60000L;
        }
        return min;
    }

    /** 渠道不再承载声音/振动，这里只确保存在，不删除（删了会丢通知）。 */
    public static void rebuildChannel(Context c) { channel(c); }

    public static void channel(Context c) {
        Db.init(c);
        if (Build.VERSION.SDK_INT >= 26) {
            NotificationManager nm = (NotificationManager) c.getSystemService(Context.NOTIFICATION_SERVICE);
            // 旧渠道的声音/振动设置被系统锁定，覆盖安装后无法再改，直接清掉。
            for (String old : OLD_CHANNELS)
                if (nm.getNotificationChannel(old) != null) nm.deleteNotificationChannel(old);
            if (nm.getNotificationChannel(CHANNEL) != null) return;
            NotificationChannel ch = new NotificationChannel(CHANNEL, "喝水提醒",
                    NotificationManager.IMPORTANCE_HIGH);
            ch.setDescription("定时提醒你喝水打卡");
            ch.setVibrationPattern(new long[]{0});
            ch.enableVibration(false);
            ch.setSound(null, null);   // 声音由 Sound 用闹钟音频流播放
            ch.setLockscreenVisibility(Notification.VISIBILITY_PUBLIC);
            nm.createNotificationChannel(ch);
        }
    }

    /** @return 振动器调用是否成功（供诊断面板展示）。 */
    public static boolean notify(Context c, String text) {
        Db.init(c);
        channel(c);
        NotificationManager nm = (NotificationManager) c.getSystemService(Context.NOTIFICATION_SERVICE);
        PendingIntent content = PendingIntent.getActivity(c, 10,
                new Intent(c, MainActivity.class), flags());

        Notification.Builder b = Build.VERSION.SDK_INT >= 26
                ? new Notification.Builder(c, CHANNEL) : new Notification.Builder(c);
        b.setSmallIcon(R.drawable.ic_stat_water)
                .setContentTitle("该喝水啦")
                .setContentText(text)
                .setContentIntent(content)
                .setAutoCancel(true)
                .setPriority(Notification.PRIORITY_HIGH)
                .setCategory(Notification.CATEGORY_REMINDER)
                .setVisibility(Notification.VISIBILITY_PUBLIC)
                .setWhen(System.currentTimeMillis())
                .setShowWhen(true);

        b.addAction(new Notification.Action.Builder(
                R.drawable.ic_stat_water, "喝了一杯", quickPi(c)).build());
        b.addAction(new Notification.Action.Builder(
                R.drawable.ic_stat_water, "10分钟后", snoozePi(c)).build());

        nm.cancel(NOTIFY_ID);
        try { nm.notify(NOTIFY_ID, b.build()); } catch (Exception ignored) { }

        // 声音与振动都由 App 自己触发：不受前台策略、渠道静音、勿扰强度影响。
        boolean vib = Vibe.play(c);
        Sound.playReminder(c);
        return vib;
    }

    public static void onDataChanged(Context c) {
        WaterWidget.refresh(c);
    }
}
