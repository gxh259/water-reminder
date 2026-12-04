package com.guge.water;

import android.app.AlertDialog;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import com.guge.water.core.Db;
import com.guge.water.ui.IconView;
import com.guge.water.ui.Ui;

import java.util.ArrayList;
import java.util.Collections;

/** 饮品与杯量管理弹窗：从「今日」页打开，不再堆在设置里。 */
public class DrinkManager {
    private static final String[] IDS = {"water", "tea", "milk", "coffee", "juice",
            "soy", "milktea", "soda", "cup", "fish", "star", "heart"};
    private static final String[] LABELS = {"白开水", "茶", "牛奶", "咖啡", "果汁",
            "豆浆", "奶茶", "汽水", "通用杯", "小鱼", "星星", "爱心"};

    private static class Holder {
        MainActivity a;
        LinearLayout drinksBox, cupsBox;
        EditText name, ml, cupInput;
        TextView iconPick;
        String icon = "cup";

        void rebuild() {
            drinksBox.removeAllViews();
            for (final Db.Drink d : Db.I.drinks) {
                LinearLayout row = Ui.hrow(a);
                row.setBackground(Ui.round(0xFFF4FAFD, 12, a));
                row.setPadding(Ui.dp(a, 8), Ui.dp(a, 6), Ui.dp(a, 8), Ui.dp(a, 6));
                row.addView(IconView.of(a, d.emoji, 28));
                TextView t = Ui.tv(a, "  " + d.name + "  ·  " + d.ml + " ml", 13, Ui.TEXT, false);
                row.addView(t, new LinearLayout.LayoutParams(0,
                        LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
                TextView del = Ui.pill(a, "删除", 0xFFFDECEC, 0xFFE06767, v -> {
                    if (Db.I.drinks.size() <= 1) { Ui.toast(a, "至少保留一种饮品"); return; }
                    Db.I.drinks.remove(d);
                    if (Db.I.defaultDrink.equals(d.id)) Db.I.defaultDrink = Db.I.drinks.get(0).id;
                    Db.I.write();
                    rebuild();
                });
                row.addView(del);
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT);
                lp.setMargins(0, Ui.dp(a, 4), 0, Ui.dp(a, 4));
                drinksBox.addView(row, lp);
            }
            cupsBox.removeAllViews();
            ArrayList<Integer> cs = new ArrayList<>(Db.I.cups);
            Collections.sort(cs);
            LinearLayout row = null;
            for (int i = 0; i < cs.size(); i++) {
                if (i % 4 == 0) {
                    row = Ui.hrow(a);
                    cupsBox.addView(row, new LinearLayout.LayoutParams(
                            LinearLayout.LayoutParams.MATCH_PARENT,
                            LinearLayout.LayoutParams.WRAP_CONTENT));
                }
                final Integer ml = cs.get(i);
                TextView t = Ui.pill(a, ml + " ml", Ui.SOFT, Ui.SUB, null);
                t.setOnLongClickListener(v -> {
                    if (Db.I.cups.size() <= 1) { Ui.toast(a, "至少保留一个杯量"); return true; }
                    Db.I.cups.remove(ml);
                    if (Db.I.defaultCup == ml) Db.I.defaultCup = Db.I.cups.get(0);
                    Db.I.write();
                    rebuild();
                    return true;
                });
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0,
                        LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
                lp.setMargins(Ui.dp(a, 3), Ui.dp(a, 3), Ui.dp(a, 3), Ui.dp(a, 3));
                row.addView(t, lp);
            }
        }
    }

    private static EditText input(MainActivity a, String hint, boolean number) {
        EditText e = new EditText(a);
        e.setHint(hint);
        e.setSingleLine(true);
        e.setTextSize(13);
        if (number) e.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
        e.setBackground(Ui.round(Ui.SOFT, 10, a));
        e.setPadding(Ui.dp(a, 12), Ui.dp(a, 8), Ui.dp(a, 12), Ui.dp(a, 8));
        return e;
    }

