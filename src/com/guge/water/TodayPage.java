package com.guge.water;

import android.app.AlertDialog;
import android.graphics.drawable.GradientDrawable;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import com.guge.water.core.Db;
import com.guge.water.core.Sound;
import com.guge.water.ui.IconView;
import com.guge.water.ui.Ui;
import com.guge.water.ui.WaveView;

import java.util.ArrayList;

public class TodayPage implements MainActivity.Page {
    private final MainActivity a;
    private final ScrollView sv;
    private final LinearLayout root;
    private final WaveView wave;
    private final TextView amount, goalText, remain, percentText, dateText;
    private final LinearLayout dotsBox, bubbleBox, cupBox, listBox;
    private String drinkId;
    private int cupMl;

    public TodayPage(MainActivity a) {
        this.a = a;
        drinkId = Db.I.defaultDrink;
        cupMl = Db.I.defaultCup;

        sv = new ScrollView(a);
        sv.setBackground(new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,
                new int[]{0xFFDCEFF9, 0xFFF6F2FB}));
        root = new LinearLayout(a);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(0, 0, 0, Ui.dp(a, 24));
        sv.addView(root, new ScrollView.LayoutParams(
                ScrollView.LayoutParams.MATCH_PARENT, ScrollView.LayoutParams.WRAP_CONTENT));

        // 顶部：日期 / 今日总量 / 缺口 / 进度点
        LinearLayout head = new LinearLayout(a);
        head.setOrientation(LinearLayout.VERTICAL);
        head.setPadding(Ui.dp(a, 20), Ui.dp(a, 18), Ui.dp(a, 20), Ui.dp(a, 6));
        LinearLayout line1 = Ui.hrow(a);
        line1.addView(Ui.tv(a, "今日饮水", 13, Ui.SUB, true),
                new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        dateText = Ui.tv(a, "", 12, Ui.SUB, false);
        line1.addView(dateText);
        head.addView(line1);

        LinearLayout line2 = Ui.hrow(a);
        amount = Ui.tv(a, "0", 40, Ui.PRIMARY, true);
        goalText = Ui.tv(a, "", 13, Ui.SUB, false);
        goalText.setPadding(Ui.dp(a, 6), 0, 0, 0);
        LinearLayout left = Ui.hrow(a);
        left.addView(amount);
        left.addView(goalText);
        line2.addView(left, new LinearLayout.LayoutParams(0,
                LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        remain = Ui.pill(a, "", 0xFFFFF1E0, 0xFFE08020, null);
        line2.addView(remain);
        head.addView(line2);

        dotsBox = Ui.hrow(a);
        LinearLayout.LayoutParams dlp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, Ui.dp(a, 12));
        dlp.setMargins(0, Ui.dp(a, 12), 0, Ui.dp(a, 4));
        head.addView(dotsBox, dlp);
        root.addView(head);

        // 中央大水滴 + 插画装饰
        FrameLayout stage = new FrameLayout(a);
        wave = new WaveView(a);
        stage.addView(wave, new FrameLayout.LayoutParams(
                Ui.dp(a, 220), Ui.dp(a, 250), Gravity.CENTER));
        FrameLayout.LayoutParams fishLp = new FrameLayout.LayoutParams(
                Ui.dp(a, 46), Ui.dp(a, 46), Gravity.RIGHT | Gravity.BOTTOM);
        fishLp.setMargins(0, 0, Ui.dp(a, 16), Ui.dp(a, 22));
        stage.addView(IconView.of(a, "fish", 46), fishLp);
        FrameLayout.LayoutParams starLp = new FrameLayout.LayoutParams(
                Ui.dp(a, 26), Ui.dp(a, 26), Gravity.LEFT | Gravity.TOP);
        starLp.setMargins(Ui.dp(a, 22), Ui.dp(a, 24), 0, 0);
        stage.addView(IconView.of(a, "star", 26), starLp);
        root.addView(stage, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, Ui.dp(a, 250)));
        percentText = Ui.tv(a, "", 13, Ui.SUB, true);
        percentText.setGravity(Gravity.CENTER);
        percentText.setPadding(0, Ui.dp(a, 2), 0, Ui.dp(a, 8));
        root.addView(percentText);

        // 快捷饮品（渐变卡片）
        LinearLayout quick = fancyCard(0xFFE8F6FE, 0xFFFFFFFF);
        quick.addView(Ui.tv(a, "快捷饮品 · 点一下就记一杯", 13, Ui.TEXT, true));
        bubbleBox = new LinearLayout(a);
        bubbleBox.setOrientation(LinearLayout.VERTICAL);
        quick.addView(bubbleBox);

        LinearLayout plusBtn = new LinearLayout(a);
        plusBtn.setGravity(Gravity.CENTER);
        GradientDrawable pg = new GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT,
                new int[]{0xFF4FC3F7, 0xFF2F8FD1});
        pg.setCornerRadius(Ui.dp(a, 34));
        plusBtn.setBackground(pg);
        plusBtn.addView(IconView.of(a, "plus", 34));
        plusBtn.setOnClickListener(v -> record(cupMl));
        LinearLayout plusRow = Ui.hrow(a);
        plusRow.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams plp = new LinearLayout.LayoutParams(
                Ui.dp(a, 68), Ui.dp(a, 68));
        plp.setMargins(0, Ui.dp(a, 12), 0, Ui.dp(a, 10));
        plusRow.addView(plusBtn, plp);
        quick.addView(plusRow);
        quick.addView(Ui.divider(a));
        quick.addView(Ui.tv(a, "自定义杯量（ml）", 12, Ui.SUB, true));
        cupBox = new LinearLayout(a);
        cupBox.setOrientation(LinearLayout.VERTICAL);
        quick.addView(cupBox);
        LinearLayout manage = Ui.hrow(a);
        manage.setGravity(Gravity.CENTER);
        manage.setBackground(Ui.round(Ui.SOFT, 14, a));
        manage.setPadding(Ui.dp(a, 10), Ui.dp(a, 8), Ui.dp(a, 10), Ui.dp(a, 8));
        manage.addView(IconView.of(a, "settings", 18));
        TextView mt = Ui.tv(a, "  管理饮品与杯量", 12, Ui.PRIMARY_DARK, true);
        manage.addView(mt);
        manage.setOnClickListener(v -> DrinkManager.show(a, () -> a.dataChanged()));
        LinearLayout.LayoutParams mp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        mp.setMargins(0, Ui.dp(a, 12), 0, 0);
        quick.addView(manage, mp);
        root.addView(quick);

