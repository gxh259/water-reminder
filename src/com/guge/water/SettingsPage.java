package com.guge.water;

import android.app.AlarmManager;
import android.content.Context;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Switch;
import android.widget.TextView;

import com.guge.water.core.Db;
import com.guge.water.core.Diagnose;
import com.guge.water.core.Remind;
import com.guge.water.core.Sound;
import com.guge.water.core.Vibe;
import com.guge.water.ui.IconView;
import com.guge.water.ui.Ui;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Locale;

public class SettingsPage implements MainActivity.Page {
    private final MainActivity a;
    private final ScrollView sv;
    private final TextView goalLabel, weightLabel, startLabel, endLabel, dndStartLabel, dndEndLabel;
    private final TextView nextText;
    private final Switch swRemind, swDnd, swSound, swVibrate, swDrinkSound, swAllDay;
    private final EditText textEdit;
    private final LinearLayout intervalBox, dndTimeRow, exactRow, strengthBox, timeRow;

    private final int[] INTERVALS = {30, 45, 60, 90, 120, 180};

    public SettingsPage(MainActivity a) {
        this.a = a;
        sv = new ScrollView(a);
        sv.setBackground(new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,
                new int[]{0xFFDCEFF9, 0xFFF6F2FB}));
        LinearLayout root = new LinearLayout(a);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(0, 0, 0, Ui.dp(a, 24));
        sv.addView(root, new ScrollView.LayoutParams(
                ScrollView.LayoutParams.MATCH_PARENT, ScrollView.LayoutParams.WRAP_CONTENT));

        // 1. 每日目标
        LinearLayout c1 = card();
        c1.addView(cardTitle("target", "每日喝水目标"));
        goalLabel = valueTv();
        c1.addView(settingRow("每日目标", "按体重推荐约为 体重 × 35 ml",
                stepper(() -> { Db.I.goal = clamp(Db.I.goal - 50, 200, 6000); changed(); },
                        () -> { Db.I.goal = clamp(Db.I.goal + 50, 200, 6000); changed(); }, goalLabel)));
        weightLabel = valueTv();
        c1.addView(Ui.divider(a));
        c1.addView(settingRow("体重（kg）", "用于计算推荐饮水量",
                stepper(() -> { Db.I.weight = clamp(Db.I.weight - 1, 20, 250); changed(); },
                        () -> { Db.I.weight = clamp(Db.I.weight + 1, 20, 250); changed(); }, weightLabel)));
        TextView rec = Ui.button(a, "按体重计算目标", Ui.SOFT, Ui.PRIMARY_DARK, v -> {
            Db.I.goal = clamp(Math.round(Db.I.weight * 35 / 50f) * 50, 200, 6000);
            changed();
            Ui.toast(a, "目标已设为 " + Db.I.goal + " ml");
        });
        LinearLayout.LayoutParams rp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        rp.setMargins(0, Ui.dp(a, 6), 0, 0);
        c1.addView(rec, rp);
        root.addView(c1);

        // 2. 提醒设置
        LinearLayout c2 = card();
        c2.addView(cardTitle("remind", "提醒设置"));
        swRemind = new Switch(a);
        c2.addView(settingRow("开启喝水提醒", "到点推送通知，可直接在通知里记一杯", swRemind));
        c2.addView(Ui.divider(a));
        c2.addView(Ui.tv(a, "提醒间隔", 13, Ui.TEXT, true));
        intervalBox = new LinearLayout(a);
        intervalBox.setOrientation(LinearLayout.VERTICAL);
        c2.addView(intervalBox);

        c2.addView(Ui.divider(a));
        swAllDay = new Switch(a);
        c2.addView(settingRow("全天提醒", "默认开启；关闭后才按下面的提醒时段生效", swAllDay));

