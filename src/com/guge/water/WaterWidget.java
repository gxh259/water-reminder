package com.guge.water;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.widget.RemoteViews;

import com.guge.water.core.Db;
import com.guge.water.core.Remind;

public class WaterWidget extends AppWidgetProvider {

    @Override
    public void onUpdate(Context c, AppWidgetManager m, int[] ids) {
        refresh(c);
    }

    public static void refresh(Context c) {
        Db.init(c);
        AppWidgetManager m = AppWidgetManager.getInstance(c);
        int[] ids = m.getAppWidgetIds(new ComponentName(c, WaterWidget.class));
        if (ids.length == 0) return;
        RemoteViews rv = new RemoteViews(c.getPackageName(), R.layout.widget_layout);
        int today = Db.I.sumDay(Db.today());
        int goal = Math.max(1, Db.I.goal);
        rv.setTextViewText(R.id.widget_amount, String.valueOf(today));
        rv.setTextViewText(R.id.widget_goal, "/ " + goal + " ml");
        rv.setProgressBar(R.id.widget_progress, goal, Math.min(today, goal), false);
        rv.setTextViewText(R.id.widget_add, "+" + Db.I.defaultCup + " ml");
        rv.setOnClickPendingIntent(R.id.widget_add, Remind.quickPi(c));
        rv.setOnClickPendingIntent(R.id.widget_open, PendingIntent.getActivity(c, 30,
                new Intent(c, MainActivity.class), Remind.flags()));
        for (int id : ids) m.updateAppWidget(id, rv);
    }
}