    public static void show(final MainActivity a, final Runnable after) {
        final Holder h = new Holder();
        h.a = a;
        ScrollView sv = new ScrollView(a);
        LinearLayout root = new LinearLayout(a);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(Ui.dp(a, 18), Ui.dp(a, 10), Ui.dp(a, 18), Ui.dp(a, 10));
        sv.addView(root, new ScrollView.LayoutParams(
                ScrollView.LayoutParams.MATCH_PARENT, ScrollView.LayoutParams.WRAP_CONTENT));

        root.addView(Ui.tv(a, "饮品（点图标可换，删除即时生效）", 13, Ui.TEXT, true));
        h.drinksBox = new LinearLayout(a);
        h.drinksBox.setOrientation(LinearLayout.VERTICAL);
        root.addView(h.drinksBox);

        root.addView(Ui.divider(a));
        root.addView(Ui.tv(a, "添加自定义饮品", 13, Ui.TEXT, true));
        LinearLayout form = new LinearLayout(a);
        form.setOrientation(LinearLayout.VERTICAL);
        form.setPadding(0, Ui.dp(a, 6), 0, 0);
        h.name = input(a, "名称，例如 柠檬水", false);
        h.ml = input(a, "默认容量 ml，例如 300", true);
        h.iconPick = Ui.button(a, "图标：通用杯  ▾", Ui.SOFT, Ui.PRIMARY_DARK, v ->
                new AlertDialog.Builder(a).setTitle("选一个插画图标")
                        .setItems(LABELS, (d, w) -> {
                            h.icon = IDS[w];
                            h.iconPick.setText("图标：" + LABELS[w] + "  ▾");
                        }).show());
        TextView add = Ui.button(a, "＋ 添加饮品", Ui.PRIMARY, 0xFFFFFFFF, v -> {
            String n = h.name.getText().toString().trim();
            if (n.isEmpty()) { Ui.toast(a, "请输入名称"); return; }
            int m;
            try { m = Integer.parseInt(h.ml.getText().toString().trim()); }
            catch (Exception e) { m = 250; }
            m = Math.max(10, Math.min(3000, m));
            Db.I.drinks.add(new Db.Drink("u" + System.currentTimeMillis(), n, h.icon,
                    0xFF38A9EE, m));
            Db.I.write();
            h.name.setText("");
            h.ml.setText("");
            h.rebuild();
            Ui.toast(a, "已添加 " + n);
        });
        form.addView(h.name);
        form.addView(h.ml);
        form.addView(h.iconPick);
        form.addView(add);
        root.addView(form);

        root.addView(Ui.divider(a));
        root.addView(Ui.tv(a, "常用杯量（长按删除）", 13, Ui.TEXT, true));
        h.cupsBox = new LinearLayout(a);
        h.cupsBox.setOrientation(LinearLayout.VERTICAL);
        root.addView(h.cupsBox);
        LinearLayout cupAdd = Ui.hrow(a);
        h.cupInput = input(a, "新杯量 ml", true);
        cupAdd.addView(h.cupInput, new LinearLayout.LayoutParams(0,
                LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        cupAdd.addView(Ui.pill(a, "添加", Ui.PRIMARY, 0xFFFFFFFF, v -> {
            try {
                int m = Integer.parseInt(h.cupInput.getText().toString().trim());
                if (m <= 0 || m > 3000) { Ui.toast(a, "请输入 1~3000"); return; }
                if (!Db.I.cups.contains(m)) Db.I.cups.add(m);
                Db.I.write();
                h.cupInput.setText("");
                h.rebuild();
            } catch (Exception e) { Ui.toast(a, "请输入数字"); }
        }));
        root.addView(cupAdd);

        h.rebuild();
        sv.setLayoutParams(new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT, Ui.dp(a, 430)));
        new AlertDialog.Builder(a)
                .setTitle("管理饮品与杯量")
                .setView(sv)
                .setPositiveButton("完成", (d, w) -> { if (after != null) after.run(); })
                .setNegativeButton("取消", null)
                .show();
    }
}
