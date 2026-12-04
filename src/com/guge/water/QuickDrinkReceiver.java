package com.guge.water;

import android.app.NotificationManager;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

import com.guge.water.core.Db;
import com.guge.water.core.Remind;

public class QuickDrinkReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context c, Intent i) {
        Db.init(c);
        Db.I.add(Db.I.defaultCup, Db.I.defaultDrink, System.currentTimeMillis());
        com.guge.water.core.Sound.play(c);
        NotificationManager nm = (NotificationManager) c.getSystemService(Context.NOTIFICATION_SERVICE);
        if (nm != null) nm.cancel(Remind.NOTIFY_ID);
        Remind.onDataChanged(c);
        Remind.schedule(c);
    }
}
