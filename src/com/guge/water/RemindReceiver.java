package com.guge.water;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Handler;
import android.os.Looper;

import com.guge.water.core.Db;
import com.guge.water.core.Remind;

public class RemindReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context c, Intent i) {
        Db.init(c);
        Remind.notify(c, Db.I.remindText);
        Remind.schedule(c);
        // 提示音由 App 自己播放，保持进程一小段时间，避免声音被系统回收打断。
        final BroadcastReceiver.PendingResult r = goAsync();
        new Handler(Looper.getMainLooper()).postDelayed(new Runnable() {
            public void run() { r.finish(); }
        }, 1200);
    }
}
