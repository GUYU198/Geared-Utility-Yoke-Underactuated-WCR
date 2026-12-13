package com.magbot.climb.control;

import org.junit.Test;

import static org.junit.Assert.*;

public class DpadGeometryTest {

    private static final float HALF = 180f;

    @Test
    public void nineCellsMapToDirections() {
        float x = HALF / 3f;

        assertEquals(Direction.FORWARD_LEFT, DpadGeometry.directionFromCell(-x, -x, HALF));
        assertEquals(Direction.FORWARD, DpadGeometry.directionFromCell(0, -x, HALF));
        assertEquals(Direction.FORWARD_RIGHT, DpadGeometry.directionFromCell(x, -x, HALF));

        assertEquals(Direction.LEFT, DpadGeometry.directionFromCell(-x, 0, HALF));
        assertEquals(Direction.NONE, DpadGeometry.directionFromCell(0, 0, HALF)); // STOP cell
        assertEquals(Direction.RIGHT, DpadGeometry.directionFromCell(x, 0, HALF));

        assertEquals(Direction.BACK_LEFT, DpadGeometry.directionFromCell(-x, x, HALF));
        assertEquals(Direction.BACK, DpadGeometry.directionFromCell(0, x, HALF));
        assertEquals(Direction.BACK_RIGHT, DpadGeometry.directionFromCell(x, x, HALF));
    }

    @Test
    public void insideCellStillResolvesToSameDirection() {
        float x = HALF / 3f;
        assertEquals(Direction.FORWARD_LEFT, DpadGeometry.directionFromCell(-x * 1.2f, -x * 1.4f, HALF));
        assertEquals(Direction.BACK_RIGHT, DpadGeometry.directionFromCell(x * 1.2f, x * 1.4f, HALF));
    }

    @Test
    public void outsideGridReturnsNone() {
        assertEquals(Direction.NONE, DpadGeometry.directionFromCell(HALF + 1, 0, HALF));
        assertEquals(Direction.NONE, DpadGeometry.directionFromCell(0, -HALF - 1, HALF));
    }
}
