package com.magbot.climb.control;

import com.magbot.climb.protocol.Protocol;

/**
 * 控制指令模型。九宫格产生离散油门/转向组合：
 * 四角为“行进间转向”，正左右为“原地转向”。固件用 arcade drive 做差速混合：
 * left = throttle + steer，right = throttle - steer。
 */
public final class DriveCommand {
    public final int mode;
    public final int throttle;
    public final int steer;
    public final long createdAtMs;

    public DriveCommand(int mode, int throttle, int steer) {
        this(mode, throttle, steer, System.currentTimeMillis());
    }

    public DriveCommand(int mode, int throttle, int steer, long createdAtMs) {
        this.mode = mode;
        this.throttle = clamp(throttle);
        this.steer = clamp(steer);
        this.createdAtMs = createdAtMs;
    }

    public static DriveCommand stop() {
        return new DriveCommand(Protocol.MODE_STOP, 0, 0);
    }

    public static DriveCommand estop() {
        return new DriveCommand(Protocol.MODE_ESTOP, 0, 0);
    }

    public static DriveCommand forward(int speed) {
        return new DriveCommand(Protocol.MODE_RUN, Math.abs(speed), 0);
    }

    public static DriveCommand back(int speed) {
        return new DriveCommand(Protocol.MODE_RUN, -Math.abs(speed), 0);
    }

    public static DriveCommand left(int speed) {
        return new DriveCommand(Protocol.MODE_RUN, 0, -Math.abs(speed));
    }

    public static DriveCommand right(int speed) {
        return new DriveCommand(Protocol.MODE_RUN, 0, Math.abs(speed));
    }

    /** 四角：保留 70% 转向占比，保证左右轮同号，属于行进间转向而非原地打转。 */
    private static int diagonalSteer(int speed) {
        return (int) Math.round(Math.abs(speed) * 0.7);
    }

    public static DriveCommand forwardLeft(int speed) {
        return new DriveCommand(Protocol.MODE_RUN, Math.abs(speed), -diagonalSteer(speed));
    }

    public static DriveCommand forwardRight(int speed) {
        return new DriveCommand(Protocol.MODE_RUN, Math.abs(speed), diagonalSteer(speed));
    }

    public static DriveCommand backLeft(int speed) {
        return new DriveCommand(Protocol.MODE_RUN, -Math.abs(speed), -diagonalSteer(speed));
    }

    public static DriveCommand backRight(int speed) {
        return new DriveCommand(Protocol.MODE_RUN, -Math.abs(speed), diagonalSteer(speed));
    }

    public boolean isStopLike() {
        return mode != Protocol.MODE_RUN;
    }

    private static int clamp(int v) {
        return Math.max(-100, Math.min(100, v));
    }
}
