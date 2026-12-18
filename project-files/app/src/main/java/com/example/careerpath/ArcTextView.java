package com.example.careerpath;

import android.content.Context;
import android.content.res.TypedArray;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.text.TextUtils;
import android.util.AttributeSet;
import android.util.TypedValue;
import android.view.View;
import androidx.annotation.Nullable;



public class ArcTextView extends View {
    private String text = "";
    private int textColor = 0xFFFFBC49;
    private float textSizePx = 100f;
    private float radiusPx = 300f;
    private float startAngle = 200f; // degrees
    private float sweepAngle = 140f; // degrees
    private boolean clockwise = true;
    private Typeface typeface = Typeface.DEFAULT;
    private float textVOffsetPx = -4f;
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path path = new Path();
    private final RectF oval = new RectF();

    public ArcTextView(Context context) {
        super(context);
        init(null);
    }

    public ArcTextView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init(attrs);
    }

    public ArcTextView(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init(attrs);
    }



    private void init(@Nullable AttributeSet attrs) {

        if (attrs != null) {
            TypedArray a = getContext().obtainStyledAttributes(attrs, R.styleable.ArcTextView);
            text = a.getString(R.styleable.ArcTextView_arcText);
            textColor = a.getColor(R.styleable.ArcTextView_arcTextColor, textColor);
            textSizePx = a.getDimension(R.styleable.ArcTextView_arcTextSize, textSizePx);
            radiusPx = a.getDimension(R.styleable.ArcTextView_arcRadius, radiusPx);
            startAngle = a.getFloat(R.styleable.ArcTextView_arcStartAngle, startAngle);
            sweepAngle = a.getFloat(R.styleable.ArcTextView_arcSweepAngle, sweepAngle);
            clockwise = a.getBoolean(R.styleable.ArcTextView_arcClockwise, true);
            a.recycle();

        }
        paint.setStyle(Paint.Style.FILL);
        paint.setTextAlign(Paint.Align.CENTER);
        paint.setColor(textColor);
        paint.setTextSize(textSizePx);
        paint.setTypeface(typeface);

    }



    public void setText(String t) {
        text = t;
        invalidate();
        requestLayout();
    }

    public void setTextColorInt(int c){
        textColor = c;
        paint.setColor(c);
        invalidate();
    }
    public void setTextSizePx(float px){
        textSizePx = px;
        paint.setTextSize(px);
        invalidate();
        requestLayout();
    }
    public void setRadiusDp(float dp){ setRadiusPx(dp * getResources().getDisplayMetrics().density); }
    public void setRadiusPx(float px){
        radiusPx = px;
        invalidate();
        requestLayout();
    }

    public void setTypeface(Typeface tf){
        typeface = tf;
        paint.setTypeface(tf);
        invalidate();
    }
    public void setStartAngle(float a){
        startAngle = a;
        invalidate();
    }
    public void setSweepAngle(float a){
        sweepAngle = a;
        invalidate();
    }
    public void setClockwise(boolean c){
        clockwise = c;
        invalidate();
    }

    public void setTextVOffsetPx(float v){
        textVOffsetPx = v;
        invalidate();
    }

    public void setTextSize(float size){
        this.textSizePx = TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_SP, size, getResources().getDisplayMetrics());
        paint.setTextSize(this.textSizePx);
        invalidate();
    }



    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {

        // Height should accommodate the radius and text size
        int desiredW = MeasureSpec.getSize(widthMeasureSpec);
        int desiredH = (int) (radiusPx + textSizePx * 2);
        int w = resolveSize(desiredW, widthMeasureSpec);
        int h = resolveSize(desiredH, heightMeasureSpec);
        setMeasuredDimension(w, h);

    }

    @Override
    protected void onDraw(Canvas canvas) {

        super.onDraw(canvas);
        if (TextUtils.isEmpty(text)) return;
        float cx = getWidth() / 2f;
        float cy = getHeight(); // make center below the view to get "smile" arc (curved up)
        float r = radiusPx;
        oval.set(cx - r, cy - r, cx + r, cy + r);
        path.reset();
        float sweep = clockwise ? sweepAngle : -sweepAngle;
        path.addArc(oval, startAngle, sweep);
        // Draw whole string along the path (centered)
        // HOffset adjusts along path; VOffset moves away/closer to arc baseline
        canvas.drawTextOnPath(text, path, 0f, -4f, paint);

    }

}