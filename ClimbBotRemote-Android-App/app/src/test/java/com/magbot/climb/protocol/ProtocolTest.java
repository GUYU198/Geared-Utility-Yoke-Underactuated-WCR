package com.magbot.climb.protocol;

import org.junit.Test;

import static org.junit.Assert.*;

/** 与 E 盘 protocol(2).ts 对齐的期望值；CRC 由独立 Python 脚本计算后写入。 */
public class ProtocolTest {

    @Test
    public void crc8_matchesFirmwarePolynomial() {
        assertEquals(0x00, Protocol.crc8(new byte[]{0x00, 0x00, 0x00, 0x00, 0x00}, 5));
        assertEquals(0xac, Protocol.crc8(new byte[]{(byte) 0xa8, 0x04}, 2));
    }

    @Test
    public void buildCtrl_stopFrame() {
        assertArrayEquals(
                new byte[]{(byte) 0xa5, 0x00, 0x00, 0x00, 0x00, 0x1e},
                Protocol.buildCtrl(0, Protocol.MODE_STOP, 0, 0));
    }

    @Test
    public void buildCtrl_forwardFrame() {
        assertArrayEquals(
                new byte[]{(byte) 0xa5, 0x01, 0x01, 0x64, 0x00, (byte) 0xc2},
                Protocol.buildCtrl(1, Protocol.MODE_RUN, 100, 0));
    }

    @Test
    public void buildCtrl_backFrame_usesTwosComplement() {
        assertArrayEquals(
                new byte[]{(byte) 0xa5, 0x02, 0x01, (byte) 0x9c, 0x00, 0x44},
                Protocol.buildCtrl(2, Protocol.MODE_RUN, -100, 0));
    }

    @Test
    public void buildCtrl_estopFrame() {
        assertArrayEquals(
                new byte[]{(byte) 0xa5, 0x03, 0x02, 0x00, 0x00, (byte) 0xf2},
                Protocol.buildCtrl(3, Protocol.MODE_ESTOP, 0, 0));
    }

    @Test
    public void buildCmd_clearFaultFrame() {
        assertArrayEquals(
                new byte[]{(byte) 0xa8, 0x04, (byte) 0xac},
                Protocol.buildCmd(Protocol.CMD_CLEAR_FAULT));
    }

    @Test
    public void buildConfig_frame() {
        assertArrayEquals(
                new byte[]{(byte) 0xa6, 0x78, 0x1e, (byte) 0xc8, 0x0f, 0x19, 0x55},
                Protocol.buildConfig(new Protocol.Config(120, 30, 200, 1.5, 2.5)));
    }

    @Test
    public void parseConfig_roundTrip() {
        Protocol.Config original = new Protocol.Config(120, 30, 200, 1.5, 2.5);
        Protocol.Config parsed = Protocol.parseConfig(Protocol.buildConfig(original));
        assertNotNull(parsed);
        assertEquals(120, parsed.maxRpm);
        assertEquals(30, parsed.accRpm);
        assertEquals(200, parsed.pwmCap);
        assertEquals(1.5, parsed.kp, 0.001);
        assertEquals(2.5, parsed.ki, 0.001);
    }

    @Test
    public void parseTelemetry_littleEndianAndFlags() {
        byte[] frame = new byte[]{
                (byte) 0x5a, 0x07, 0x01, 0x01, (byte) 0xd2, 0x04,
                (byte) 0xc9, (byte) 0xfd, 0x34, 0x30, (byte) 0xc8, (byte) 0xff, 0x00, (byte) 0x9d
        };
        Protocol.Telemetry t = Protocol.parseTelemetry(frame);
        assertNotNull(t);
        assertEquals(7, t.seq);
        assertTrue(t.running);
        assertTrue(t.encOk);
        assertFalse(t.lowbat);
        assertFalse(t.estop);
        assertEquals(123.4, t.rpmL, 0.001);
        assertEquals(-56.7, t.rpmR, 0.001);
        assertEquals(12.34, t.vbat, 0.001);
        assertEquals(200, t.distF);
        assertEquals(255, t.distL);
    }

    @Test
    public void parseTelemetry_rejectsBadCrc() {
        byte[] frame = Protocol.buildCmd(4);
        assertNull(Protocol.parseTelemetry(frame));
        byte[] bad = new byte[]{
                (byte) 0x5a, 0x07, 0x01, 0x01, (byte) 0xd2, 0x04,
                (byte) 0xc9, (byte) 0xfd, 0x34, 0x30, (byte) 0xc8, (byte) 0xff, 0x00, 0x00
        };
        assertNull(Protocol.parseTelemetry(bad));
    }

