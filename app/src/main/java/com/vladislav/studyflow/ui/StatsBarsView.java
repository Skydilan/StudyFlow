package com.vladislav.studyflow.ui;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.view.View;

public class StatsBarsView extends View {
    private final Paint barPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint labelPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint valuePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private int[] values = new int[]{0, 0, 0};
    private String[] labels = new String[]{"Выполнено", "Активно", "Заметки"};

    public StatsBarsView(Context context) {
        super(context);
        labelPaint.setColor(Ui.MUTED);
        labelPaint.setTextSize(Ui.dp(context, 12));
        valuePaint.setColor(Ui.TEXT);
        valuePaint.setTextSize(Ui.dp(context, 13));
        valuePaint.setFakeBoldText(true);
    }

    public void setValues(int completed, int active, int notes) {
        values = new int[]{completed, active, notes};
        invalidate();
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        setMeasuredDimension(MeasureSpec.getSize(widthMeasureSpec), Ui.dp(getContext(), 190));
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        int max = Math.max(1, Math.max(values[0], Math.max(values[1], values[2])));
        int barWidth = Ui.dp(getContext(), 58);
        int gap = (getWidth() - barWidth * 3) / 4;
        int base = getHeight() - Ui.dp(getContext(), 44);
        int maxHeight = getHeight() - Ui.dp(getContext(), 76);
        int[] colors = new int[]{Ui.SUCCESS, Ui.PRIMARY, Ui.WARNING};

        for (int i = 0; i < 3; i++) {
            int left = gap + i * (barWidth + gap);
            int height = Ui.dp(getContext(), 26) + Math.round(maxHeight * (values[i] / (float) max));
            int top = base - height;
            barPaint.setColor(colors[i]);
            RectF rect = new RectF(left, top, left + barWidth, base);
            canvas.drawRoundRect(rect, Ui.dp(getContext(), 16), Ui.dp(getContext(), 16), barPaint);
            canvas.drawText(String.valueOf(values[i]), left + barWidth / 2f - Ui.dp(getContext(), 4), top - Ui.dp(getContext(), 8), valuePaint);
            canvas.drawText(labels[i], left - Ui.dp(getContext(), 6), getHeight() - Ui.dp(getContext(), 14), labelPaint);
        }
    }
}
