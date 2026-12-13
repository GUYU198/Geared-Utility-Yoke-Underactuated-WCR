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
            if (command.mode == Protocol.MODE_ESTOP) return true;
            if (command.mode == Protocol.MODE_STOP) return true;
            if (telemetry == null) return true;
            if (telemetry.estop || telemetry.linkLost) return false;
            // 低压只降速，不直接禁止；固件侧仍有低压保护。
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
