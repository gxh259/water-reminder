package com.guge.water.ui;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.DashPathEffect;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Shader;
import android.view.View;

public class BarChartView extends View {
    private int[] values = new int[0];
    private String[] labels = new String[0];
    private int goal = 2000;
    private Paint bar, good, axisText, line, valueText;

    public BarChartView(Context c) {
        super(c);
        bar = new Paint(Paint.ANTI_ALIAS_FLAG);
        good = new Paint(Paint.ANTI_ALIAS_FLAG);
        axisText = new Paint(Paint.ANTI_ALIAS_FLAG);
        axisText.setColor(Ui.SUB);
        axisText.setTextSize(Ui.dp(c, 10));
        axisText.setTextAlign(Paint.Align.CENTER);
        valueText = new Paint(Paint.ANTI_ALIAS_FLAG);
        valueText.setColor(Ui.TEXT);
        valueText.setTextSize(Ui.dp(c, 9));
        valueText.setTextAlign(Paint.Align.CENTER);
        line = new Paint(Paint.ANTI_ALIAS_FLAG);
        line.setColor(0xFFF5A742);
        line.setStrokeWidth(Ui.dp(c, 1.2f));
        line.setStyle(Paint.Style.STROKE);
        line.setPathEffect(new DashPathEffect(new float[]{Ui.dp(c, 5), Ui.dp(c, 5)}, 0));
    }

    public void setData(int[] v, String[] l, int goal) {
        this.values = v == null ? new int[0] : v;
        this.labels = l == null ? new String[0] : l;
        this.goal = Math.max(1, goal);
        invalidate();
    }

    @Override
    protected void onMeasure(int w, int h) {
        setMeasuredDimension(resolveSize(Ui.dp(getContext(), 300), w), Ui.dp(getContext(), 190));
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        int w = getWidth(), h = getHeight();
        if (values.length == 0) return;
        float padL = Ui.dp(getContext(), 8), padR = Ui.dp(getContext(), 8);
        float padT = Ui.dp(getContext(), 18), padB = Ui.dp(getContext(), 22);
        float chartH = h - padT - padB;
        float n = values.length;
        float slot = (w - padL - padR) / n;
        float bw = Math.min(slot * 0.6f, Ui.dp(getContext(), 22));

        int maxV = goal;
        for (int v : values) maxV = Math.max(maxV, v);
        float max = maxV * 1.18f;

        float gy = padT + chartH - (goal / max) * chartH;
        canvas.drawLine(padL, gy, w - padR, gy, line);
        axisText.setTextAlign(Paint.Align.RIGHT);
        canvas.drawText("目标 " + goal, w - padR - Ui.dp(getContext(), 2),
                gy - Ui.dp(getContext(), 4), axisText);
        axisText.setTextAlign(Paint.Align.CENTER);

        for (int i = 0; i < n; i++) {
            float cx = padL + slot * (i + 0.5f);
            float bh = (values[i] / max) * chartH;
            float top = padT + chartH - bh;
            RectF r = new RectF(cx - bw / 2, top, cx + bw / 2, padT + chartH);
            Paint p = values[i] >= goal ? good : bar;
            p.setShader(new LinearGradient(0, top, 0, padT + chartH,
                    values[i] >= goal ? 0xFF4BD6B2 : 0xFF6FCBF2,
                    values[i] >= goal ? 0xFF23A98A : 0xFF2F8FD1,
                    Shader.TileMode.CLAMP));
            canvas.drawRoundRect(r, bw * 0.35f, bw * 0.35f, p);

            if (n <= 7 && values[i] > 0)
                canvas.drawText(String.valueOf(values[i]), cx,
                        Math.max(top - Ui.dp(getContext(), 3), Ui.dp(getContext(), 10)), valueText);
            if (i < labels.length && (n <= 7 || i % 5 == 0 || i == n - 1))
                canvas.drawText(labels[i], cx, h - Ui.dp(getContext(), 5), axisText);
        }
    }
}
