package com.example.careerpath;



import android.content.Context;
import android.content.res.TypedArray;
import android.graphics.*;
        import android.util.AttributeSet;
import android.util.TypedValue;
import android.view.View;

import androidx.core.content.res.ResourcesCompat;

public class ArcTextView extends View {
    private Paint textPaint;
    private Path arcPath;
    private String text = "";

    private int defaultTextColor = Color.parseColor("#0F421F");
    private float defaultTextSize = 30f;
    private Typeface defaulTypeface = Typeface.DEFAULT_BOLD;
    private float defaultStartAngle = 180f;
    private float defaultSweepAngle = 180f;

    private int currTextColor;
            private float currTextSize;
    private Typeface currTypeface;
    private float currStartAngle;
    private float currSweepAngle;

    public ArcTextView(Context context) {
        super(context);
        init();
    }

    public ArcTextView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init(attrs, 0);
    }

    public ArcTextView(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init(attrs, defStyleAttr);
    }

    private void init(AttributeSet attrs, int defStyleAttr) {
        textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        arcPath = new Path();

        final TypedArray a = getContext().obtainStyledAttributes(attrs, R.styleable.ArcTextView, defStyleAttr, 0);

        String xmlText = a.getString(R.styleable.ArcTextView_arcText);
        text = (xmlText != null) ? xmlText : "WELCOME";

        currTextColor = a.getColor(R.styleable.ArcTextView_arcTextColor, defaultTextColor);
        currTextSize = a.getDimension(R.styleable.ArcTextView_arcTextSize, defaultTextSize);

        int style = a.getInt(R.styleable.ArcTextView_arcStyle, Typeface.BOLD);
        int fontId = a.getResourceId(R.styleable.ArcTextView_font, 0);

        if(fontId!=0){
            try{
                currTypeface = ResourcesCompat.getFont(getContext(), fontId);
                if(currTypeface != null && style != Typeface.NORMAL){
                    currTypeface = Typeface.create(currTypeface, style);
                }
                else if(currTypeface == null){
                    currTypeface = Typeface.create(Typeface.DEFAULT, style);
                }}
            catch (Exception e){
                currTypeface = Typeface.create(Typeface.DEFAULT, style);
            }
        }

        else{currTypeface = Typeface.create(defaulTypeface, style);}

        if (currTypeface == null) currTypeface = defaulTypeface; // Final fallback

        currStartAngle = a.getFloat(R.styleable.ArcTextView_arcStartAngle, defaultStartAngle);
        currSweepAngle = a.getFloat(R.styleable.ArcTextView_arcSweepAngle, defaultSweepAngle);

        a.recycle(); // Important!

        // Apply initial paint settings
        textPaint.setColor(currTextColor);
        textPaint.setTextSize(currTextSize);
        textPaint.setTypeface(currTypeface);
        textPaint.setTextAlign(Paint.Align.CENTER); // Center text on path for better control
    }

    private void init() {
        textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        textPaint.setColor(Color.parseColor("#0F421F"));
        textPaint.setTextSize(30f);
        textPaint.setTypeface(Typeface.create(Typeface.DEFAULT_BOLD, Typeface.BOLD));
        textPaint.setAntiAlias(true);
        arcPath = new Path();
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        int width = MeasureSpec.getSize(widthMeasureSpec);
        int height = 200;
        setMeasuredDimension(width, height);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);

        int width = getWidth();
        int height = getHeight();

        RectF oval = new RectF(0, 0, width, height * 2);
        arcPath.reset();
        arcPath.addArc(oval, 180, 180);

        canvas.drawTextOnPath(text.toUpperCase(), arcPath, 0, 0, textPaint);
    }

    public void setHeader(String newText) {
        this.text = (newText != null) ? newText.toUpperCase() : "";
        requestLayout(); // If text length changes, might need to remeasure
        invalidate();    // Redraw
    }



    public void setArcTextColor(int color) {
        this.currTextColor = color;
        textPaint.setColor(this.currTextColor);
        invalidate();
    }

    public void setArcTextSize(float sizeInSp) {
        // Convert SP to pixels
        this.currTextSize = TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_SP, sizeInSp, getResources().getDisplayMetrics());
        textPaint.setTextSize(this.currTextSize);
        requestLayout();
        invalidate();
    }

    public void setArcTypeface(Typeface typeface) {
        this.currTypeface = typeface;
        textPaint.setTypeface(this.currTypeface);
        requestLayout();
        invalidate();
    }

    public void setArcStartAngle(float angle) {
        this.currStartAngle = angle;
        invalidate();
    }

    public void setArcSweepAngle(float angle) {
        this.currSweepAngle = angle;
        invalidate();
    }
}




