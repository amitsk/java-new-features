package com.example.records;

/**
 * Chapter 6: Records — a simple immutable value object.
 */
public record Point(int x, int y) {

    /** Custom validation in compact constructor */
    // public Point { /* could validate here if needed */ }

    public double distanceTo(Point other) {
        return Math.hypot((double) x - other.x, (double) y - other.y);
    }

    public static Point origin() {
        return new Point(0, 0);
    }
}
