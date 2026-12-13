package com.magbot.climb.control;

/** 九宫格方向：四角为行进间转向，正左右为原地转向，中央由 STOP 占用。 */
public enum Direction {
    NONE,
    FORWARD,
    BACK,
    LEFT,
    RIGHT,
    FORWARD_LEFT,
    FORWARD_RIGHT,
    BACK_LEFT,
    BACK_RIGHT
}
