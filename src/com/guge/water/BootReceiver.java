package com.guge.water;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

import com.guge.water.core.Db;
import com.guge.water.core.Remind;

public class BootReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context c, Intent i) {
        Db.init(c);
        Remind.schedule(c);
        Remind.onDataChanged(c);
    }
}
