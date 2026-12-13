package com.magbot.climb.protocol;

/**
 * 协议层：与 E:/固件s3/include/protocol.h 对齐，不依赖 Android API，可直接在 JVM 单测。
 *
 * 修改本协议时必须同步修改固件 protocol.h 与本文件。
 * 帧长、CRC 多项式、小端序均与 ESP32-S3 固件保持一致。
 */
public final class Protocol {

    public static final String UUID_SVC = "0000a100-0000-1000-8000-00805f9b34fb";
    public static final String UUID_CTRL = "0000a101-0000-1000-8000-00805f9b34fb";
    public static final String UUID_TELE = "0000a102-0000-1000-8000-00805f9b34fb";
    public static final String UUID_CFG = "0000a103-0000-1000-8000-00805f9b34fb";
    public static final String UUID_INFO = "0000a104-0000-1000-8000-00805f9b34fb";
    public static final String UUID_CMD = "0000a105-0000-1000-8000-00805f9b34fb";

    public static final int HEAD_CTRL = 0xa5;
    public static final int HEAD_TELEM = 0x5a;
    public static final int HEAD_CONFIG = 0xa6;
    public static final int HEAD_INFO = 0xa7;
    public static final int HEAD_CMD = 0xa8;

    public static final int MODE_STOP = 0;
    public static final int MODE_RUN = 1;
    public static final int MODE_ESTOP = 2;

    public static final int CMD_CLEAR_ODOM = 1;
    public static final int CMD_RESET_CONFIG = 2;
    public static final int CMD_SELF_TEST = 3;
    public static final int CMD_CLEAR_FAULT = 4;
    public static final int CMD_SAVE_CONFIG = 5; // ESP32-S3 固件已定义，NVS 写入仍为 TODO

    public static final int FLAG_TOF_OK = 5;
    public static final int FLAG_CAM_OK = 6;
    public static final int FLAG_IMU_OK = 7;

    public static final int CFG_MAX_RPM_MIN = 5;
    public static final int CFG_MAX_RPM_MAX = 37;
    public static final int CFG_ACC_RPM_MIN = 5;
    public static final int CFG_ACC_RPM_MAX = 60;
    public static final int CFG_PWM_CAP_MIN = 20;
    public static final int CFG_PWM_CAP_MAX = 100;

    public static final int EXPECTED_PROTO_VER = 1;

    private Protocol() {
    }

    /** CRC8：多项式 0x07，初值 0，不取反、不异或输出。 */
    public static int crc8(byte[] bytes, int len) {
        int c = 0;
        for (int i = 0; i < len; i++) {
            c ^= bytes[i] & 0xff;
            for (int b = 0; b < 8; b++) {
                if ((c & 0x80) != 0) {
                    c = ((c << 1) ^ 0x07) & 0xff;
                } else {
                    c = (c << 1) & 0xff;
                }
            }
        }
        return c & 0xff;
    }

    /** 控制帧：6 字节。负数 throttle/steer 由 Java 的 byte 补码天然处理。 */
    public static byte[] buildCtrl(int seq, int mode, int throttle, int steer) {
        byte[] b = new byte[6];
        b[0] = (byte) HEAD_CTRL;
        b[1] = (byte) seq;
        b[2] = (byte) mode;
        b[3] = (byte) throttle;
        b[4] = (byte) steer;
        b[5] = (byte) crc8(b, 5);
        return b;
    }

    /** 命令帧：3 字节。 */
    public static byte[] buildCmd(int cmd) {
        byte[] b = new byte[3];
        b[0] = (byte) HEAD_CMD;
        b[1] = (byte) cmd;
        b[2] = (byte) crc8(b, 2);
        return b;
    }

    /** 配置帧：7 字节，保留给后续参数面板扩展。 */
    public static byte[] buildConfig(Config c) {
        byte[] b = new byte[7];
        b[0] = (byte) HEAD_CONFIG;
        b[1] = (byte) Math.round(c.maxRpm);
        b[2] = (byte) Math.round(c.accRpm);
        b[3] = (byte) Math.round(c.pwmCap);
        b[4] = (byte) Math.round(c.kp * 10);
        b[5] = (byte) Math.round(c.ki * 10);
        b[6] = (byte) crc8(b, 6);
        return b;
    }

    public static Config parseConfig(byte[] b) {
        if (b == null || b.length != 7 || (b[0] & 0xff) != HEAD_CONFIG) return null;
        if (crc8(b, 6) != (b[6] & 0xff)) return null;
        return new Config(
                b[1] & 0xff,
                b[2] & 0xff,
                b[3] & 0xff,
                (b[4] & 0xff) / 10.0,
                (b[5] & 0xff) / 10.0);
    }

