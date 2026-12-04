package com.guge.water;

import android.app.AlertDialog;
import android.graphics.drawable.GradientDrawable;
import android.text.InputType;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import com.guge.water.core.Db;
import com.guge.water.ui.CalendarView;
import com.guge.water.ui.IconView;
import com.guge.water.ui.Ui;

import java.time.YearMonth;
import java.util.ArrayList;

public class HistoryPage implements MainActivity.Page {
    private final MainActivity a;
    private final ScrollView sv;
    private final CalendarView cal;
    private final TextView monthLabel, monthStat, dayTitle, daySum;
    private final TextView weightText, periodText;
    private final LinearLayout dayList;
    private YearMonth ym;
    private long selDay;

    public HistoryPage(MainActivity a) {
        this.a = a;
        ym = YearMonth.now();
        selDay = Db.today();
        sv = new ScrollView(a);
        sv.setBackground(new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,
                new int[]{0xFFDCEFF9, 0xFFF6F2FB}));
        LinearLayout root = new LinearLayout(a);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(0, 0, 0, Ui.dp(a, 24));
        sv.addView(root, new ScrollView.LayoutParams(
                ScrollView.LayoutParams.MATCH_PARENT, ScrollView.LayoutParams.WRAP_CONTENT));

        root.addView(Ui.section(a, "喝水日历"));
        LinearLayout navCard = fancy(0xFFE8F6FE, 0xFFFFFFFF);
        LinearLayout nav = Ui.hrow(a);
        nav.addView(Ui.pill(a, "‹ 上月", Ui.SOFT, Ui.PRIMARY_DARK, v -> {
            ym = ym.minusMonths(1);
            refresh();
        }));
        monthLabel = Ui.tv(a, "", 16, Ui.TEXT, true);
        monthLabel.setGravity(android.view.Gravity.CENTER);
        nav.addView(monthLabel, new LinearLayout.LayoutParams(0,
                LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        nav.addView(Ui.pill(a, "下月 ›", Ui.SOFT, Ui.PRIMARY_DARK, v -> {
            ym = ym.plusMonths(1);
            refresh();
        }));
        navCard.addView(nav);
        monthStat = Ui.tv(a, "", 12, Ui.SUB, false);
        monthStat.setPadding(0, Ui.dp(a, 10), 0, 0);
        navCard.addView(monthStat);
        root.addView(navCard);

        LinearLayout calCard = Ui.card(a);
        cal = new CalendarView(a);
        cal.setOnDayClick(d -> { selDay = d; buildDay(); });
        calCard.addView(cal, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT));
        root.addView(calCard);

        root.addView(Ui.section(a, "当日明细"));
        LinearLayout dayCard = Ui.card(a);
        dayTitle = Ui.tv(a, "", 15, Ui.TEXT, true);
        daySum = Ui.tv(a, "", 12, Ui.SUB, false);
        daySum.setPadding(0, Ui.dp(a, 4), 0, Ui.dp(a, 6));
        dayCard.addView(dayTitle);
        dayCard.addView(daySum);
        dayList = new LinearLayout(a);
        dayList.setOrientation(LinearLayout.VERTICAL);
        dayCard.addView(dayList);
        root.addView(dayCard);

        // 健康记录：记体重 / 记月经（从设置页搬来）
        root.addView(Ui.section(a, "健康记录"));
        LinearLayout health = fancy(0xFFFDEFF6, 0xFFFFFFFF);
        LinearLayout htitle = Ui.hrow(a);
        htitle.addView(IconView.of(a, "health", 24));
        TextView ht = Ui.tv(a, "  记体重 · 记月经", 15, Ui.TEXT, true);
        htitle.addView(ht);
        health.addView(htitle);
        health.addView(Ui.divider(a));

        LinearLayout wrow = Ui.hrow(a);
        wrow.addView(IconView.of(a, "weight", 30));
        LinearLayout wcol = new LinearLayout(a);
        wcol.setOrientation(LinearLayout.VERTICAL);
        wcol.setPadding(Ui.dp(a, 10), 0, 0, 0);
        wcol.addView(Ui.tv(a, "体重", 13, Ui.TEXT, true));
        weightText = Ui.tv(a, "", 11, Ui.SUB, false);
        wcol.addView(weightText);
        wrow.addView(wcol, new LinearLayout.LayoutParams(0,
                LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        wrow.addView(Ui.pill(a, "记体重", Ui.PRIMARY, 0xFFFFFFFF, v -> weightDialog()));
        health.addView(wrow);

        health.addView(Ui.divider(a));
        LinearLayout prow = Ui.hrow(a);
        prow.addView(IconView.of(a, "period", 30));
        LinearLayout pcol = new LinearLayout(a);
        pcol.setOrientation(LinearLayout.VERTICAL);
        pcol.setPadding(Ui.dp(a, 10), 0, 0, 0);
        pcol.addView(Ui.tv(a, "经期", 13, Ui.TEXT, true));
        periodText = Ui.tv(a, "", 11, Ui.SUB, false);
        pcol.addView(periodText);
        prow.addView(pcol, new LinearLayout.LayoutParams(0,
                LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        LinearLayout pbtn = Ui.hrow(a);
        pbtn.addView(Ui.pill(a, "开始", Ui.SOFT, Ui.PRIMARY_DARK, v -> {
            Db.I.periodStart(Db.today());
            refresh();
            Ui.toast(a, "已记录开始日");
        }));
        pbtn.addView(new View(a), new LinearLayout.LayoutParams(Ui.dp(a, 6), 1));
        pbtn.addView(Ui.pill(a, "结束", Ui.SOFT, Ui.PRIMARY_DARK, v -> {
            Db.I.periodEnd(Db.today());
            refresh();
            Ui.toast(a, "已记录结束日");
        }));
        prow.addView(pbtn);
        health.addView(prow);
        root.addView(health);
    }

    private LinearLayout fancy(int c1, int c2) {
        LinearLayout l = new LinearLayout(a);
        l.setOrientation(LinearLayout.VERTICAL);
        GradientDrawable g = new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,
                new int[]{c1, c2});
        g.setCornerRadius(Ui.dp(a, 18));
        l.setBackground(g);
        int p = Ui.dp(a, 16);
        l.setPadding(p, p, p, p);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.setMargins(Ui.dp(a, 14), Ui.dp(a, 10), Ui.dp(a, 14), 0);
        l.setLayoutParams(lp);
        return l;
    }

    private void weightDialog() {
        final EditText et = new EditText(a);
        et.setHint("例如 65.5");
        et.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
        et.setSingleLine(true);
        LinearLayout wrap = new LinearLayout(a);
        wrap.setPadding(Ui.dp(a, 20), Ui.dp(a, 12), Ui.dp(a, 20), 0);
        wrap.addView(et, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));
        new AlertDialog.Builder(a).setTitle("记录体重（kg）").setView(wrap)
                .setPositiveButton("保存", (d, w) -> {
                    try {
                        double kg = Double.parseDouble(et.getText().toString().trim());
                        if (kg < 20 || kg > 300) { Ui.toast(a, "请输入 20~300"); return; }
                        Db.I.addWeight(kg, Db.today());
                        Db.I.weight = (int) Math.round(kg);
                        Db.I.write();
                        refresh();
                        Ui.toast(a, "已记录 " + kg + " kg");
                    } catch (Exception e) { Ui.toast(a, "请输入数字"); }
                })
                .setNegativeButton("取消", null).show();
    }

    public View view() { return sv; }

    private void buildDay() {
        int sum = Db.I.sumDay(selDay);
        int goal = Math.max(1, Db.I.goal);
        dayTitle.setText(Db.dateText(selDay) + (selDay == Db.today() ? " · 今天" : ""));
        daySum.setText("共 " + sum + " ml / 目标 " + goal + " ml"
                + (sum >= goal ? "  ·  已达标 ✓" : ""));
        dayList.removeAllViews();
        ArrayList<Db.Rec> rs = Db.I.recDay(selDay);
        if (rs.isEmpty()) {
            TextView t = Ui.tv(a, "这天没有喝水记录", 13, Ui.SUB, false);
            t.setPadding(0, Ui.dp(a, 6), 0, 0);
            dayList.addView(t);
            return;
        }
        for (final Db.Rec r : rs) {
            Db.Drink d = Db.I.drink(r.drink);
            LinearLayout row = Ui.hrow(a);
            row.addView(IconView.of(a, d.emoji, 24));
            row.addView(Ui.tv(a, " " + d.name, 14, Ui.TEXT, false));
            row.addView(Ui.tv(a, Db.hhmm(r.t), 11, Ui.SUB, false),
                    new LinearLayout.LayoutParams(0,
                            LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
            row.addView(Ui.tv(a, "+" + r.ml + " ml", 14, Ui.PRIMARY, true));
            TextView del = Ui.pill(a, "✕", 0xFFFDECEC, 0xFFE06767, v -> {
                Db.I.remove(r);
                a.dataChanged();
            });
            del.setPadding(Ui.dp(a, 10), Ui.dp(a, 3), Ui.dp(a, 10), Ui.dp(a, 3));
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT);
            lp.setMargins(Ui.dp(a, 10), 0, 0, 0);
            row.addView(del, lp);
            LinearLayout.LayoutParams rp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT);
            rp.setMargins(0, Ui.dp(a, 5), 0, Ui.dp(a, 5));
            dayList.addView(row, rp);
        }
    }

    @Override
    public void refresh() {
        monthLabel.setText(ym.getYear() + " 年 " + ym.getMonthValue() + " 月");
        int total = 0, reached = 0, withData = 0;
        int goal = Math.max(1, Db.I.goal);
        for (int d = 1; d <= ym.lengthOfMonth(); d++) {
            int s = Db.I.sumDay(ym.atDay(d).toEpochDay());
            total += s;
            if (s >= goal) reached++;
            if (s > 0) withData++;
        }
        monthStat.setText("本月共 " + total + " ml  ·  达标 " + reached + " 天  ·  日均 "
                + (withData == 0 ? 0 : total / withData) + " ml");
        cal.setMonth(ym);
        cal.setSelected(selDay);
        weightText.setText(Db.I.weightInfo());
        periodText.setText(Db.I.periodInfo());
        buildDay();
    }
}