    @Test
    public void parseInfo_versionAndWheelDiameter() {
        byte[] frame = new byte[]{
                (byte) 0xa7, 0x01, 0x00, 0x02, 0x3e, 0x0d,
                0x1e, 0x00, (byte) 0x86, 0x01, 0x78, (byte) 0xc8, 0x01, (byte) 0xb3
        };
        Protocol.Info info = Protocol.parseInfo(frame);
        assertNotNull(info);
        assertEquals(1, info.protoVer);
        assertEquals("0.2", info.fw);
        assertEquals(62, info.wheelDia);
        assertEquals(390, info.cpr);
        assertTrue(info.tof);
        assertFalse(info.cam);
        assertTrue(info.compatible);
    }

    @Test
    public void parseInfo_futureVersionStillMarkedIncompatible() {
        byte[] frame = new byte[]{
                (byte) 0xa7, 0x02, 0x00, 0x03, 0x3e, 0x0d,
                0x1e, 0x00, (byte) 0x86, 0x01, 0x78, (byte) 0xc8, 0x01, 0x00
        };
        frame[13] = (byte) Protocol.crc8(frame, 13);
        Protocol.Info info = Protocol.parseInfo(frame);
        assertNotNull(info);
        assertEquals(2, info.protoVer);
        assertFalse(info.compatible);
    }

    @Test
    public void rpmToCmS_usesReportedWheelDiameter() {
        assertEquals(20.13, Protocol.rpmToCmS(62, 62), 0.01);
        assertEquals(22.72, Protocol.rpmToCmS(62, 70), 0.01);
    }

    @Test
    public void esp32s3IntegrationGuideCrcVectors() {
        assertArrayEquals(
                new byte[]{(byte) 0xa5, 0x00, 0x01, 0x32, 0x00, (byte) 0xa6},
                Protocol.buildCtrl(0, Protocol.MODE_RUN, 50, 0));
        assertArrayEquals(
                new byte[]{(byte) 0xa5, 0x01, 0x00, 0x00, 0x00, 0x08},
                Protocol.buildCtrl(1, Protocol.MODE_STOP, 0, 0));
        assertArrayEquals(
                new byte[]{(byte) 0xa5, 0x02, 0x01, 0x00, 0x32, (byte) 0xc7},
                Protocol.buildCtrl(2, Protocol.MODE_RUN, 0, 50));
        assertArrayEquals(
                new byte[]{(byte) 0xa5, 0x03, 0x01, (byte) 0xe2, 0x00, 0x26},
                Protocol.buildCtrl(3, Protocol.MODE_RUN, -30, 0));
        assertArrayEquals(
                new byte[]{(byte) 0xa8, 0x01, (byte) 0xb7},
                Protocol.buildCmd(Protocol.CMD_CLEAR_ODOM));
    }

    @Test
    public void saveConfigCommandIsDefined() {
        assertEquals(5, Protocol.CMD_SAVE_CONFIG);
        assertArrayEquals(
                new byte[]{(byte) 0xa8, 0x05, (byte) Protocol.crc8(new byte[]{(byte) 0xa8, 0x05}, 2)},
                Protocol.buildCmd(Protocol.CMD_SAVE_CONFIG));
    }

    @Test
    public void parseTelemetry_sensorFlags() {
        byte[] frame = new byte[]{
                (byte) 0x5a, 0x09, (byte) 0xe0, 0x01,
                0x00, 0x00, 0x00, 0x00, (byte) 0xe0, 0x2e,
                (byte) 0xff, (byte) 0xff, (byte) 0xff, 0x6b
        };
        Protocol.Telemetry t = Protocol.parseTelemetry(frame);
        assertNotNull(t);
        assertEquals(9, t.seq);
        assertTrue(t.tofOk);
        assertTrue(t.camOk);
        assertTrue(t.imuOk);
        assertTrue(t.encOk);
        assertFalse(t.running);
    }

    @Test
    public void parseInfo_ina219SensorBit() {
        byte[] frame = new byte[]{
                (byte) 0xa7, 0x01, 0x00, 0x02, 0x3e, 0x0b,
                0x0e, 0x01, (byte) 0x9a, 0x0b, 0x1c, 0x1e, 0x0f, (byte) 0x9b
        };
        Protocol.Info info = Protocol.parseInfo(frame);
        assertNotNull(info);
        assertEquals("0.2", info.fw);
        assertEquals(62, info.wheelDia);
        assertEquals(11, info.encPpr);
        assertEquals(270, info.gearRatio);
        assertEquals(2970, info.cpr);
        assertEquals(28, info.maxRpm);
        assertEquals(30, info.pwmCap);
        assertTrue(info.tof);
        assertTrue(info.cam);
        assertTrue(info.imu);
        assertTrue(info.ina219);
    }
}
