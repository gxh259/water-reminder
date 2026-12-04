package com.guge.water.ui;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.view.View;
import android.widget.LinearLayout;

import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Set;

/** 统一的手绘可爱插画图标：圆润粗描边、糖果色、小腮红和笑脸。 */
public class IconView extends View {
    private static final int OUTLINE = 0xFF3D5A6B;
    private static final int EYE = 0xFF2B4A63;
    private static final int BLUSH = 0x66F58FA8;

    private static final int STRAW = 1, BUBBLE = 2, PEARL = 4, LEAF = 8,
            STEAM = 16, BEANS = 32, ORANGE = 64;

    private static final Set<String> KNOWN = new HashSet<>(Arrays.asList(
            "water", "tea", "milk", "coffee", "juice", "soy", "milktea", "soda",
            "cup", "drop", "today", "calendar", "stats", "settings", "target",
            "sound", "remind", "person", "health", "data", "weight", "period",
            "fire", "trophy", "star", "fish", "plus"));

    private static final HashMap<String, String> MAP = new HashMap<>();
    static {
        MAP.put("💧", "water"); MAP.put("🍵", "tea"); MAP.put("🥛", "milk");
        MAP.put("☕", "coffee"); MAP.put("🍹", "juice"); MAP.put("🫘", "soy");
        MAP.put("🧋", "milktea"); MAP.put("🥤", "soda"); MAP.put("🍋", "juice");
        MAP.put("📅", "calendar"); MAP.put("📊", "stats"); MAP.put("⚙️", "settings");
        MAP.put("⚙", "settings"); MAP.put("🔥", "fire"); MAP.put("🏆", "trophy");
        MAP.put("🌱", "star"); MAP.put("✅", "target"); MAP.put("💯", "star");
        MAP.put("👑", "trophy"); MAP.put("🏅", "trophy"); MAP.put("🎉", "star");
        MAP.put("🏞", "drop"); MAP.put("🌊", "drop"); MAP.put("🏖", "drop");
        MAP.put("🫧", "drop"); MAP.put("🐟", "fish"); MAP.put("⚖️", "weight");
        MAP.put("🌙", "period"); MAP.put("❤️", "health"); MAP.put("➕", "plus");
    }

    public static String normalize(String s) {
        if (s == null || s.isEmpty()) return "cup";
        String r = MAP.get(s);
        if (r != null) return r;
        if (KNOWN.contains(s)) return s;
        return "cup";
    }

    private String name = "water";
    private int tint = 0;
    private float u;
    private Paint fill, line, eye, blush, glint, mouth;

    public IconView(Context c) {
        super(c);
        fill = new Paint(Paint.ANTI_ALIAS_FLAG);
        line = new Paint(Paint.ANTI_ALIAS_FLAG);
        line.setStyle(Paint.Style.STROKE);
        line.setStrokeCap(Paint.Cap.ROUND);
        line.setStrokeJoin(Paint.Join.ROUND);
        line.setColor(OUTLINE);
        eye = new Paint(Paint.ANTI_ALIAS_FLAG);
        eye.setColor(EYE);
        blush = new Paint(Paint.ANTI_ALIAS_FLAG);
        blush.setColor(BLUSH);
        glint = new Paint(Paint.ANTI_ALIAS_FLAG);
        glint.setColor(0xAAFFFFFF);
        mouth = new Paint(Paint.ANTI_ALIAS_FLAG);
        mouth.setStyle(Paint.Style.STROKE);
        mouth.setStrokeCap(Paint.Cap.ROUND);
        mouth.setColor(EYE);
    }

    public void setIcon(String n) { setIcon(n, 0); }

    public void setIcon(String n, int tint) {
        this.name = normalize(n);
        this.tint = tint;
        invalidate();
    }

    public static IconView of(Context c, String n, int sizeDp) {
        IconView v = new IconView(c);
        v.setIcon(n);
        v.setLayoutParams(new LinearLayout.LayoutParams(Ui.dp(c, sizeDp), Ui.dp(c, sizeDp)));
        return v;
    }

    @Override
    protected void onMeasure(int w, int h) {
        int def = Ui.dp(getContext(), 36);
        setMeasuredDimension(resolveSize(def, w), resolveSize(def, h));
    }

    private void rr(Canvas c, float l, float t, float r, float b, float rad, int color) {
        RectF x = new RectF(l * u, t * u, r * u, b * u);
        fill.setColor(color);
        c.drawRoundRect(x, rad * u, rad * u, fill);
        c.drawRoundRect(x, rad * u, rad * u, line);
    }

