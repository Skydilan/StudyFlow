package com.vladislav.studyflow.ui;

import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

public class Ui {
    public static final int BG = Color.rgb(244, 247, 251);
    public static final int WHITE = Color.WHITE;
    public static final int TEXT = Color.rgb(16, 24, 40);
    public static final int MUTED = Color.rgb(102, 112, 133);
    public static final int PRIMARY = Color.rgb(85, 103, 255);
    public static final int PRIMARY_DARK = Color.rgb(52, 65, 197);
    public static final int SUCCESS = Color.rgb(16, 185, 129);
    public static final int WARNING = Color.rgb(245, 158, 11);
    public static final int DANGER = Color.rgb(239, 68, 68);
    public static final int BORDER = Color.rgb(229, 234, 242);

    public static int dp(Context context, float value) {
        return (int) (value * context.getResources().getDisplayMetrics().density + 0.5f);
    }

    public static TextView text(Context context, String value, int sp, int color, int style) {
        TextView view = new TextView(context);
        view.setText(value);
        view.setTextSize(sp);
        view.setTextColor(color);
        view.setTypeface(Typeface.DEFAULT, style);
        view.setIncludeFontPadding(true);
        return view;
    }

    public static TextView label(Context context, String value) {
        TextView view = text(context, value, 13, MUTED, Typeface.NORMAL);
        view.setLineSpacing(dp(context, 2), 1.0f);
        return view;
    }

    public static TextView title(Context context, String value) {
        TextView view = text(context, value, 24, TEXT, Typeface.BOLD);
        view.setLineSpacing(dp(context, 2), 1.0f);
        return view;
    }

    public static TextView section(Context context, String value) {
        TextView view = text(context, value, 18, TEXT, Typeface.BOLD);
        return view;
    }

    public static TextView chip(Context context, String value, int bgColor, int textColor) {
        TextView view = text(context, value, 13, textColor, Typeface.BOLD);
        view.setGravity(Gravity.CENTER);
        int horizontal = dp(context, 12);
        int vertical = dp(context, 7);
        view.setPadding(horizontal, vertical, horizontal, vertical);
        view.setBackground(round(bgColor, dp(context, 100)));
        return view;
    }

    public static LinearLayout vertical(Context context) {
        LinearLayout layout = new LinearLayout(context);
        layout.setOrientation(LinearLayout.VERTICAL);
        return layout;
    }

    public static LinearLayout horizontal(Context context) {
        LinearLayout layout = new LinearLayout(context);
        layout.setOrientation(LinearLayout.HORIZONTAL);
        layout.setGravity(Gravity.CENTER_VERTICAL);
        return layout;
    }

    public static LinearLayout card(Context context) {
        LinearLayout layout = vertical(context);
        layout.setPadding(dp(context, 16), dp(context, 14), dp(context, 16), dp(context, 14));
        layout.setBackground(round(WHITE, dp(context, 22), BORDER, 1));
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        params.setMargins(0, dp(context, 8), 0, dp(context, 8));
        layout.setLayoutParams(params);
        return layout;
    }

    public static TextView button(Context context, String value, int bgColor, int textColor) {
        TextView view = text(context, value, 14, textColor, Typeface.BOLD);
        view.setGravity(Gravity.CENTER);
        view.setPadding(dp(context, 14), dp(context, 11), dp(context, 14), dp(context, 11));
        view.setBackground(round(bgColor, dp(context, 16)));
        view.setClickable(true);
        view.setMinHeight(dp(context, 44));
        return view;
    }

    public static View spacer(Context context, int heightDp) {
        View view = new View(context);
        view.setLayoutParams(new LinearLayout.LayoutParams(1, dp(context, heightDp)));
        return view;
    }

    public static GradientDrawable round(int color, int radius) {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setColor(color);
        drawable.setCornerRadius(radius);
        return drawable;
    }

    public static GradientDrawable round(int color, int radius, int strokeColor, int strokeDp) {
        GradientDrawable drawable = round(color, radius);
        drawable.setStroke(strokeDp, strokeColor);
        return drawable;
    }

    public static void margin(View view, int left, int top, int right, int bottom) {
        ViewGroup.LayoutParams raw = view.getLayoutParams();
        LinearLayout.LayoutParams params;
        if (raw instanceof LinearLayout.LayoutParams) {
            params = (LinearLayout.LayoutParams) raw;
        } else {
            params = new LinearLayout.LayoutParams(raw == null ? ViewGroup.LayoutParams.WRAP_CONTENT : raw.width,
                    raw == null ? ViewGroup.LayoutParams.WRAP_CONTENT : raw.height);
        }
        Context context = view.getContext();
        params.setMargins(dp(context, left), dp(context, top), dp(context, right), dp(context, bottom));
        view.setLayoutParams(params);
    }
}
