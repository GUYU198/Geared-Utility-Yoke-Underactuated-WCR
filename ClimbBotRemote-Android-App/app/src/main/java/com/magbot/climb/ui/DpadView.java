package com.magbot.climb.ui;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;

import com.magbot.climb.control.Direction;
import com.magbot.climb.control.DpadGeometry;

/**
 * 中央九宫格控制区。
 * 视觉延续“深空极简”：纯黑底、中性灰格、白字、红色 STOP。
 * 四角 = 行进间转向；正左右 = 原地转向；中央 = STOP 急停。
 */
public final class DpadView extends View {

    public interface Listener {
        void onDirection(Direction direction);

        void onRelease();

        void onEmergencyStop();
    }

    private static final int COLOR_BG = Color.parseColor("#000000");
    private static final int COLOR_OUTER = Color.parseColor("#383838");
    private static final int COLOR_CELL = Color.parseColor("#484848");
    private static final int COLOR_CELL_ALT = Color.parseColor("#3C3C3C");
    private static final int COLOR_CELL_ACTIVE = Color.parseColor("#B8B8B8");
    private static final int COLOR_TEXT = Color.parseColor("#F5F5F5");
    private static final int COLOR_TEXT_ON = Color.parseColor("#0E0E0E");
    private static final int COLOR_STOP = Color.parseColor("#FF7272");
    private static final int COLOR_STOP_PRESSED = Color.parseColor("#FF4D4D");

    private final Paint cellPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint stopPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint stopRingPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF grid = new RectF();

    private final Direction[][] cells = {
            {Direction.FORWARD_LEFT, Direction.FORWARD, Direction.FORWARD_RIGHT},
            {Direction.LEFT, Direction.NONE, Direction.RIGHT},
            {Direction.BACK_LEFT, Direction.BACK, Direction.BACK_RIGHT}
    };
    private final String[][] labels = {
            {"↖", "↑", "↗"},
            {"↺", "STOP", "↻"},
            {"↙", "↓", "↘"}
    };

    private Listener listener;
    private Direction pressed = Direction.NONE;
    private boolean stopPressed;
    private float cx;
    private float cy;
    private float half;
    private float cell;

    public DpadView(Context context) {
        super(context);
        init();
    }

    public DpadView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    private void init() {
        setWillNotDraw(false);
        setContentDescription("九宫格方向控制：上前进，下后退，四角行进间转向，正左右原地转向，中央 STOP 急停");
        cellPaint.setStyle(Paint.Style.FILL);
        textPaint.setTextAlign(Paint.Align.CENTER);
        textPaint.setFakeBoldText(true);
        stopPaint.setStyle(Paint.Style.FILL);
        stopPaint.setColor(COLOR_STOP);
        stopRingPaint.setStyle(Paint.Style.STROKE);
        stopRingPaint.setColor(COLOR_TEXT);
    }

    public void setListener(Listener listener) {
        this.listener = listener;
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        int w = MeasureSpec.getSize(widthMeasureSpec);
        int h = MeasureSpec.getSize(heightMeasureSpec);
        int size = Math.min(w, h);
        setMeasuredDimension(size, size);
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        cx = w / 2f;
        cy = h / 2f;
        half = Math.min(w, h) / 2f - dp(8);
        cell = half * 2f / 3f;
        grid.set(cx - half, cy - half, cx + half, cy + half);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        canvas.drawColor(COLOR_BG);

        float r = dp(10);
        cellPaint.setColor(COLOR_OUTER);
        canvas.drawRoundRect(grid, r, r, cellPaint);

        float gap = dp(3);
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 3; col++) {
                if (row == 1 && col == 1) continue;
                Direction dir = cells[row][col];
                boolean active = pressed == dir && !stopPressed;
                cellPaint.setColor(active ? COLOR_CELL_ACTIVE
                        : ((row + col) % 2 == 0 ? COLOR_CELL : COLOR_CELL_ALT));
                RectF rect = cellRect(row, col, gap);
                canvas.drawRoundRect(rect, r, r, cellPaint);
                int color = active ? COLOR_TEXT_ON : COLOR_TEXT;
                float size = cell * 0.38f;
                drawCenteredText(canvas, labels[row][col],
                        rect.centerX(), rect.centerY(), size, color);
            }
        }

        // 中央 STOP：占据中心格
        float stopR = cell * 0.40f;
        stopRingPaint.setStrokeWidth(dp(2));
        stopPaint.setColor(stopPressed ? COLOR_STOP_PRESSED : COLOR_STOP);
        canvas.drawCircle(cx, cy, stopR + dp(5), stopRingPaint);
        canvas.drawCircle(cx, cy, stopR, stopPaint);
        drawCenteredText(canvas, "STOP", cx, cy, stopR * 0.46f, Color.WHITE);
    }

    private RectF cellRect(int row, int col, float gap) {
        float left = cx - half + col * cell + gap;
        float top = cy - half + row * cell + gap;
        return new RectF(left, top, left + cell - gap * 2, top + cell - gap * 2);
    }

    private void drawCenteredText(Canvas canvas, String text, float x, float y,
                                  float size, int color) {
        textPaint.setTextSize(size);
        textPaint.setColor(color);
        String[] lines = text.split("\n");
        Paint.FontMetrics fm = textPaint.getFontMetrics();
        float lineHeight = fm.descent - fm.ascent;
        float total = lineHeight * lines.length;
        float firstBaseline = y - total / 2f - fm.ascent;
        for (int i = 0; i < lines.length; i++) {
            canvas.drawText(lines[i], x, firstBaseline + i * lineHeight, textPaint);
        }
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        float dx = event.getX() - cx;
        float dy = event.getY() - cy;
        int action = event.getActionMasked();

        if (action == MotionEvent.ACTION_DOWN) {
            int col = columnOf(dx);
            int row = rowOf(dy);
            if (row == 1 && col == 1) {
                stopPressed = true;
                pressed = Direction.NONE;
                if (listener != null) listener.onEmergencyStop();
            } else {
                stopPressed = false;
                pressed = DpadGeometry.directionFromCell(dx, dy, half);
                if (listener != null && pressed != Direction.NONE) {
                    listener.onDirection(pressed);
                }
            }
            invalidate();
            return true;
        }

        if (action == MotionEvent.ACTION_MOVE && !stopPressed) {
            Direction next = DpadGeometry.directionFromCell(dx, dy, half);
            if (next != pressed) {
                if (pressed != Direction.NONE && next == Direction.NONE && listener != null) {
                    listener.onRelease();
                }
                pressed = next;
                if (listener != null && pressed != Direction.NONE) {
                    listener.onDirection(pressed);
                }
                invalidate();
            }
            return true;
        }

        if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
            if (!stopPressed && listener != null) {
                listener.onRelease();
            }
            pressed = Direction.NONE;
            stopPressed = false;
            invalidate();
            return true;
        }
        return true;
    }

    private int columnOf(float dx) {
        if (Math.abs(dx) > half) return -1;
        float third = half / 3f;
        return dx <= -third ? 0 : (dx >= third ? 2 : 1);
    }

    private int rowOf(float dy) {
        if (Math.abs(dy) > half) return -1;
        float third = half / 3f;
        return dy <= -third ? 0 : (dy >= third ? 2 : 1);
    }

    private float dp(float value) {
        return value * getResources().getDisplayMetrics().density;
    }
}