    private void ci(Canvas c, float x, float y, float r, int color) {
        fill.setColor(color);
        c.drawCircle(x * u, y * u, r * u, fill);
        c.drawCircle(x * u, y * u, r * u, line);
    }

    private void dot(Canvas c, float x, float y, float r, Paint p) {
        c.drawCircle(x * u, y * u, r * u, p);
    }

    private void face(Canvas c, float cx, float cy, float r) {
        dot(c, cx - r * 0.42f, cy - r * 0.10f, r * 0.14f, eye);
        dot(c, cx + r * 0.42f, cy - r * 0.10f, r * 0.14f, eye);
        dot(c, cx - r * 0.78f, cy + r * 0.24f, r * 0.20f, blush);
        dot(c, cx + r * 0.78f, cy + r * 0.24f, r * 0.20f, blush);
        RectF m = new RectF((cx - r * 0.40f) * u, (cy - r * 0.02f) * u,
                (cx + r * 0.40f) * u, (cy + r * 0.72f) * u);
        c.drawArc(m, 15, 150, false, mouth);
    }

    private int liquid(int def) { return tint != 0 ? tint : def; }

    private void glass(Canvas c, int liquid, int deco) {
        Path p = new Path();
        p.moveTo(0.29f * u, 0.31f * u);
        p.lineTo(0.71f * u, 0.31f * u);
        p.lineTo(0.66f * u, 0.85f * u);
        p.lineTo(0.34f * u, 0.85f * u);
        p.close();
        fill.setColor(0xFFF4FBFE);
        c.drawPath(p, fill);
        c.save();
        c.clipPath(p);
        fill.setColor(liquid(liquid));
        c.drawRect(new RectF(0.26f * u, 0.52f * u, 0.74f * u, 0.88f * u), fill);
        if ((deco & PEARL) != 0) {
            fill.setColor(0xFF5B4034);
            for (int i = 0; i < 4; i++)
                c.drawCircle((0.40f + 0.07f * i) * u, (0.76f + (i % 2) * 0.04f) * u, 0.032f * u, fill);
        }
        if ((deco & BEANS) != 0) {
            fill.setColor(0xFFD9B36C);
            for (int i = 0; i < 3; i++)
                c.drawCircle((0.40f + 0.10f * i) * u, 0.74f * u, 0.035f * u, fill);
        }
        if ((deco & BUBBLE) != 0) {
            glint.setColor(0xAAFFFFFF);
            for (int i = 0; i < 3; i++)
                c.drawCircle((0.40f + 0.11f * i) * u, (0.60f + 0.06f * (i % 2)) * u,
                        0.028f * u, glint);
        }
        c.restore();
        c.drawPath(p, line);
        c.drawLine(0.26f * u, 0.31f * u, 0.74f * u, 0.31f * u, line);
        if ((deco & STRAW) != 0) {
            Paint s = new Paint(line);
            s.setStrokeWidth(u * 0.055f);
            s.setColor(0xFFF28BA8);
            c.drawLine(0.62f * u, 0.14f * u, 0.55f * u, 0.56f * u, s);
        }
        if ((deco & LEAF) != 0) {
            fill.setColor(0xFF7FC47A);
            c.drawOval(new RectF(0.37f * u, 0.20f * u, 0.47f * u, 0.30f * u), fill);
        }
        if ((deco & ORANGE) != 0) {
            ci(c, 0.74f, 0.30f, 0.11f, 0xFFF9B24B);
            c.drawLine(0.74f * u, 0.20f * u, 0.74f * u, 0.40f * u, line);
            c.drawLine(0.64f * u, 0.30f * u, 0.84f * u, 0.30f * u, line);
        }
        if ((deco & STEAM) != 0) steam(c);
        face(c, 0.50f, 0.66f, 0.12f);
        // 杯身高光
        c.drawOval(new RectF(0.34f * u, 0.38f * u, 0.38f * u, 0.52f * u), glint);
    }

    private void steam(Canvas c) {
        Path p = new Path();
        p.moveTo(0.42f * u, 0.24f * u);
        p.quadTo(0.36f * u, 0.18f * u, 0.42f * u, 0.12f * u);
        c.drawPath(p, line);
        p.moveTo(0.58f * u, 0.24f * u);
        p.quadTo(0.52f * u, 0.18f * u, 0.58f * u, 0.12f * u);
        c.drawPath(p, line);
    }