        startLabel = valueTv();
        endLabel = valueTv();
        timeRow = Ui.hrow(a);
        timeRow.addView(Ui.tv(a, "提醒时段", 13, Ui.TEXT, true),
                new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        timeRow.addView(stepper(() -> { Db.I.startHour = (Db.I.startHour + 23) % 24; changed(); },
                () -> { Db.I.startHour = (Db.I.startHour + 1) % 24; changed(); }, startLabel));
        timeRow.addView(new View(a), new LinearLayout.LayoutParams(Ui.dp(a, 8), 1));
        timeRow.addView(stepper(() -> { Db.I.endHour = (Db.I.endHour + 23) % 24; changed(); },
                () -> { Db.I.endHour = (Db.I.endHour + 1) % 24; changed(); }, endLabel));
        c2.addView(timeRow);

        c2.addView(Ui.divider(a));
        swDnd = new Switch(a);
        c2.addView(settingRow("免打扰时段", "该时段内不推送提醒", swDnd));
        dndTimeRow = Ui.hrow(a);
        dndStartLabel = valueTv();
        dndEndLabel = valueTv();
        dndTimeRow.addView(stepper(() -> { Db.I.dndStart = (Db.I.dndStart + 23) % 24; changed(); },
                () -> { Db.I.dndStart = (Db.I.dndStart + 1) % 24; changed(); }, dndStartLabel));
        dndTimeRow.addView(new View(a), new LinearLayout.LayoutParams(Ui.dp(a, 8), 1));
        dndTimeRow.addView(stepper(() -> { Db.I.dndEnd = (Db.I.dndEnd + 23) % 24; changed(); },
                () -> { Db.I.dndEnd = (Db.I.dndEnd + 1) % 24; changed(); }, dndEndLabel));
        c2.addView(dndTimeRow);

        c2.addView(Ui.divider(a));
        c2.addView(Ui.tv(a, "提醒文案", 13, Ui.TEXT, true));
        textEdit = new EditText(a);
        textEdit.setSingleLine(true);
        textEdit.setTextSize(13);
        textEdit.setTextColor(Ui.TEXT);
        textEdit.setBackground(Ui.round(Ui.SOFT, 10, a));
        textEdit.setPadding(Ui.dp(a, 12), Ui.dp(a, 10), Ui.dp(a, 12), Ui.dp(a, 10));
        textEdit.addTextChangedListener(new TextWatcher() {
            public void beforeTextChanged(CharSequence s, int x, int y, int z) { }
            public void onTextChanged(CharSequence s, int x, int y, int z) { }
            public void afterTextChanged(Editable s) {
                Db.I.remindText = s.toString();
                Db.I.write();
            }
        });
        c2.addView(textEdit, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));
        nextText = Ui.tv(a, "", 12, Ui.SUB, false);
        nextText.setPadding(0, Ui.dp(a, 10), 0, 0);
        c2.addView(nextText);
        LinearLayout btnRow = Ui.hrow(a);
        btnRow.addView(Ui.button(a, "发送测试提醒", Ui.PRIMARY, 0xFFFFFFFF,
                v -> a.testNotify()), new LinearLayout.LayoutParams(0,
                LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        LinearLayout.LayoutParams bp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        bp.setMargins(0, Ui.dp(a, 10), 0, 0);
        c2.addView(btnRow, bp);
        LinearLayout extraRow = Ui.hrow(a);
        extraRow.addView(Ui.button(a, "提醒 / 声音自检", Ui.SOFT, Ui.PRIMARY_DARK,
                v -> Diagnose.selfTest(a)), new LinearLayout.LayoutParams(0,
                LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        extraRow.addView(new View(a), new LinearLayout.LayoutParams(Ui.dp(a, 8), 1));
        extraRow.addView(Ui.button(a, "关闭电池优化", Ui.SOFT, Ui.PRIMARY_DARK,
                v -> a.openBatterySettings()), new LinearLayout.LayoutParams(0,
                LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        LinearLayout.LayoutParams xp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        xp.setMargins(0, Ui.dp(a, 8), 0, 0);
        c2.addView(extraRow, xp);
        exactRow = Ui.hrow(a);
        exactRow.addView(Ui.button(a, "通知 / 闹钟权限", Ui.SOFT, Ui.PRIMARY_DARK,
                v -> a.openPermissionSettings()), new LinearLayout.LayoutParams(0,
                LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        LinearLayout.LayoutParams ep = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        ep.setMargins(0, Ui.dp(a, 8), 0, 0);
        c2.addView(exactRow, ep);
        root.addView(c2);

        // 3. 声音与触感
        LinearLayout c3 = card();
        c3.addView(cardTitle("sound", "提示音与触感"));
        swSound = new Switch(a);
        c3.addView(settingRow("提醒提示音", "用闹钟音量播放，静音时也能听到", swSound));
        swVibrate = new Switch(a);
        c3.addView(settingRow("提醒振动", "闹钟级振动，不受通知渠道静音影响", swVibrate));
        swDrinkSound = new Switch(a);
        c3.addView(settingRow("喝水音效", "打卡成功时播放一声轻提示音", swDrinkSound));
        TextView trySound = Ui.button(a, "试听喝水音效", Ui.SOFT, Ui.PRIMARY_DARK,
                v -> Sound.play(a));
        LinearLayout.LayoutParams tp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        tp.setMargins(0, Ui.dp(a, 6), 0, 0);
        c3.addView(trySound, tp);

        c3.addView(Ui.divider(a));
        c3.addView(Ui.tv(a, "振动强度", 13, Ui.TEXT, true));
        strengthBox = new LinearLayout(a);
        strengthBox.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams sbp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        sbp.setMargins(0, Ui.dp(a, 4), 0, 0);
        c3.addView(strengthBox, sbp);
        root.addView(c3);

        // 4. 关于
        LinearLayout c4 = card();
        c4.addView(cardTitle("drop", "关于 · 喝水打卡 v1.0"));
        TextView about = Ui.tv(a, "纯本地运行，不联网、无广告、无会员、不上传任何数据。\n"
                + "饮品与杯量在「今日」页管理，健康记录在「日历」页，备份在「统计」页。\n"
                + "提醒基于系统闹钟，默认全天有效，重启后自动恢复。长期不响请关闭电池优化。",
                12, Ui.SUB, false);
        about.setPadding(0, Ui.dp(a, 4), 0, 0);
        about.setLineSpacing(Ui.dp(a, 3), 1f);
        c4.addView(about);
        root.addView(c4);

        swRemind.setOnClickListener(v -> { Db.I.remindOn = swRemind.isChecked(); changed(); });
        swAllDay.setOnClickListener(v -> { Db.I.allDay = swAllDay.isChecked(); changed(); });
        swDnd.setOnClickListener(v -> { Db.I.dndOn = swDnd.isChecked(); changed(); });
        swSound.setOnClickListener(v -> {
            Db.I.sound = swSound.isChecked();
            changed();
            if (Db.I.sound) Sound.playReminder(a);   // 打开时立刻试听
        });
        swVibrate.setOnClickListener(v -> {
            Db.I.vibrate = swVibrate.isChecked();
            changed();
            if (Db.I.vibrate) {
                boolean ok = Vibe.play(a);
                String p = Vibe.problem(a);
                Ui.toast(a, ok ? "已开启提醒振动（刚试振了一下）"
                        : "开启失败：" + (p == null ? "系统拦截了振动" : p));
            } else {
                Ui.toast(a, "已关闭提醒振动");
            }
        });
        swDrinkSound.setOnClickListener(v -> {
            Db.I.drinkSound = swDrinkSound.isChecked();
            changed();
        });
    }

    private LinearLayout card() {
        LinearLayout l = new LinearLayout(a);
        l.setOrientation(LinearLayout.VERTICAL);
        GradientDrawable g = new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,
                new int[]{0xFFFFFFFF, 0xFFF7FBFD});
        g.setCornerRadius(Ui.dp(a, 18));
        l.setBackground(g);
        int p = Ui.dp(a, 16);
        l.setPadding(p, p, p, p);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.setMargins(Ui.dp(a, 14), Ui.dp(a, 12), Ui.dp(a, 14), 0);
        l.setLayoutParams(lp);
        return l;
    }

    private LinearLayout cardTitle(String icon, String text) {
        LinearLayout r = Ui.hrow(a);
        r.addView(IconView.of(a, icon, 28));
        TextView t = Ui.tv(a, "  " + text, 16, Ui.TEXT, true);
        r.addView(t);
        LinearLayout line = new LinearLayout(a);
        line.setOrientation(LinearLayout.VERTICAL);
        line.addView(r);
        View bar = new View(a);
        bar.setBackground(Ui.round(Ui.PRIMARY, 3, a));
        LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(
                Ui.dp(a, 40), Ui.dp(a, 3));
        blp.setMargins(0, Ui.dp(a, 8), 0, Ui.dp(a, 6));
        line.addView(bar, blp);
        return line;
    }

    private TextView valueTv() {
        TextView t = Ui.tv(a, "", 14, Ui.PRIMARY_DARK, true);
        t.setPadding(Ui.dp(a, 8), 0, Ui.dp(a, 8), 0);
        return t;
    }

    private LinearLayout settingRow(String label, String sub, View right) {
        LinearLayout r = Ui.hrow(a);
        LinearLayout left = new LinearLayout(a);
        left.setOrientation(LinearLayout.VERTICAL);
        left.addView(Ui.tv(a, label, 14, Ui.TEXT, true));
        if (sub != null) {
            TextView s = Ui.tv(a, sub, 11, Ui.SUB, false);
            s.setPadding(0, Ui.dp(a, 2), 0, 0);
            left.addView(s);
        }
        r.addView(left, new LinearLayout.LayoutParams(0,
                LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        if (right != null) r.addView(right);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.setMargins(0, Ui.dp(a, 8), 0, Ui.dp(a, 8));
        r.setLayoutParams(lp);
        return r;
    }

    private LinearLayout stepper(Runnable dec, Runnable inc, TextView label) {
        LinearLayout l = Ui.hrow(a);
        TextView m = Ui.pill(a, "−", Ui.SOFT, Ui.PRIMARY_DARK, v -> dec.run());
        TextView p = Ui.pill(a, "+", Ui.SOFT, Ui.PRIMARY_DARK, v -> inc.run());
        m.setPadding(Ui.dp(a, 12), Ui.dp(a, 4), Ui.dp(a, 12), Ui.dp(a, 4));
        p.setPadding(Ui.dp(a, 12), Ui.dp(a, 4), Ui.dp(a, 12), Ui.dp(a, 4));
        l.addView(m);
        l.addView(label);
        l.addView(p);
        return l;
    }

    private int clamp(int v, int lo, int hi) { return Math.max(lo, Math.min(hi, v)); }
    private String hh(int h) { return String.format(Locale.CHINA, "%02d:00", h); }

    private void changed() {
        Db.I.write();
        Remind.schedule(a, true);   // 设置变了，强制按新参数重排（否则会沿用旧的到点时间）
        Remind.onDataChanged(a);
        refresh();
    }

    private void flow(LinearLayout box, ArrayList<View> items, int perRow) {
        box.removeAllViews();
        LinearLayout row = null;
        for (int i = 0; i < items.size(); i++) {
            if (i % perRow == 0) {
                row = Ui.hrow(a);
                box.addView(row, new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT));
                row.setPadding(0, Ui.dp(a, 3), 0, Ui.dp(a, 3));
            }
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0,
                    LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
            lp.setMargins(Ui.dp(a, 3), 0, Ui.dp(a, 3), 0);
            row.addView(items.get(i), lp);
        }
    }

    private void buildIntervals() {
        ArrayList<View> items = new ArrayList<>();
        for (final int m : INTERVALS) {
            boolean on = Db.I.intervalMin == m;
            items.add(Ui.pill(a, m + " 分钟", on ? Ui.PRIMARY : Ui.SOFT,
                    on ? 0xFFFFFFFF : Ui.SUB, v -> {
                        Db.I.intervalMin = m;
                        changed();
                    }));
        }
        flow(intervalBox, items, 3);
    }

    public View view() { return sv; }

    @Override
    public void refresh() {
        goalLabel.setText(Db.I.goal + " ml");
        weightLabel.setText(Db.I.weight + " kg");
        startLabel.setText(hh(Db.I.startHour));
        endLabel.setText(hh(Db.I.endHour));
        dndStartLabel.setText(hh(Db.I.dndStart));
        dndEndLabel.setText(hh(Db.I.dndEnd));
        swRemind.setChecked(Db.I.remindOn);
        swAllDay.setChecked(Db.I.allDay);
        swDnd.setChecked(Db.I.dndOn);
        swSound.setChecked(Db.I.sound);
        swVibrate.setChecked(Db.I.vibrate);
        swDrinkSound.setChecked(Db.I.drinkSound);
        if (!textEdit.getText().toString().equals(Db.I.remindText))
            textEdit.setText(Db.I.remindText);
        dndTimeRow.setVisibility(Db.I.dndOn ? View.VISIBLE : View.GONE);
        timeRow.setVisibility(Db.I.allDay ? View.GONE : View.VISIBLE);

        long next = Remind.nextAt(a);
        if (next <= 0 && Db.I.remindOn)
            next = Remind.computeNext(System.currentTimeMillis());
        if (Db.I.remindOn) {
            long mins = Math.max(0, (next - System.currentTimeMillis()) / 60000L);
            boolean skipped = mins > Db.I.intervalMin + 5;
            nextText.setText("下一次提醒："
                    + new SimpleDateFormat("MM-dd HH:mm", Locale.CHINA).format(new Date(next))
                    + "（约 " + mins + " 分钟后）"
                    + (skipped ? "\n⚠ 当前不在提醒时段 / 处于免打扰，已跳过" : ""));
            nextText.setTextColor(skipped ? 0xFFE0642C : Ui.SUB);
        } else {
            nextText.setText("提醒已关闭");
            nextText.setTextColor(Ui.SUB);
        }
        exactRow.setVisibility(View.VISIBLE);   // 始终保留权限入口（含通知权限）
        buildIntervals();
        buildStrength();
    }

    private void buildStrength() {
        ArrayList<View> items = new ArrayList<>();
        String[] names = {"轻柔", "标准", "强"};
        for (int i = 0; i < 3; i++) {
            final int v = i;
            boolean on = Db.I.vibrateStrength == i;
            items.add(Ui.pill(a, names[i], on ? Ui.PRIMARY : Ui.SOFT,
                    on ? 0xFFFFFFFF : Ui.SUB, x -> {
                        Db.I.vibrateStrength = v;
                        changed();
                        Vibe.play(a);      // 换档立刻试振
                    }));
        }
        flow(strengthBox, items, 3);
    }
}
