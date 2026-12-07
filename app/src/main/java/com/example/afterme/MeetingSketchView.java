package com.example.afterme;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;

public class MeetingSketchView extends View {
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path path = new Path();
    private float pinX = .73f;
    private float pinY = .33f;

    public MeetingSketchView(Context context, AttributeSet attrs) {
        super(context, attrs);
    }

    public void setPin(float x, float y) {
        pinX = x;
        pinY = y;
        invalidate();
    }

    public float getPinX() { return pinX; }
    public float getPinY() { return pinY; }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        canvas.save();
        canvas.scale(getWidth() / 320f, getHeight() / 112f);
        canvas.drawColor(0xffefedf7);

        paint.setColor(0xffd1c9ec);
        canvas.drawRoundRect(195, 13, 303, 68, 8, 8, paint);
        paint.setColor(0xff6550a2);
        paint.setStrokeWidth(4);
        paint.setStyle(Paint.Style.STROKE);
        path.reset();
        path.moveTo(27, 86);
        path.lineTo(122, 86);
        path.lineTo(122, 38);
        path.lineTo(320 * pinX, 112 * pinY);
        canvas.drawPath(path, paint);

        paint.setStyle(Paint.Style.FILL);
        canvas.drawCircle(27, 86, 7, paint);
        canvas.drawCircle(320 * pinX, 112 * pinY, 11, paint);
        paint.setColor(Color.WHITE);
        canvas.drawCircle(320 * pinX, 112 * pinY, 4, paint);
        canvas.restore();
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        switch (event.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
                return true;
            case MotionEvent.ACTION_UP:
                setPin(Math.max(.06f, Math.min(.94f, event.getX() / getWidth())),
                        Math.max(.12f, Math.min(.88f, event.getY() / getHeight())));
                performClick();
                return true;
            default:
                return true;
        }
    }

    @Override
    public boolean performClick() {
        super.performClick();
        return true;
    }
}