    private void mug(Canvas c, int liquid, int deco) {
        rr(c, 0.24f, 0.36f, 0.68f, 0.84f, 0.08f, 0xFFF4FBFE);
        rr(c, 0.26f, 0.50f, 0.66f, 0.82f, 0.06f, liquid(liquid));
        c.drawArc(new RectF(0.62f * u, 0.46f * u, 0.84f * u, 0.72f * u),
                -90, 250, false, line);
        c.drawLine(0.24f * u, 0.36f * u, 0.68f * u, 0.36f * u, line);
        if ((deco & LEAF) != 0) {
            fill.setColor(0xFF7FC47A);
            c.drawOval(new RectF(0.36f * u, 0.24f * u, 0.46f * u, 0.34f * u), fill);
        }
        if ((deco & STEAM) != 0) steam(c);
        face(c, 0.46f, 0.66f, 0.11f);
        c.drawOval(new RectF(0.29f * u, 0.42f * u, 0.33f * u, 0.56f * u), glint);
    }

    private void carton(Canvas c) {
        Path p = new Path();
        p.moveTo(0.30f * u, 0.40f * u);
        p.lineTo(0.50f * u, 0.20f * u);
        p.lineTo(0.70f * u, 0.40f * u);
        p.lineTo(0.70f * u, 0.85f * u);
        p.lineTo(0.30f * u, 0.85f * u);
        p.close();
        fill.setColor(0xFFF7FBFD);
        c.drawPath(p, fill);
        c.drawPath(p, line);
        c.drawLine(0.30f * u, 0.40f * u, 0.70f * u, 0.40f * u, line);
        rr(c, 0.44f, 0.16f, 0.56f, 0.26f, 0.02f, 0xFF8FD2F0);
        rr(c, 0.32f, 0.60f, 0.68f, 0.72f, 0.02f, 0xFF8FD2F0);
        face(c, 0.50f, 0.66f, 0.11f);
    }

    private void takeaway(Canvas c, int liquid, int deco) {
        Path p = new Path();
        p.moveTo(0.31f * u, 0.34f * u);
        p.lineTo(0.69f * u, 0.34f * u);
        p.lineTo(0.65f * u, 0.86f * u);
        p.lineTo(0.35f * u, 0.86f * u);
        p.close();
        fill.setColor(liquid(liquid));
        c.drawPath(p, fill);
        c.drawPath(p, line);
        rr(c, 0.25f, 0.26f, 0.75f, 0.36f, 0.04f, 0xFFFFFFFF);
        if ((deco & STRAW) != 0) {
            Paint s = new Paint(line);
            s.setStrokeWidth(u * 0.055f);
            s.setColor(0xFFF28BA8);
            c.drawLine(0.58f * u, 0.10f * u, 0.52f * u, 0.30f * u, s);
        }
        if ((deco & PEARL) != 0) {
            fill.setColor(0xFF4A352A);
            for (int i = 0; i < 4; i++)
                c.drawCircle((0.40f + 0.07f * i) * u, (0.78f + (i % 2) * 0.03f) * u,
                        0.032f * u, fill);
        }
        if ((deco & STEAM) != 0) steam(c);
        face(c, 0.50f, 0.60f, 0.11f);
    }

    private void drop(Canvas c, int color) {
        Path p = new Path();
        p.moveTo(0.50f * u, 0.08f * u);
        p.cubicTo(0.66f * u, 0.34f * u, 0.84f * u, 0.52f * u, 0.84f * u, 0.66f * u);
        p.cubicTo(0.84f * u, 0.85f * u, 0.66f * u, 0.93f * u, 0.50f * u, 0.93f * u);
        p.cubicTo(0.34f * u, 0.93f * u, 0.16f * u, 0.85f * u, 0.16f * u, 0.66f * u);
        p.cubicTo(0.16f * u, 0.52f * u, 0.34f * u, 0.34f * u, 0.50f * u, 0.08f * u);
        p.close();
        fill.setColor(tint != 0 ? tint : color);
        c.drawPath(p, fill);
        c.drawPath(p, line);
        c.drawOval(new RectF(0.32f * u, 0.36f * u, 0.40f * u, 0.56f * u), glint);
        face(c, 0.50f, 0.63f, 0.16f);
    }

