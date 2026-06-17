package com.vladislav.studyflow.ui;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.view.View;

public class ProgressCircleView extends View {
    private final Paint track = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint progressPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint labelPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private int progress = 0;

    public ProgressCircleView(Context context) {
        super(context);
        track.setColor(0xFFE8ECF7);
        track.setStyle(Paint.Style.STROKE);
        track.setStrokeCap(Paint.Cap.ROUND);
        track.setStrokeWidth(Ui.dp(context, 14));

        progressPaint.setColor(Ui.PRIMARY);
        progressPaint.setStyle(Paint.Style.STROKE);
        progressPaint.setStrokeCap(Paint.Cap.ROUND);
        progressPaint.setStrokeWidth(Ui.dp(context, 14));

        textPaint.setColor(Ui.TEXT);
        textPaint.setTextAlign(Paint.Align.CENTER);
        textPaint.setFakeBoldText(true);
        textPaint.setTextSize(Ui.dp(context, 28));

        labelPaint.setColor(Ui.MUTED);
        labelPaint.setTextAlign(Paint.Align.CENTER);
        labelPaint.setTextSize(Ui.dp(context, 12));
    }

    public void setProgress(int progress) {
        this.progress = Math.max(0, Math.min(100, progress));
        invalidate();
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        int size = Ui.dp(getContext(), 150);
        setMeasuredDimension(size, size);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        float pad = Ui.dp(getContext(), 14);
        RectF rect = new RectF(pad, pad, getWidth() - pad, getHeight() - pad);
        canvas.drawArc(rect, -90, 360, false, track);
        canvas.drawArc(rect, -90, progress * 3.6f, false, progressPaint);
        canvas.drawText(progress + "%", getWidth() / 2f, getHeight() / 2f, textPaint);
        canvas.drawText("выполнено", getWidth() / 2f, getHeight() / 2f + Ui.dp(getContext(), 22), labelPaint);
    }
}
