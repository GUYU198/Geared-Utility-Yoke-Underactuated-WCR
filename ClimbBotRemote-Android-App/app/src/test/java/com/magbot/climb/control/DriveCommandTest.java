package com.magbot.climb.control;

import com.magbot.climb.protocol.Protocol;

import org.junit.Test;

import static org.junit.Assert.*;

public class DriveCommandTest {

    @Test
    public void fourDirectionsMapToThrottleSteer() {
        assertEquals(Protocol.MODE_RUN, DriveCommand.forward(70).mode);
        assertEquals(70, DriveCommand.forward(70).throttle);
        assertEquals(0, DriveCommand.forward(70).steer);

        assertEquals(-70, DriveCommand.back(70).throttle);
        assertEquals(0, DriveCommand.back(70).steer);

        assertEquals(0, DriveCommand.left(70).throttle);
        assertEquals(-70, DriveCommand.left(70).steer);

        assertEquals(0, DriveCommand.right(70).throttle);
        assertEquals(70, DriveCommand.right(70).steer);
    }

    @Test
    public void diagonalDirectionsAreTravellingTurns() {
        DriveCommand fl = DriveCommand.forwardLeft(70);
        assertEquals(70, fl.throttle);
        assertEquals(-49, fl.steer);
        assertTrue(fl.throttle + fl.steer > 0);  // 左轮仍前进
        assertTrue(fl.throttle - fl.steer > 0);  // 右轮仍前进

        DriveCommand fr = DriveCommand.forwardRight(70);
        assertEquals(70, fr.throttle);
        assertEquals(49, fr.steer);
        assertTrue(fr.throttle + fr.steer > 0);
        assertTrue(fr.throttle - fr.steer > 0);

        DriveCommand bl = DriveCommand.backLeft(70);
        assertEquals(-70, bl.throttle);
        assertEquals(-49, bl.steer);
        assertTrue(bl.throttle + bl.steer < 0);
        assertTrue(bl.throttle - bl.steer < 0);

        DriveCommand br = DriveCommand.backRight(70);
        assertEquals(-70, br.throttle);
        assertEquals(49, br.steer);
        assertTrue(br.throttle + br.steer < 0);
        assertTrue(br.throttle - br.steer < 0);
    }

    @Test
    public void stopAndEstopUseDistinctModes() {
        assertEquals(Protocol.MODE_STOP, DriveCommand.stop().mode);
        assertEquals(Protocol.MODE_ESTOP, DriveCommand.estop().mode);
        assertTrue(DriveCommand.stop().isStopLike());
        assertTrue(DriveCommand.estop().isStopLike());
        assertFalse(DriveCommand.forward(50).isStopLike());
    }

    @Test
    public void speedIsClampedToProtocolRange() {
        assertEquals(100, DriveCommand.forward(200).throttle);
        assertEquals(-100, DriveCommand.back(200).throttle);
        assertEquals(-100, DriveCommand.left(200).steer);
    }
}
