package com.magbot.climb.control;

import com.magbot.climb.protocol.Protocol;

/**
 * 传输层抽象。当前由 BleLink（BLE GATT）实现。
 * 若后续开发板改用经典蓝牙 SPP 或 Wi-Fi，只需新增一个实现类并替换 MainActivity 中的构造，
 * UI、协议与安全策略均不需要改动。
 */
public interface RobotTransport {
    void connect();

    void disconnect();

    void setDrive(DriveCommand command);

    void release();

    void estop();

    void clearFault();

    void sendCommand(int cmd);

    void setSafetyPolicy(SafetyPolicy policy);

    Protocol.Telemetry getTelemetry();

    Protocol.Info getInfo();

    boolean isConnected();
}
