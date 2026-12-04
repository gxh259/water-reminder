package com.guge.water.ui;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Shader;
import android.view.View;
import android.view.animation.LinearInterpolator;

/** 大水滴进度动画：水位随今日完成度上升，带可爱的表情与气泡。 */
public class WaveView extends View {
    private float level = 0f;
    private float phase = 0f;
    private Paint glass, water, stroke, bubble;
    private Paint eyeWhite, eyeDark, glint, blush, mouth;
    private ValueAnimator anim;

    public WaveView(Context c) {
        super(c);
        glass = fill(0xFFDCF3FC);
        water = new Paint(Paint.ANTI_ALIAS_FLAG);
        stroke = new Paint(Paint.ANTI_ALIAS_FLAG);
        stroke.setStyle(Paint.Style.STROKE);
        stroke.setStrokeWidth(Ui.dp(c, 3));
        stroke.setColor(0xFF9FD8F2);
        bubble = fill(0x66FFFFFF);
        eyeWhite = fill(0xFFFFFFFF);
        eyeDark = fill(0xFF2B4A63);
        glint = fill(0xFFFFFFFF);
        blush = fill(0x55F58FA8);
        mouth = new Paint(Paint.ANTI_ALIAS_FLAG);
        mouth.setStyle(Paint.Style.STROKE);
        mouth.setStrokeWidth(Ui.dp(c, 2.5f));
        mouth.setStrokeCap(Paint.Cap.ROUND);
        mouth.setColor(0xFF2B4A63);

        anim = ValueAnimator.ofFloat(0f, 1f);
        anim.setDuration(2800);
        anim.setRepeatCount(ValueAnimator.INFINITE);
        anim.setInterpolator(new LinearInterpolator());
        anim.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() {
            public void onAnimationUpdate(ValueAnimator a) {
                phase = (Float) a.getAnimatedValue();
                invalidate();
            }
        });
        anim.start();
    }

    private Paint fill(int color) {
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setColor(color);
        return p;
    }

    public void setLevel(float l) {
        level = Math.max(0f, Math.min(1f, l));
        invalidate();
    }

    @Override
    protected void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        if (anim != null) anim.cancel();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        int w = getWidth(), h = getHeight();
        if (w < 10 || h < 10) return;
        float cx = w / 2f;
        float top = h * 0.05f, bottom = h * 0.97f;
        float dh = bottom - top;
        float hw = Math.min(w * 0.40f, dh * 0.52f);

        Path drop = new Path();
        drop.moveTo(cx, top);
        drop.cubicTo(cx + hw * 0.35f, top + dh * 0.30f,
                cx + hw, top + dh * 0.52f, cx + hw, top + dh * 0.68f);
        drop.cubicTo(cx + hw, bottom - dh * 0.10f,
                cx + hw * 0.55f, bottom, cx, bottom);
        drop.cubicTo(cx - hw * 0.55f, bottom,
                cx - hw, bottom - dh * 0.10f, cx - hw, top + dh * 0.68f);
        drop.cubicTo(cx - hw, top + dh * 0.52f,
                cx - hw * 0.35f, top + dh * 0.30f, cx, top);
        drop.close();

        canvas.drawPath(drop, glass);
        float waterTop = bottom - dh * level;
        water.setShader(new LinearGradient(0, waterTop, 0, bottom,
                0xFF7DD8F5, 0xFF2F9BDE, Shader.TileMode.CLAMP));

        canvas.save();
        canvas.clipPath(drop);
        Path wave = new Path();
        wave.moveTo(cx - hw - 20, bottom + 20);
        wave.lineTo(cx - hw - 20, waterTop);
        float amp = Math.max(2f, h * 0.014f);
        for (float x = cx - hw - 20; x <= cx + hw + 20; x += 4) {
            double k = (x - cx) / (double) (hw * 2) * Math.PI * 3.0;
            float y = waterTop + (float) (Math.sin(k + phase * Math.PI * 2) * amp
                    + Math.sin(k * 1.8 - phase * Math.PI * 2 * 1.3) * amp * 0.45);
            wave.lineTo(x, y);
        }
        wave.lineTo(cx + hw + 20, bottom + 20);
        wave.close();
        canvas.drawPath(wave, water);

        if (level > 0.03f) {
            for (int i = 0; i < 7; i++) {
                float bx = cx - hw * 0.7f + hw * 1.4f * (0.1f + 0.13f * i);
                float prog = (phase + i * 0.16f) % 1f;
                float by = bottom - prog * (bottom - waterTop);
                if (by > waterTop + 8)
                    canvas.drawCircle(bx, by, Ui.dp(getContext(), 1.6f + (i % 3)), bubble);
            }
        }
        canvas.restore();
        canvas.drawPath(drop, stroke);

        // 表情
        float er = hw * 0.17f;
        float ey = top + dh * 0.50f;
        for (int s = -1; s <= 1; s += 2) {
            float ex = cx + s * hw * 0.37f;
            canvas.drawCircle(ex, ey, er, eyeWhite);
            canvas.drawCircle(ex + s * er * 0.16f, ey + er * 0.12f, er * 0.56f, eyeDark);
            canvas.drawCircle(ex + s * er * 0.02f, ey - er * 0.30f, er * 0.20f, glint);
            canvas.drawCircle(cx + s * hw * 0.66f, ey + hw * 0.26f, hw * 0.11f, blush);
        }
        float mr = hw * 0.16f;
        RectF m = new RectF(cx - mr, ey + hw * 0.22f, cx + mr, ey + hw * 0.22f + mr * 1.4f);
        canvas.drawArc(m, 10, 160, false, mouth);
    }
}
