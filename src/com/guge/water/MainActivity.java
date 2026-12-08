package com.guge.water;

import android.Manifest;
import android.app.Activity;
import android.app.AlarmManager;
import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.view.Gravity;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.guge.water.core.Db;
import com.guge.water.core.Diagnose;
import com.guge.water.core.Remind;
import com.guge.water.ui.IconView;
import com.guge.water.ui.Ui;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class MainActivity extends Activity {
    public static final int REQ_EXPORT = 101, REQ_IMPORT = 102, REQ_NOTIFY = 103;

    public interface Page {
        View view();
        void refresh();
    }

    private FrameLayout container;
    private Page[] pages;
    private LinearLayout[] tabViews;
    private TextView[] tabLabels;
    private int current = 0;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        Db.init(this);
        Remind.channel(this);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackground(new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,
                new int[]{0xFFDCEFF9, 0xFFF6F2FB}));

        LinearLayout header = new LinearLayout(this);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setBackground(new GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT,
                new int[]{0xFF57C6F2, 0xFF3F8FE0}));
        header.setPadding(Ui.dp(this, 20), Ui.dp(this, 20), Ui.dp(this, 16), Ui.dp(this, 18));
        LinearLayout texts = new LinearLayout(this);
        texts.setOrientation(LinearLayout.VERTICAL);
        TextView title = Ui.tv(this, "喝水打卡", 22, 0xFFFFFFFF, true);
        TextView sub = Ui.tv(this, "无广告 · 无会员 · 数据只存在本机", 11, 0xCCFFFFFF, false);
        sub.setPadding(0, Ui.dp(this, 3), 0, 0);
        texts.addView(title);
        texts.addView(sub);
        header.addView(texts, new LinearLayout.LayoutParams(0,
                LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        header.addView(IconView.of(this, "fish", 44));
        root.addView(header, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));

        container = new FrameLayout(this);
        root.addView(container, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f));

        String[] icons = {"today", "calendar", "stats", "settings"};
        String[] names = {"今日", "日历", "统计", "设置"};
        LinearLayout tabs = new LinearLayout(this);
        tabs.setOrientation(LinearLayout.HORIZONTAL);
        tabs.setBackgroundColor(0xFFFFFFFF);
        tabs.setPadding(Ui.dp(this, 8), Ui.dp(this, 6), Ui.dp(this, 8), Ui.dp(this, 10));
        tabViews = new LinearLayout[4];
        tabLabels = new TextView[4];
        for (int i = 0; i < 4; i++) {
            LinearLayout t = new LinearLayout(this);
            t.setOrientation(LinearLayout.VERTICAL);
            t.setGravity(Gravity.CENTER);
            t.setPadding(0, Ui.dp(this, 5), 0, Ui.dp(this, 4));
            t.addView(IconView.of(this, icons[i], 26));
            TextView lb = Ui.tv(this, names[i], 11, Ui.SUB, false);
            lb.setGravity(Gravity.CENTER);
            t.addView(lb);
            final int idx = i;
            t.setOnClickListener(new View.OnClickListener() {
                public void onClick(View v) { switchTo(idx); }
            });
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0,
                    LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
            lp.setMargins(Ui.dp(this, 3), 0, Ui.dp(this, 3), 0);
            tabs.addView(t, lp);
            tabViews[i] = t;
            tabLabels[i] = lb;
        }
        root.addView(tabs, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));
        setContentView(root);

        pages = new Page[]{new TodayPage(this), new HistoryPage(this),
                new StatsPage(this), new SettingsPage(this)};
        for (Page p : pages) container.addView(p.view(), new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT));
        switchTo(0);
        askPermissions();
    }

    @Override
    protected void onResume() {
        super.onResume();
        Remind.schedule(this);   // 先恢复闹钟，refresh 才能读到真实的到点时间
        refreshAll();
        hintExactAlarm();
    }

    public void switchTo(int i) {
        current = i;
        for (int k = 0; k < pages.length; k++)
            pages[k].view().setVisibility(k == i ? View.VISIBLE : View.GONE);
        for (int k = 0; k < 4; k++) {
            tabLabels[k].setTextColor(k == i ? Ui.PRIMARY : Ui.SUB);
            tabViews[k].setBackground(k == i ? Ui.round(0xFFE6F5FC, 14, this) : null);
        }
        if (pages[i] != null) pages[i].refresh();
    }

    public void refreshAll() {
        if (pages != null) for (Page p : pages) p.refresh();
        Remind.onDataChanged(this);
    }

    public void dataChanged() {
        Db.I.write();
        refreshAll();
        Remind.schedule(this, true);   // 设置变了，必须按新参数重新排程
    }

    private void askPermissions() {
        if (Build.VERSION.SDK_INT >= 33 &&
                checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)
                        != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS}, REQ_NOTIFY);
        }
    }

    private boolean canExact() {
        if (Build.VERSION.SDK_INT < 31) return true;
        AlarmManager am = (AlarmManager) getSystemService(Context.ALARM_SERVICE);
        return am != null && am.canScheduleExactAlarms();
    }

    private void hintExactAlarm() {
        SharedPreferences sp = getSharedPreferences("ui", MODE_PRIVATE);
        if (canExact() || sp.getBoolean("exact_hinted", false)) return;
        sp.edit().putBoolean("exact_hinted", true).apply();
        new AlertDialog.Builder(this)
                .setTitle("允许精确闹钟")
                .setMessage("为了让喝水提醒准时响，需要开启「精确闹钟」权限。是否现在去设置？")
                .setPositiveButton("去开启", (d, w) -> openExactSettings())
                .setNegativeButton("稍后", null)
                .show();
    }

    public void openExactSettings() {
        if (Build.VERSION.SDK_INT >= 31) {
            try {
                startActivity(new Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM,
                        Uri.parse("package:" + getPackageName())));
            } catch (Exception e) {
                Ui.toast(this, "请在系统设置中开启精确闹钟");
            }
        }
    }

    /** 关闭电池优化：国产 ROM 常靠它拦截后台闹钟广播。 */
    public void openBatterySettings() {
        try {
            startActivity(new Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS,
                    Uri.parse("package:" + getPackageName())));
        } catch (Exception e) {
            try {
                startActivity(new Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS));
            } catch (Exception e2) {
                Ui.toast(this, "请在系统设置里把本应用设为「不优化电池」");
            }
        }
    }

    /** 一键去开权限：优先补精确闹钟，否则打开通知设置。 */
    public void openPermissionSettings() {
        if (Build.VERSION.SDK_INT >= 31) {
            AlarmManager am = (AlarmManager) getSystemService(Context.ALARM_SERVICE);
            if (am != null && !am.canScheduleExactAlarms()) {
                try {
                    startActivity(new Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM,
                            Uri.parse("package:" + getPackageName())));
                    return;
                } catch (Exception ignored) { }
            }
        }
        try {
            Intent i = new Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS);
            i.putExtra(Settings.EXTRA_APP_PACKAGE, getPackageName());
            startActivity(i);
        } catch (Exception e) {
            try {
                startActivity(new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                        Uri.parse("package:" + getPackageName())));
            } catch (Exception e2) {
                Ui.toast(this, "请在系统设置里开启通知权限");
            }
        }
    }

    public void testNotify() {
        Remind.channel(this);
        boolean vib = Remind.notify(this, "测试提醒：记得按时喝水哦～");
        Diagnose.show(this, vib);
    }

    public void exportData() {
        Intent i = new Intent(Intent.ACTION_CREATE_DOCUMENT);
        i.addCategory(Intent.CATEGORY_OPENABLE);
        i.setType("application/json");
        i.putExtra(Intent.EXTRA_TITLE, "喝水备份_"
                + new SimpleDateFormat("yyyyMMdd", Locale.CHINA).format(new Date()) + ".json");
        try { startActivityForResult(i, REQ_EXPORT); }
        catch (Exception e) { Ui.toast(this, "无法打开文件选择器"); }
    }

    public void importData() {
        Intent i = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        i.addCategory(Intent.CATEGORY_OPENABLE);
        i.setType("*/*");
        try { startActivityForResult(i, REQ_IMPORT); }
        catch (Exception e) { Ui.toast(this, "无法打开文件选择器"); }
    }

    @Override
    protected void onActivityResult(int req, int res, Intent data) {
        super.onActivityResult(req, res, data);
        if (res != RESULT_OK || data == null || data.getData() == null) return;
        Uri u = data.getData();
        try {
            if (req == REQ_EXPORT) {
                OutputStream os = getContentResolver().openOutputStream(u);
                if (os != null) {
                    os.write(Db.I.exportJson().getBytes("UTF-8"));
                    os.close();
                }
                Toast.makeText(this, "备份已导出", Toast.LENGTH_SHORT).show();
            } else if (req == REQ_IMPORT) {
                InputStream is = getContentResolver().openInputStream(u);
                ByteArrayOutputStream bo = new ByteArrayOutputStream();
                byte[] buf = new byte[4096];
                int n;
                while (is != null && (n = is.read(buf)) > 0) bo.write(buf, 0, n);
                if (is != null) is.close();
                String s = new String(bo.toByteArray(), "UTF-8");
                if (Db.I.importJson(s)) {
                    refreshAll();
                    Remind.schedule(this, true);
                    Toast.makeText(this, "导入成功", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(this, "文件格式不正确", Toast.LENGTH_SHORT).show();
                }
            }
        } catch (Exception e) {
            Toast.makeText(this, "操作失败：" + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }
}