        // 今日记录
        root.addView(Ui.section(a, "今日记录"));
        LinearLayout listCard = Ui.card(a);
        listBox = new LinearLayout(a);
        listBox.setOrientation(LinearLayout.VERTICAL);
        listCard.addView(listBox);
        root.addView(listCard);
    }

    private LinearLayout fancyCard(int c1, int c2) {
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

    public View view() { return sv; }

    private void flow(LinearLayout box, ArrayList<View> items, int perRow) {
        box.removeAllViews();
        LinearLayout row = null;
        for (int i = 0; i < items.size(); i++) {
            if (i % perRow == 0) {
                row = Ui.hrow(a);
                row.setGravity(Gravity.CENTER);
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

    private View bubble(final Db.Drink d) {
        LinearLayout b = new LinearLayout(a);
        b.setOrientation(LinearLayout.VERTICAL);
        b.setGravity(Gravity.CENTER);
        b.setBackground(Ui.round(0xFFF0F8FC, 38, a));
        b.setPadding(Ui.dp(a, 4), Ui.dp(a, 6), Ui.dp(a, 4), Ui.dp(a, 6));
        View ic = IconView.of(a, d.emoji, 30);
        b.addView(ic);
        TextView n = Ui.tv(a, d.name, 10, Ui.TEXT, true);
        n.setGravity(Gravity.CENTER);
        TextView m = Ui.tv(a, d.ml + "ml", 10, Ui.SUB, false);
        m.setGravity(Gravity.CENTER);
        b.addView(n);
        b.addView(m);
        b.setOnClickListener(v -> {
            drinkId = d.id;
            cupMl = d.ml;
            record(d.ml);
            buildCups();
        });
        return b;
    }

    private void buildBubbles() {
        ArrayList<View> items = new ArrayList<>();
        int n = Math.min(4, Db.I.drinks.size());
        for (int i = 0; i < n; i++) items.add(bubble(Db.I.drinks.get(i)));
        LinearLayout more = new LinearLayout(a);
        more.setOrientation(LinearLayout.VERTICAL);
        more.setGravity(Gravity.CENTER);
        more.setBackground(Ui.round(0xFFEAF5FA, 38, a));
        View ic = IconView.of(a, "cup", 28);
        TextView t = Ui.tv(a, "更多", 10, Ui.SUB, false);
        t.setGravity(Gravity.CENTER);
        more.addView(ic);
        more.addView(t);
        more.setOnClickListener(v -> moreDialog());
        items.add(more);
        bubbleBox.removeAllViews();
        LinearLayout row = null;
        for (int i = 0; i < items.size(); i++) {
            if (i % 3 == 0) {
                row = Ui.hrow(a);
                row.setGravity(Gravity.CENTER);
                row.setPadding(0, Ui.dp(a, 6), 0, Ui.dp(a, 6));
                bubbleBox.addView(row, new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT));
            }
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    Ui.dp(a, 78), Ui.dp(a, 78));
            lp.setMargins(Ui.dp(a, 5), 0, Ui.dp(a, 5), 0);
            row.addView(items.get(i), lp);
        }
    }

    private void moreDialog() {
        final ArrayList<Db.Drink> ds = Db.I.drinks;
        String[] names = new String[ds.size()];
        for (int i = 0; i < ds.size(); i++)
            names[i] = ds.get(i).name + "  ·  " + ds.get(i).ml + " ml";
        new AlertDialog.Builder(a).setTitle("选择饮品")
                .setItems(names, (d, w) -> {
                    Db.Drink k = ds.get(w);
                    drinkId = k.id;
                    cupMl = k.ml;
                    record(k.ml);
                    buildCups();
                })
                .setNegativeButton("取消", null).show();
    }

    private void buildCups() {
        ArrayList<View> items = new ArrayList<>();
        for (final Integer ml : Db.I.cups) {
            boolean on = ml == cupMl;
            items.add(Ui.pill(a, String.valueOf(ml),
                    on ? Ui.PRIMARY : Ui.SOFT,
                    on ? 0xFFFFFFFF : Ui.SUB, v -> {
                        cupMl = ml;
                        buildCups();
                    }));
        }
        items.add(Ui.pill(a, "自定义", Ui.SOFT, Ui.SUB, v -> customDialog()));
        flow(cupBox, items, 4);
    }

    private void customDialog() {
        final EditText et = new EditText(a);
        et.setInputType(InputType.TYPE_CLASS_NUMBER);
        et.setHint("输入 ml，例如 350");
        LinearLayout wrap = new LinearLayout(a);
        wrap.setPadding(Ui.dp(a, 20), Ui.dp(a, 12), Ui.dp(a, 20), 0);
        wrap.addView(et, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));
        new AlertDialog.Builder(a).setTitle("自定义喝水量").setView(wrap)
                .setPositiveButton("记录", (d, w) -> {
                    try {
                        int ml = Integer.parseInt(et.getText().toString().trim());
                        if (ml > 0 && ml <= 3000) record(ml);
                        else Ui.toast(a, "请输入 1~3000 之间的数值");
                    } catch (Exception e) { Ui.toast(a, "请输入数字"); }
                })
                .setNegativeButton("取消", null).show();
    }

    private void record(int ml) {
        Db.I.add(ml, drinkId, System.currentTimeMillis());
        Sound.play(a);
        a.dataChanged();
        Ui.toast(a, "已记录 +" + ml + " ml");
    }

    private void buildDots(int today, int goal) {
        dotsBox.removeAllViews();
        int total = Math.min(12, Math.max(1,
                (int) Math.ceil(goal / (float) Math.max(1, Db.I.defaultCup))));
        int lit = (int) Math.round(today / (float) goal * total);
        for (int i = 0; i < total; i++) {
            View v = new View(a);
            v.setBackground(Ui.round(i < lit ? Ui.PRIMARY : 0xFFD8E9F2, 6, a));
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, Ui.dp(a, 10), 1f);
            lp.setMargins(Ui.dp(a, 3), 0, Ui.dp(a, 3), 0);
            dotsBox.addView(v, lp);
        }
    }

    private void buildList() {
        listBox.removeAllViews();
        ArrayList<Db.Rec> rs = Db.I.recDay(Db.today());
        if (rs.isEmpty()) {
            TextView t = Ui.tv(a, "还没有记录，先喝第一杯吧～", 13, Ui.SUB, false);
            t.setPadding(0, Ui.dp(a, 6), 0, Ui.dp(a, 6));
            listBox.addView(t);
            return;
        }
        for (final Db.Rec r : rs) {
            Db.Drink d = Db.I.drink(r.drink);
            LinearLayout row = Ui.hrow(a);
            row.addView(IconView.of(a, d.emoji, 26));
            LinearLayout mid = new LinearLayout(a);
            mid.setOrientation(LinearLayout.VERTICAL);
            mid.setPadding(Ui.dp(a, 10), 0, 0, 0);
            mid.addView(Ui.tv(a, d.name, 14, Ui.TEXT, true));
            mid.addView(Ui.tv(a, Db.hhmm(r.t), 11, Ui.SUB, false));
            row.addView(mid, new LinearLayout.LayoutParams(0,
                    LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
            row.addView(Ui.tv(a, "+" + r.ml + " ml", 14, Ui.PRIMARY, true));
            TextView del = Ui.pill(a, "✕", 0xFFFDECEC, 0xFFE06767, v -> {
                Db.I.remove(r);
                a.dataChanged();
            });
            del.setPadding(Ui.dp(a, 10), Ui.dp(a, 4), Ui.dp(a, 10), Ui.dp(a, 4));
            LinearLayout.LayoutParams dp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT);
            dp.setMargins(Ui.dp(a, 10), 0, 0, 0);
            row.addView(del, dp);
            LinearLayout.LayoutParams rp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT);
            rp.setMargins(0, Ui.dp(a, 6), 0, Ui.dp(a, 6));
            listBox.addView(row, rp);
            listBox.addView(Ui.divider(a));
        }
    }

    @Override
    public void refresh() {
        int today = Db.I.sumDay(Db.today());
        int goal = Math.max(1, Db.I.goal);
        dateText.setText(Db.dateText(Db.today()) + " · 今天");
        amount.setText(String.valueOf(today));
        goalText.setText("/ " + goal + " ml");
        int diff = goal - today;
        remain.setText(diff > 0 ? "还差 " + diff + " ml" : "已达标，太棒了");
        remain.setBackground(Ui.round(diff > 0 ? 0xFFFFF1E0 : 0xFFE2F7EE, 16, a));
        remain.setTextColor(diff > 0 ? 0xFFE08020 : 0xFF1E9E70);
        percentText.setText("完成 " + Math.min(999, Math.round(today * 100f / goal))
                + "%  ·  连续打卡 " + Db.I.streak() + " 天  ·  还差 "
                + Math.max(0, diff) + " ml");
        wave.setLevel(today / (float) goal);
        if (!Db.I.drinks.isEmpty() && Db.I.drink(drinkId) == Db.I.drinks.get(0)
                && !drinkId.equals(Db.I.drinks.get(0).id)) drinkId = Db.I.drinks.get(0).id;
        buildDots(today, goal);
        buildBubbles();
        buildCups();
        buildList();
    }
}