    private void calendar(Canvas c) {
        rr(c, 0.18f, 0.30f, 0.82f, 0.86f, 0.08f, 0xFFFFFFFF);
        rr(c, 0.18f, 0.30f, 0.82f, 0.46f, 0.06f, 0xFFF58FA8);
        ci(c, 0.34f, 0.26f, 0.055f, 0xFFF2C879);
        ci(c, 0.66f, 0.26f, 0.055f, 0xFFF2C879);
        for (int i = 0; i < 3; i++) for (int j = 0; j < 2; j++)
            dot(c, 0.32f + 0.18f * i, 0.56f + 0.14f * j, 0.035f, eye);
        face(c, 0.50f, 0.76f, 0.09f);
    }

    private void stats(Canvas c) {
        rr(c, 0.22f, 0.58f, 0.38f, 0.84f, 0.035f, 0xFF8FD2F0);
        rr(c, 0.42f, 0.42f, 0.58f, 0.84f, 0.035f, 0xFFF5A742);
        rr(c, 0.62f, 0.30f, 0.78f, 0.84f, 0.035f, 0xFF7BD0A8);
        c.drawLine(0.16f * u, 0.86f * u, 0.84f * u, 0.86f * u, line);
        dot(c, 0.30f, 0.52f, 0.035f, eye);
        dot(c, 0.70f, 0.24f, 0.035f, eye);
        face(c, 0.50f, 0.66f, 0.075f);
    }

    private void gear(Canvas c) {
        for (int i = 0; i < 8; i++) {
            c.save();
            c.rotate(i * 45f, 0.50f * u, 0.50f * u);
            rr(c, 0.44f, 0.10f, 0.56f, 0.26f, 0.03f, 0xFF8FD2F0);
            c.restore();
        }
        ci(c, 0.50f, 0.50f, 0.30f, 0xFFBFE4F5);
        ci(c, 0.50f, 0.50f, 0.14f, 0xFFFFFFFF);
        face(c, 0.50f, 0.48f, 0.075f);
    }

    private void target(Canvas c) {
        ci(c, 0.46f, 0.54f, 0.34f, 0xFFFFFFFF);
        ci(c, 0.46f, 0.54f, 0.22f, 0xFFF58FA8);
        ci(c, 0.46f, 0.54f, 0.10f, 0xFFFFFFFF);
        Paint s = new Paint(line);
        s.setStrokeWidth(u * 0.055f);
        c.drawLine(0.66f * u, 0.22f * u, 0.50f * u, 0.48f * u, s);
        face(c, 0.46f, 0.54f, 0.055f);
    }

    private void sound(Canvas c) {
        fill.setColor(0xFF7FC4EF);
        c.drawOval(new RectF(0.24f * u, 0.52f * u, 0.44f * u, 0.68f * u), fill);
        c.drawOval(new RectF(0.52f * u, 0.44f * u, 0.72f * u, 0.60f * u), fill);
        c.drawLine(0.42f * u, 0.56f * u, 0.42f * u, 0.24f * u, line);
        c.drawLine(0.70f * u, 0.48f * u, 0.70f * u, 0.18f * u, line);
        c.drawLine(0.42f * u, 0.24f * u, 0.70f * u, 0.18f * u, line);
        face(c, 0.50f, 0.78f, 0.085f);
    }

    private void remind(Canvas c) {
        ci(c, 0.30f, 0.26f, 0.085f, 0xFFF5A742);
        ci(c, 0.70f, 0.26f, 0.085f, 0xFFF5A742);
        ci(c, 0.50f, 0.56f, 0.32f, 0xFFFFFFFF);
        c.drawLine(0.50f * u, 0.56f * u, 0.50f * u, 0.40f * u, line);
        c.drawLine(0.50f * u, 0.56f * u, 0.62f * u, 0.62f * u, line);
        c.drawLine(0.24f * u, 0.86f * u, 0.32f * u, 0.90f * u, line);
        c.drawLine(0.76f * u, 0.86f * u, 0.68f * u, 0.90f * u, line);
        face(c, 0.50f, 0.68f, 0.09f);
    }

    private void person(Canvas c) {
        ci(c, 0.50f, 0.34f, 0.18f, 0xFFFFFFFF);
        rr(c, 0.24f, 0.58f, 0.76f, 0.88f, 0.16f, 0xFF8FD2F0);
        face(c, 0.50f, 0.34f, 0.10f);
        dot(c, 0.50f, 0.72f, 0.05f, glint);
    }

