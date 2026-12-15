package com.magbot.climb.control;

import com.magbot.climb.protocol.Protocol;

import org.junit.Test;

import static org.junit.Assert.*;

public class SafetyPolicyTest {

    private static Protocol.Telemetry telemetry(boolean lowbat, boolean linkLost, boolean estop) {
        int flags = (lowbat ? 1 << 1 : 0) | (linkLost ? 1 << 3 : 0) | (estop ? 1 << 4 : 0);
        return new Protocol.Telemetry(0, flags, false, lowbat, false, linkLost, estop,
                false, false, false, false, 0, 0, 11.0, 255, 255, 255);
    }

    @Test
    public void staleLinkLostMustNotSilentlyBlockRun() {
        Protocol.Telemetry t = telemetry(false, true, false);
        assertTrue(SafetyPolicy.DEFAULT.allow(DriveCommand.forward(70), t));
    }

    @Test
    public void firmwareEstopFlagMustNotDeadlockRecovery() {
        Protocol.Telemetry t = telemetry(false, false, true);
        assertTrue(SafetyPolicy.DEFAULT.allow(DriveCommand.forward(70), t));
    }

    @Test
    public void lowBatteryStillLimitsSpeed() {
        Protocol.Telemetry t = telemetry(true, false, false);
        assertEquals(40, SafetyPolicy.DEFAULT.speedLimit(t));
    }
}
