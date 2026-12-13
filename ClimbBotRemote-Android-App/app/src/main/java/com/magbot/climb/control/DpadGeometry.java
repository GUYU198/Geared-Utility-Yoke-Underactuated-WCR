package com.magbot.climb.control;

/**
 * 九宫格方向映射的纯几何计算，不依赖 Android，便于 JVM 单测。
 * 坐标系以控制区中心为原点，y 轴向下；half 为九宫格外接正方形半边长。
 * 中央格留给 STOP，因此返回 NONE；越界也返回 NONE。
 */
public final class DpadGeometry {

    private DpadGeometry() {
    }

    public static Direction directionFromCell(float dx, float dy, float half) {
        if (half <= 0) return Direction.NONE;
        if (Math.abs(dx) > half || Math.abs(dy) > half) return Direction.NONE;

        float third = half / 3f;
        int col = dx <= -third ? 0 : (dx >= third ? 2 : 1);
        int row = dy <= -third ? 0 : (dy >= third ? 2 : 1);

        if (row == 0 && col == 0) return Direction.FORWARD_LEFT;
        if (row == 0 && col == 1) return Direction.FORWARD;
        if (row == 0 && col == 2) return Direction.FORWARD_RIGHT;
        if (row == 1 && col == 0) return Direction.LEFT;      // 原地左转
        if (row == 1 && col == 1) return Direction.NONE;      // STOP 占用
        if (row == 1 && col == 2) return Direction.RIGHT;     // 原地右转
        if (row == 2 && col == 0) return Direction.BACK_LEFT;
        if (row == 2 && col == 1) return Direction.BACK;
        if (row == 2 && col == 2) return Direction.BACK_RIGHT;
        return Direction.NONE;
    }
}