    private void heart(Canvas c) {
        Path p = new Path();
        p.moveTo(0.50f * u, 0.82f * u);
        p.cubicTo(0.18f * u, 0.56f * u, 0.20f * u, 0.26f * u, 0.36f * u, 0.26f * u);
        p.cubicTo(0.46f * u, 0.26f * u, 0.50f * u, 0.36f * u, 0.50f * u, 0.40f * u);
        p.cubicTo(0.50f * u, 0.36f * u, 0.54f * u, 0.26f * u, 0.64f * u, 0.26f * u);
        p.cubicTo(0.80f * u, 0.26f * u, 0.82f * u, 0.56f * u, 0.50f * u, 0.82f * u);
        p.close();
        fill.setColor(0xFFF58FA8);
        c.drawPath(p, fill);
        c.drawPath(p, line);
        face(c, 0.50f, 0.52f, 0.11f);
    }

    private void data(Canvas c) {
        rr(c, 0.18f, 0.34f, 0.82f, 0.84f, 0.07f, 0xFFF2C879);
        rr(c, 0.18f, 0.28f, 0.48f, 0.40f, 0.04f, 0xFFFFFFFF);
        Paint s = new Paint(line);
        s.setStrokeWidth(u * 0.05f);
        c.drawLine(0.50f * u, 0.48f * u, 0.50f * u, 0.68f * u, s);
        c.drawLine(0.40f * u, 0.60f * u, 0.50f * u, 0.70f * u, s);
        c.drawLine(0.60f * u, 0.60f * u, 0.50f * u, 0.70f * u, s);
        face(c, 0.50f, 0.78f, 0.07f);
    }

    private void weight(Canvas c) {
        rr(c, 0.18f, 0.30f, 0.82f, 0.86f, 0.10f, 0xFFF4FBFE);
        ci(c, 0.50f, 0.56f, 0.20f, 0xFFFFFFFF);
        c.drawLine(0.50f * u, 0.56f * u, 0.60f * u, 0.44f * u, line);
        dot(c, 0.50f, 0.56f, 0.035f, eye);
        face(c, 0.50f, 0.76f, 0.065f);
    }

    private void moon(Canvas c) {
        Path p = new Path();
        p.moveTo(0.62f * u, 0.16f * u);
        p.cubicTo(0.36f * u, 0.22f * u, 0.24f * u, 0.52f * u, 0.38f * u, 0.72f * u);
        p.cubicTo(0.52f * u, 0.92f * u, 0.78f * u, 0.84f * u, 0.86f * u, 0.62f * u);
        p.cubicTo(0.70f * u, 0.68f * u, 0.62f * u, 0.40f * u, 0.62f * u, 0.16f * u);
        p.close();
        fill.setColor(0xFFF7D486);
        c.drawPath(p, fill);
        c.drawPath(p, line);
        star(c, 0.24f, 0.30f, 0.09f, 0xFFFFFFFF);
        star(c, 0.22f, 0.62f, 0.055f, 0xFFFFFFFF);
    }

    private void fire(Canvas c) {
        Path p = new Path();
        p.moveTo(0.50f * u, 0.10f * u);
        p.cubicTo(0.72f * u, 0.36f * u, 0.84f * u, 0.52f * u, 0.78f * u, 0.72f * u);
        p.cubicTo(0.72f * u, 0.92f * u, 0.28f * u, 0.92f * u, 0.22f * u, 0.72f * u);
        p.cubicTo(0.16f * u, 0.54f * u, 0.34f * u, 0.44f * u, 0.36f * u, 0.30f * u);
        p.cubicTo(0.46f * u, 0.40f * u, 0.44f * u, 0.24f * u, 0.50f * u, 0.10f * u);
        p.close();
        fill.setColor(0xFFF5904B);
        c.drawPath(p, fill);
        c.drawPath(p, line);
        Path q = new Path();
        q.moveTo(0.50f * u, 0.48f * u);
        q.cubicTo(0.64f * u, 0.62f * u, 0.64f * u, 0.84f * u, 0.50f * u, 0.84f * u);
        q.cubicTo(0.36f * u, 0.84f * u, 0.36f * u, 0.62f * u, 0.50f * u, 0.48f * u);
        q.close();
        fill.setColor(0xFFF7D486);
        c.drawPath(q, fill);
        face(c, 0.50f, 0.66f, 0.09f);
    }

