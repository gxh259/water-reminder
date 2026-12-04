package com.guge.water;

import android.app.NotificationManager;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

import com.guge.water.core.Db;
import com.guge.water.core.Remind;

public class SnoozeReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context c, Intent i) {
        Db.init(c);
        Remind.scheduleAt(c, System.currentTimeMillis() + 10 * 60000L);
        NotificationManager nm = (NotificationManager) c.getSystemService(Context.NOTIFICATION_SERVICE);
        if (nm != null) nm.cancel(Remind.NOTIFY_ID);
    }
}