    /** 遥测帧：14 字节，小端序。 */
    public static Telemetry parseTelemetry(byte[] b) {
        if (b == null || b.length != 14 || (b[0] & 0xff) != HEAD_TELEM) return null;
        if (crc8(b, 13) != (b[13] & 0xff)) return null;
        int flags = u16(b, 2);
        return new Telemetry(
                b[1] & 0xff,
                flags,
                (flags & (1 << 0)) != 0,
                (flags & (1 << 1)) != 0,
                (flags & (1 << 2)) != 0,
                (flags & (1 << 3)) != 0,
                (flags & (1 << 4)) != 0,
                (flags & (1 << 8)) != 0,
                (flags & (1 << FLAG_TOF_OK)) != 0,
                (flags & (1 << FLAG_CAM_OK)) != 0,
                (flags & (1 << FLAG_IMU_OK)) != 0,
                i16(b, 4) / 10.0,
                i16(b, 6) / 10.0,
                u16(b, 8) / 1000.0,
                b[10] & 0xff,
                b[11] & 0xff,
                b[12] & 0xff);
    }

    /** 设备信息帧：14 字节。 */
    public static Info parseInfo(byte[] b) {
        if (b == null || b.length != 14 || (b[0] & 0xff) != HEAD_INFO) return null;
        if (crc8(b, 13) != (b[13] & 0xff)) return null;
        int sensors = b[12] & 0xff;
        return new Info(
                b[1] & 0xff,
                (b[2] & 0xff) + "." + (b[3] & 0xff),
                b[4] & 0xff,
                b[5] & 0xff,
                u16(b, 6),
                u16(b, 8),
                b[10] & 0xff,
                b[11] & 0xff,
                sensors,
                (sensors & (1 << 0)) != 0,
                (sensors & (1 << 1)) != 0,
                (sensors & (1 << 2)) != 0,
                (sensors & (1 << 3)) != 0);
    }

    /** 用设备上报的轮径换算速度，避免硬编码 62mm。 */
    public static double rpmToCmS(double rpm, double wheelDiaMm) {
        return rpm * Math.PI * wheelDiaMm / 60.0 / 10.0;
    }

    private static int u16(byte[] b, int off) {
        return (b[off] & 0xff) | ((b[off + 1] & 0xff) << 8);
    }

    private static int i16(byte[] b, int off) {
        return (short) u16(b, off);
    }

    public static final class Config {
        public final int maxRpm;
        public final int accRpm;
        public final int pwmCap;
        public final double kp;
        public final double ki;

        public Config(int maxRpm, int accRpm, int pwmCap, double kp, double ki) {
            this.maxRpm = maxRpm;
            this.accRpm = accRpm;
            this.pwmCap = pwmCap;
            this.kp = kp;
            this.ki = ki;
        }
    }

    public static final class Telemetry {
        public final int seq;
        public final int flags;
        public final boolean running;
        public final boolean lowbat;
        public final boolean stall;
        public final boolean linkLost;
        public final boolean estop;
        public final boolean encOk;
        public final boolean tofOk;
        public final boolean camOk;
        public final boolean imuOk;
        public final double rpmL;
        public final double rpmR;
        public final double vbat;
        public final int distF;
        public final int distL;
        public final int distR;

        public Telemetry(int seq, int flags, boolean running, boolean lowbat, boolean stall,
                         boolean linkLost, boolean estop, boolean encOk, boolean tofOk,
                         boolean camOk, boolean imuOk, double rpmL, double rpmR,
                         double vbat, int distF, int distL, int distR) {
            this.seq = seq;
            this.flags = flags;
            this.running = running;
            this.lowbat = lowbat;
            this.stall = stall;
            this.linkLost = linkLost;
            this.estop = estop;
            this.encOk = encOk;
            this.tofOk = tofOk;
            this.camOk = camOk;
            this.imuOk = imuOk;
            this.rpmL = rpmL;
            this.rpmR = rpmR;
            this.vbat = vbat;
            this.distF = distF;
            this.distL = distL;
            this.distR = distR;
        }
    }

    public static final class Info {
        public final int protoVer;
        public final String fw;
        public final int wheelDia;
        public final int encPpr;
        public final int gearRatio;
        public final int cpr;
        public final int maxRpm;
        public final int pwmCap;
        public final int sensors;
        public final boolean tof;
        public final boolean cam;
        public final boolean imu;
        public final boolean ina219;
        public final boolean compatible;

        public Info(int protoVer, String fw, int wheelDia, int encPpr, int gearRatio, int cpr,
                    int maxRpm, int pwmCap, int sensors, boolean tof, boolean cam, boolean imu,
                    boolean ina219) {
            this.protoVer = protoVer;
            this.fw = fw;
            this.wheelDia = wheelDia;
            this.encPpr = encPpr;
            this.gearRatio = gearRatio;
            this.cpr = cpr;
            this.maxRpm = maxRpm;
            this.pwmCap = pwmCap;
            this.sensors = sensors;
            this.tof = tof;
            this.cam = cam;
            this.imu = imu;
            this.ina219 = ina219;
            // 协议 v1 为当前唯一已验证版本；更高版本按 v1 兼容模式运行并提示用户。
            this.compatible = protoVer == EXPECTED_PROTO_VER;
        }
    }
}
