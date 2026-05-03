/*
 * EarningsBarChartView.java
 *
 * Purpose: Custom View rendering a 7-bar weekly earnings bar chart
 * Layer:   UI Component
 * Pattern: Custom View
 *
 * User Stories: US-30
 *
 * Outstanding issues:
 *   - none
 */
package com.canyon.tutoring.ui.tutor;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Shader;
import android.util.AttributeSet;
import android.view.View;

import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;

import com.canyon.tutoring.R;

/**
 * Custom View that renders a 7-bar weekly earnings bar chart with
 * gradient-filled bars and day-of-week labels.
 */
public class EarningsBarChartView extends View {

    /**
     * Holds the DAYS value.
     */
    private static final String[] DAYS = {"M", "T", "W", "T", "F", "S", "S"};

    /**
     * Holds the weeklyData value.
     */
    private float[] weeklyData = {0, 0, 0, 0, 0, 0, 0};
    /**
     * Holds the barPaint value.
     */
    private Paint barPaint;
    /**
     * Holds the labelPaint value.
     */
    private Paint labelPaint;
    /**
     * Holds the emptyBarPaint value.
     */
    private Paint emptyBarPaint;

    /**
     * Constructor for code instantiation.
     *
     * @param context the context
     */
    public EarningsBarChartView(Context context) {
        super(context);
        init();
    }

    /**
     * Constructor for XML inflation.
     *
     * @param context the context
     * @param attrs   the attribute set
     */
    public EarningsBarChartView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    /**
     * Constructor for XML inflation with style.
     *
     * @param context      the context
     * @param attrs        the attribute set
     * @param defStyleAttr the default style attribute
     */
    public EarningsBarChartView(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }

    /**
     * Initializes paint objects used for drawing the chart.
     */
    private void init() {
        barPaint = new Paint(Paint.ANTI_ALIAS_FLAG);

        labelPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        labelPaint.setTextAlign(Paint.Align.CENTER);
        labelPaint.setTextSize(28f);
        labelPaint.setColor(ContextCompat.getColor(getContext(), R.color.colorTextSecondary));

        emptyBarPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        emptyBarPaint.setColor(ContextCompat.getColor(getContext(), R.color.colorCardStroke));
    }

    /**
     * Sets the weekly earnings data for the chart.
     *
     * @param data array of 7 float values (Mon–Sun)
     */
    public void setWeeklyData(float[] data) {
        if (data != null && data.length == 7) {
            this.weeklyData = data;
        }
        invalidate();
    }

    @Override
    /**
     * On draw.
     *
     * @param canvas the canvas value
     */
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        int width = getWidth();
        int height = getHeight();
        int labelHeight = 40;
        int chartHeight = height - labelHeight - 8;
        int barCount = 7;
        float gap = 8f;
        float barWidth = (width - gap * (barCount + 1)) / barCount;

        float maxVal = 1f;
        for (float v : weeklyData) {
            if (v > maxVal) maxVal = v;
        }

        int barColorTop = ContextCompat.getColor(getContext(), R.color.colorTutorPrimary);
        int barColorBot = ContextCompat.getColor(getContext(), R.color.colorPrimaryLight);

        for (int i = 0; i < barCount; i++) {
            float left = gap + i * (barWidth + gap);
            float barH = weeklyData[i] > 0
                    ? Math.max(8f, (weeklyData[i] / maxVal) * chartHeight)
                    : 4f;
            float top = chartHeight - barH;
            RectF rect = new RectF(left, top, left + barWidth, chartHeight);

            if (weeklyData[i] > 0) {
                barPaint.setShader(new LinearGradient(left, top, left, chartHeight,
                        barColorTop, barColorBot, Shader.TileMode.CLAMP));
                canvas.drawRoundRect(rect, 8f, 8f, barPaint);
            } else {
                canvas.drawRoundRect(rect, 4f, 4f, emptyBarPaint);
            }

            float labelX = left + barWidth / 2f;
            float labelY = height - 4f;
            canvas.drawText(DAYS[i], labelX, labelY, labelPaint);
        }
    }
}
