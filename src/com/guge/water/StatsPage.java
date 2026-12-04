package com.guge.water;

import android.app.AlertDialog;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import com.guge.water.core.Db;
import com.guge.water.ui.BarChartView;
import com.guge.water.ui.IconView;
import com.guge.water.ui.Ui;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public class StatsPage implements MainActivity.Page {
    private final MainActivity a;
    private final ScrollView sv;
    private final TextView vStreak, vTotal, vDays, vAvg;
    private final TextView bannerLevel, bannerSub, levelDesc;
    private final BarChartView chart7, chart30;
    private final LinearLayout badgeBox;

    public StatsPage(MainActivity a) {
        this.a = a;
        sv = new ScrollView(a);
        sv.setBackground(new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,
                new int[]{0xFFDCEFF9, 0xFFF6F2FB}));
        LinearLayout root = new LinearLayout(a);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(0, 0, 0, Ui.dp(a, 24));
        sv.addView(root, new ScrollView.LayoutParams(
                ScrollView.LayoutParams.MATCH_PARENT, ScrollView.LayoutParams.WRAP_CONTENT));

        // 个人中心横幅
        root.addView(Ui.section(a, "个人中心 · 喝水统计"));
        LinearLayout banner = fancy(0xFF7C6BF0, 0xFF4FC3F7);
        LinearLayout br = Ui.hrow(a);
        br.addView(IconView.of(a, "person", 56));
        LinearLayout bc = new LinearLayout(a);
        bc.setOrientation(LinearLayout.VERTICAL);
        bc.setPadding(Ui.dp(a, 14), 0, 0, 0);
        bannerLevel = Ui.tv(a, "", 19, 0xFFFFFFFF, true);
        bannerSub = Ui.tv(a, "", 12, 0xDDFFFFFF, false);
        bannerSub.setPadding(0, Ui.dp(a, 4), 0, 0);
        bc.addView(bannerLevel);
        bc.addView(bannerSub);
        br.addView(bc, new LinearLayout.LayoutParams(0,
                LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        banner.addView(br);
        root.addView(banner);

        // 四个彩色数据卡片
        LinearLayout r1 = Ui.hrow(a);
        vStreak = stat(r1, "连续打卡", "0 天", 0xFF4FC3F7, 0xFF2F8FD1, "fire");
        vTotal = stat(r1, "累计饮水", "0 L", 0xFF5FD6B4, 0xFF23A98A, "drop");
        root.addView(r1);
        LinearLayout r2 = Ui.hrow(a);
        vDays = stat(r2, "达标天数", "0 天", 0xFFF7B267, 0xFFEF8B3B, "target");
        vAvg = stat(r2, "近 7 天日均", "0 ml", 0xFFB79BF0, 0xFF8A6BE0, "stats");
        root.addView(r2);

        root.addView(Ui.section(a, "饮水趋势"));
        LinearLayout c7 = Ui.card(a);
        chart7 = new BarChartView(a);
        c7.addView(chart7, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, Ui.dp(a, 190)));
        root.addView(c7);
        LinearLayout c30 = Ui.card(a);
        c30.addView(Ui.tv(a, "近 30 天", 12, Ui.SUB, true));
        chart30 = new BarChartView(a);
        LinearLayout.LayoutParams lp30 = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, Ui.dp(a, 190));
        lp30.setMargins(0, Ui.dp(a, 6), 0, 0);
        c30.addView(chart30, lp30);
        root.addView(c30);

        // 水滴等级
        root.addView(Ui.section(a, "水滴等级"));
        LinearLayout lv = fancy(0xFFFDE8F3, 0xFFFFFFFF);
        LinearLayout lr = Ui.hrow(a);
        lr.addView(IconView.of(a, "drop", 44));
        levelDesc = Ui.tv(a, "", 13, Ui.TEXT, true);
        levelDesc.setPadding(Ui.dp(a, 12), 0, 0, 0);
        lr.addView(levelDesc, new LinearLayout.LayoutParams(0,
                LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        lv.addView(lr);
        root.addView(lv);

        // 成就徽章
        root.addView(Ui.section(a, "成就徽章"));
        LinearLayout bc2 = Ui.card(a);
        badgeBox = new LinearLayout(a);
        badgeBox.setOrientation(LinearLayout.VERTICAL);
        bc2.addView(badgeBox);
        root.addView(bc2);

        // 数据备份（从设置页搬来）
        root.addView(Ui.section(a, "数据备份"));
        LinearLayout dc = fancy(0xFFE8F6FE, 0xFFFFFFFF);
        LinearLayout dt = Ui.hrow(a);
        dt.addView(IconView.of(a, "data", 26));
        TextView dtt = Ui.tv(a, "  本地数据 · 可导出到文件", 14, Ui.TEXT, true);
        dt.addView(dtt);
        dc.addView(dt);
        LinearLayout db = Ui.hrow(a);
        db.addView(Ui.button(a, "导出备份", Ui.PRIMARY, 0xFFFFFFFF, v -> a.exportData()),
                new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        db.addView(new View(a), new LinearLayout.LayoutParams(Ui.dp(a, 8), 1));
        db.addView(Ui.button(a, "导入备份", Ui.SOFT, Ui.PRIMARY_DARK, v -> a.importData()),
                new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        LinearLayout.LayoutParams dbp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        dbp.setMargins(0, Ui.dp(a, 12), 0, 0);
        dc.addView(db, dbp);
        TextView clear = Ui.button(a, "清空所有喝水记录", 0xFFFDECEC, 0xFFE06767, v ->
                new AlertDialog.Builder(a).setTitle("确认清空？")
                        .setMessage("所有喝水记录将被删除，设置会保留。此操作不可撤销。")
                        .setPositiveButton("清空", (d, w) -> {
                            Db.I.records.clear();
                            Db.I.write();
                            a.refreshAll();
                            Ui.toast(a, "记录已清空");
                        })
                        .setNegativeButton("取消", null).show());
        LinearLayout.LayoutParams cp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        cp.setMargins(0, Ui.dp(a, 8), 0, 0);
        dc.addView(clear, cp);
        root.addView(dc);
    }

    private LinearLayout fancy(int c1, int c2) {
        LinearLayout l = new LinearLayout(a);
        l.setOrientation(LinearLayout.VERTICAL);
        GradientDrawable g = new GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT,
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

    private TextView stat(LinearLayout row, String label, String value, int c1, int c2, String icon) {
        LinearLayout c = new LinearLayout(a);
        c.setOrientation(LinearLayout.VERTICAL);
        GradientDrawable g = new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,
                new int[]{c1, c2});
        g.setCornerRadius(Ui.dp(a, 16));
        c.setBackground(g);
        c.setPadding(Ui.dp(a, 13), Ui.dp(a, 11), Ui.dp(a, 13), Ui.dp(a, 11));
        LinearLayout top = Ui.hrow(a);
        top.addView(IconView.of(a, icon, 22));
        TextView l = Ui.tv(a, "  " + label, 11, 0xEEFFFFFF, true);
        top.addView(l);
        c.addView(top);
        TextView v = Ui.tv(a, value, 21, 0xFFFFFFFF, true);
        v.setPadding(0, Ui.dp(a, 4), 0, 0);
        c.addView(v);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0,
                LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        lp.setMargins(Ui.dp(a, 14), Ui.dp(a, 5), Ui.dp(a, 0), Ui.dp(a, 5));
        row.addView(c, lp);
        return v;
    }

    private String md(long day) {
        return DateTimeFormatter.ofPattern("M/d").format(LocalDate.ofEpochDay(day));
    }

    private String[] labels(int n) {
        String[] l = new String[n];
        for (int i = 0; i < n; i++) l[i] = md(Db.today() - (n - 1 - i));
        return l;
    }

    private void badge(String icon, String name, boolean got) {
        LinearLayout item = Ui.hrow(a);
        item.setGravity(Gravity.CENTER_VERTICAL);
        item.setBackground(Ui.round(got ? 0xFFE4F5FC : 0xFFF2F6F9, 12, a));
        item.setPadding(Ui.dp(a, 8), Ui.dp(a, 6), Ui.dp(a, 8), Ui.dp(a, 6));
        item.addView(IconView.of(a, got ? icon : "star", 20));
        TextView t = Ui.tv(a, " " + name + (got ? " ✓" : " · 未解锁"), 11,
                got ? Ui.PRIMARY_DARK : Ui.SUB, got);
        item.addView(t);
        LinearLayout row;
        if (badgeBox.getChildCount() == 0 || ((LinearLayout) badgeBox.getChildAt(
                badgeBox.getChildCount() - 1)).getChildCount() >= 2) {
            row = Ui.hrow(a);
            badgeBox.addView(row, new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT));
        } else {
            row = (LinearLayout) badgeBox.getChildAt(badgeBox.getChildCount() - 1);
        }
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0,
                LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        lp.setMargins(Ui.dp(a, 3), Ui.dp(a, 3), Ui.dp(a, 3), Ui.dp(a, 3));
        row.addView(item, lp);
    }

    public View view() { return sv; }

    @Override
    public void refresh() {
        Db d = Db.I;
        int total = d.totalMl();
        vStreak.setText(d.streak() + " 天");
        vTotal.setText(String.format(Locale.CHINA, "%.1f L", total / 1000f));
        vDays.setText(d.daysReached() + " 天");
        vAvg.setText(d.avgLast(7) + " ml");
        chart7.setData(d.lastValues(7), labels(7), d.goal);
        chart30.setData(d.lastValues(30), labels(30), d.goal);

        String[] names = {"水滴初生", "小小水洼", "清澈小溪", "奔腾河流", "宁静湖泊", "广阔海洋"};
        int[] need = {0, 5000, 20000, 50000, 100000, 200000};
        int idx = 0;
        for (int i = 0; i < need.length; i++) if (total >= need[i]) idx = i;
        bannerLevel.setText("Lv." + (idx + 1) + "  " + names[idx]);
        bannerSub.setText("累计 " + String.format(Locale.CHINA, "%.1f", total / 1000f)
                + " L  ·  连续打卡 " + d.streak() + " 天  ·  达标 " + d.daysReached() + " 天");
        levelDesc.setText(idx == need.length - 1
                ? "已是最高等级，保持住！"
                : "再喝 " + String.format(Locale.CHINA, "%.1f", (need[idx + 1] - total) / 1000f)
                + " L 升级为「" + names[idx + 1] + "」");

        badgeBox.removeAllViews();
        int st = d.streak();
        badge("drop", "第一杯", d.records.size() >= 1);
        badge("fire", "连续 3 天", st >= 3);
        badge("fire", "连续 7 天", st >= 7);
        badge("trophy", "连续 30 天", st >= 30);
        badge("target", "单日达标", d.daysReached() >= 1);
        badge("star", "累计 10 L", total >= 10000);
        badge("trophy", "累计 50 L", total >= 50000);
        badge("star", "累计 100 L", total >= 100000);
        badge("cup", "记录 50 杯", d.records.size() >= 50);
        badge("calendar", "达标 30 天", d.daysReached() >= 30);
    }
}
