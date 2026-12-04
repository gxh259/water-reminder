package com.guge.water.ui;

import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

public class Ui {
    public static final int BG = 0xFFF3F8FB;
    public static final int CARD = 0xFFFFFFFF;
    public static final int PRIMARY = 0xFF2FA8E1;
    public static final int PRIMARY_DARK = 0xFF1B7FB5;
    public static final int ACCENT = 0xFF35C6C0;
    public static final int TEXT = 0xFF16323F;
    public static final int SUB = 0xFF7B96A5;
    public static final int LINE = 0xFFE3EEF3;
    public static final int GOOD = 0xFF37C6A0;
    public static final int WARN = 0xFFF5A742;
    public static final int SOFT = 0xFFEAF5FA;

    public static int dp(Context c, float v) {
        return Math.round(v * c.getResources().getDisplayMetrics().density);
    }

    public static GradientDrawable round(int fill, float radiusDp, Context c) {
        GradientDrawable g = new GradientDrawable();
        g.setColor(fill);
        g.setCornerRadius(dp(c, radiusDp));
        return g;
    }

    public static GradientDrawable outlined(int fill, int stroke, float radiusDp, Context c) {
        GradientDrawable g = round(fill, radiusDp, c);
        g.setStroke(dp(c, 1), stroke);
        return g;
    }

    public static TextView tv(Context c, CharSequence s, float sp, int color, boolean bold) {
        TextView t = new TextView(c);
        t.setText(s);
        t.setTextSize(sp);
        t.setTextColor(color);
        if (bold) t.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
        return t;
    }

    public static TextView pill(Context c, String s, int fill, int fg, View.OnClickListener l) {
        TextView t = tv(c, s, 13, fg, false);
        t.setBackground(round(fill, 18, c));
        t.setPadding(dp(c, 14), dp(c, 8), dp(c, 14), dp(c, 8));
        t.setGravity(Gravity.CENTER);
        if (l != null) { t.setOnClickListener(l); t.setClickable(true); }
        return t;
    }

    public static TextView button(Context c, String s, int fill, int fg, View.OnClickListener l) {
        TextView t = tv(c, s, 15, fg, true);
        t.setBackground(round(fill, 14, c));
        t.setPadding(dp(c, 16), dp(c, 12), dp(c, 16), dp(c, 12));
        t.setGravity(Gravity.CENTER);
        t.setOnClickListener(l);
        return t;
    }

    public static LinearLayout card(Context c) {
        LinearLayout l = new LinearLayout(c);
        l.setOrientation(LinearLayout.VERTICAL);
        l.setBackground(round(CARD, 18, c));
        int p = dp(c, 16);
        l.setPadding(p, p, p, p);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.setMargins(dp(c, 14), dp(c, 10), dp(c, 14), 0);
        l.setLayoutParams(lp);
        return l;
    }

    public static LinearLayout hrow(Context c) {
        LinearLayout l = new LinearLayout(c);
        l.setOrientation(LinearLayout.HORIZONTAL);
        l.setGravity(Gravity.CENTER_VERTICAL);
        return l;
    }

    public static View divider(Context c) {
        View v = new View(c);
        v.setBackgroundColor(LINE);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dp(c, 1));
        lp.setMargins(0, dp(c, 10), 0, dp(c, 10));
        v.setLayoutParams(lp);
        return v;
    }

    public static TextView section(Context c, String s) {
        TextView t = tv(c, s, 13, SUB, true);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.setMargins(dp(c, 18), dp(c, 16), dp(c, 18), dp(c, 2));
        t.setLayoutParams(lp);
        return t;
    }

    public static void toast(Context c, String s) {
        Toast.makeText(c, s, Toast.LENGTH_SHORT).show();
    }

    public static int mix(int from, int to, float f) {
        int a = (int) (Color.alpha(from) + (Color.alpha(to) - Color.alpha(from)) * f);
        int r = (int) (Color.red(from) + (Color.red(to) - Color.red(from)) * f);
        int g = (int) (Color.green(from) + (Color.green(to) - Color.green(from)) * f);
        int b = (int) (Color.blue(from) + (Color.blue(to) - Color.blue(from)) * f);
        return Color.argb(a, r, g, b);
    }
}