    private void trophy(Canvas c) {
        Path p = new Path();
        p.moveTo(0.30f * u, 0.24f * u);
        p.lineTo(0.70f * u, 0.24f * u);
        p.lineTo(0.64f * u, 0.62f * u);
        p.lineTo(0.36f * u, 0.62f * u);
        p.close();
        fill.setColor(0xFFF7C95C);
        c.drawPath(p, fill);
        c.drawPath(p, line);
        c.drawArc(new RectF(0.16f * u, 0.26f * u, 0.36f * u, 0.52f * u), 90, 180, false, line);
        c.drawArc(new RectF(0.64f * u, 0.26f * u, 0.84f * u, 0.52f * u), -90, 180, false, line);
        rr(c, 0.44f, 0.62f, 0.56f, 0.78f, 0.02f, 0xFFE0A93B);
        rr(c, 0.32f, 0.78f, 0.68f, 0.88f, 0.03f, 0xFFE0A93B);
        star(c, 0.50f, 0.40f, 0.10f, 0xFFFFFFFF);
    }

    private void star(Canvas c, float cx, float cy, float r, int color) {
        Path p = new Path();
        for (int i = 0; i < 10; i++) {
            double a = -Math.PI / 2 + i * Math.PI / 5;
            float k = (i % 2 == 0) ? r : r * 0.45f;
            float x = (float) (cx + Math.cos(a) * k) * u;
            float y = (float) (cy + Math.sin(a) * k) * u;
            if (i == 0) p.moveTo(x, y); else p.lineTo(x, y);
        }
        p.close();
        fill.setColor(color);
        c.drawPath(p, fill);
        c.drawPath(p, line);
    }

    private void starIcon(Canvas c) {
        star(c, 0.50f, 0.50f, 0.36f, 0xFFF7D486);
        face(c, 0.50f, 0.52f, 0.11f);
    }

    private void fish(Canvas c) {
        fill.setColor(0xFF7FC4EF);
        c.drawOval(new RectF(0.22f * u, 0.40f * u, 0.70f * u, 0.70f * u), fill);
        c.drawOval(new RectF(0.22f * u, 0.40f * u, 0.70f * u, 0.70f * u), line);
        Path t = new Path();
        t.moveTo(0.68f * u, 0.55f * u);
        t.lineTo(0.88f * u, 0.36f * u);
        t.lineTo(0.88f * u, 0.74f * u);
        t.close();
        fill.setColor(0xFF58A9DC);
        c.drawPath(t, fill);
        c.drawPath(t, line);
        dot(c, 0.36f, 0.50f, 0.045f, eye);
        dot(c, 0.34f, 0.62f, 0.05f, blush);
        ci(c, 0.20f, 0.30f, 0.045f, 0xFFFFFFFF);
        ci(c, 0.12f, 0.22f, 0.03f, 0xFFFFFFFF);
    }

    private void plus(Canvas c) {
        Paint s = new Paint(line);
        s.setStrokeWidth(u * 0.13f);
        s.setColor(0xFFFFFFFF);
        c.drawLine(0.28f * u, 0.50f * u, 0.72f * u, 0.50f * u, s);
        c.drawLine(0.50f * u, 0.28f * u, 0.50f * u, 0.72f * u, s);
    }

    @Override
    protected void onDraw(Canvas c) {
        super.onDraw(c);
        u = Math.min(getWidth(), getHeight());
        if (u < 4) return;
        line.setStrokeWidth(u * 0.042f);
        mouth.setStrokeWidth(u * 0.034f);
        switch (name) {
            case "water": glass(c, 0xFF7ED0F2, STRAW | BUBBLE); break;
            case "tea": mug(c, 0xFFA8D58A, LEAF | STEAM); break;
            case "milk": carton(c); break;
            case "coffee": takeaway(c, 0xFFC39A72, STEAM); break;
            case "juice": glass(c, 0xFFF9A85B, STRAW | ORANGE); break;
            case "soy": glass(c, 0xFFE9D3A2, BEANS); break;
            case "milktea": takeaway(c, 0xFFD9B28C, STRAW | PEARL); break;
            case "soda": glass(c, 0xFFF58FB0, STRAW | BUBBLE); break;
            case "cup": glass(c, 0xFF7ED0F2, 0); break;
            case "drop": case "today": drop(c, 0xFF9ADCF5); break;
            case "calendar": calendar(c); break;
            case "stats": stats(c); break;
            case "settings": gear(c); break;
            case "target": target(c); break;
            case "sound": sound(c); break;
            case "remind": remind(c); break;
            case "person": person(c); break;
            case "health": heart(c); break;
            case "data": data(c); break;
            case "weight": weight(c); break;
            case "period": moon(c); break;
            case "fire": fire(c); break;
            case "trophy": trophy(c); break;
            case "star": starIcon(c); break;
            case "fish": fish(c); break;
            case "plus": plus(c); break;
            default: glass(c, 0xFF7ED0F2, 0); break;
        }
    }
}
