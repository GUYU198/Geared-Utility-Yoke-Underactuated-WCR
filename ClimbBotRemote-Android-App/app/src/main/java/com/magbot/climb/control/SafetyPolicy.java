package com.magbot.climb.control;

import com.magbot.climb.protocol.Protocol;

/**
 * 安全策略扩展点。默认实现只做最低限度的保护；后续优化保护机制时，
 * 可实现本接口并调用 BleLink.setSafetyPolicy() 替换，无需改动 UI 与协议层。
 */
public interface SafetyPolicy {
    SafetyPolicy DEFAULT = new SafetyPolicy() {
        @Override
        public boolean allow(DriveCommand command, Protocol.Telemetry telemetry) {
            if (command == null) return false;
            // 不在 App 侧用遥测的 linkLost/estop 阻断方向指令。
            // 这两个标志可能来自上一帧或上一次连接；若在此静默改成 STOP，
            // 用户按键将永远发不出 RUN，形成“连接成功但完全没反应”的死锁。
            // 运动安全由固件安全链和 App 自身的急停锁存共同保证。
            return true;
        }

        @Override
        public int speedLimit(Protocol.Telemetry telemetry) {
            if (telemetry != null && telemetry.lowbat) return 40;
            return 100;
        }
    };

    boolean allow(DriveCommand command, Protocol.Telemetry telemetry);

    int speedLimit(Protocol.Telemetry telemetry);
}
