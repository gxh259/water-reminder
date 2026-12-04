package com.guge.water.ui;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.view.MotionEvent;
import android.view.View;

import com.guge.water.core.Db;

import java.time.LocalDate;
import java.time.YearMonth;

public class CalendarView extends View {
    public interface OnDayClick {
        void onDay(long epochDay);
    }

    private YearMonth ym = YearMonth.now();
    private long selected = Db.today();
    private OnDayClick cb;
    private Paint week, day, dayDim, dayDone, cell, sel, todayStroke, dot;
    private final String[] W = {"一", "二", "三", "四", "五", "六", "日"};

    public CalendarView(Context c) {
        super(c);
        week = text(Ui.SUB, 11);
        day = text(Ui.TEXT, 13);
        dayDim = text(0xFFB8CBD5, 13);
        dayDone = text(0xFFFFFFFF, 13);
        cell = new Paint(Paint.ANTI_ALIAS_FLAG);
        sel = new Paint(Paint.ANTI_ALIAS_FLAG);
        sel.setStyle(Paint.Style.STROKE);
        sel.setStrokeWidth(Ui.dp(c, 2));
        sel.setColor(Ui.ACCENT);
        todayStroke = new Paint(Paint.ANTI_ALIAS_FLAG);
        todayStroke.setStyle(Paint.Style.STROKE);
        todayStroke.setStrokeWidth(Ui.dp(c, 1.5f));
        todayStroke.setColor(Ui.PRIMARY);
        dot = new Paint(Paint.ANTI_ALIAS_FLAG);
        dot.setColor(Ui.GOOD);
    }

    private Paint text(int color, int sp) {
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setColor(color);
        p.setTextSize(Ui.dp(getContext(), sp));
        p.setTextAlign(Paint.Align.CENTER);
        return p;
    }

    public void setMonth(YearMonth m) { ym = m; invalidate(); }
    public YearMonth getMonth() { return ym; }
    public void setSelected(long d) { selected = d; invalidate(); }
    public void setOnDayClick(OnDayClick c) { cb = c; }

    @Override
    protected void onMeasure(int w, int h) {
        setMeasuredDimension(resolveSize(Ui.dp(getContext(), 300), w), Ui.dp(getContext(), 286));
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        int w = getWidth(), h = getHeight();
        float head = Ui.dp(getContext(), 26);
        float cw = w / 7f;
        float ch = (h - head) / 6f;
        for (int i = 0; i < 7; i++)
            canvas.drawText(W[i], cw * (i + 0.5f), head - Ui.dp(getContext(), 7), week);

        LocalDate first = ym.atDay(1);
        int offset = first.getDayOfWeek().getValue() - 1;
        int days = ym.lengthOfMonth();
        long today = Db.today();
        int goal = Math.max(1, Db.I.goal);

        for (int i = 0; i < 42; i++) {
            int dayNum = i - offset + 1;
            if (dayNum < 1 || dayNum > days) continue;
            int row = i / 7, col = i % 7;
            float cx = cw * (col + 0.5f);
            float cy = head + ch * (row + 0.5f);
            long ep = ym.atDay(dayNum).toEpochDay();
            int sum = Db.I.sumDay(ep);
            float ratio = Math.min(1f, sum / (float) goal);
            boolean done = sum >= goal;
            boolean future = ep > today;

            float pad = Ui.dp(getContext(), 5);
            RectF r = new RectF(cw * col + pad, head + ch * row + pad,
                    cw * (col + 1) - pad, head + ch * (row + 1) - pad);
            int fill = done ? Ui.PRIMARY : Ui.mix(0xFFEFF6FA, 0xFF8ED3F3, ratio);
            if (future) fill = 0xFFF7FAFC;
            cell.setColor(fill);
            canvas.drawRoundRect(r, Ui.dp(getContext(), 9), Ui.dp(getContext(), 9), cell);

            Paint t = done ? dayDone : (future ? dayDim : day);
            canvas.drawText(String.valueOf(dayNum), cx, cy + Ui.dp(getContext(), 4), t);
            if (done) {
                canvas.drawCircle(cx, r.bottom - Ui.dp(getContext(), 7),
                        Ui.dp(getContext(), 2.2f), dot);
            }
            if (ep == today) {
                RectF s = new RectF(r.left + 1, r.top + 1, r.right - 1, r.bottom - 1);
                canvas.drawRoundRect(s, Ui.dp(getContext(), 9), Ui.dp(getContext(), 9), todayStroke);
            }
            if (ep == selected) {
                RectF s = new RectF(r.left + 1, r.top + 1, r.right - 1, r.bottom - 1);
                canvas.drawRoundRect(s, Ui.dp(getContext(), 9), Ui.dp(getContext(), 9), sel);
            }
        }
    }

    @Override
    public boolean onTouchEvent(MotionEvent e) {
        if (e.getAction() == MotionEvent.ACTION_UP && cb != null) {
            float head = Ui.dp(getContext(), 26);
            float cw = getWidth() / 7f;
            float ch = (getHeight() - head) / 6f;
            int col = (int) (e.getX() / cw);
            int row = (int) ((e.getY() - head) / ch);
            if (col >= 0 && col < 7 && row >= 0 && row < 6) {
                int idx = row * 7 + col;
                int offset = ym.atDay(1).getDayOfWeek().getValue() - 1;
                int dayNum = idx - offset + 1;
                if (dayNum >= 1 && dayNum <= ym.lengthOfMonth()) {
                    long ep = ym.atDay(dayNum).toEpochDay();
                    selected = ep;
                    invalidate();
                    cb.onDay(ep);
                }
            }
        }
        return true;
    }
}
