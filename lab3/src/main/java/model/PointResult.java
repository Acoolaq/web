package model;

import java.io.Serializable;

public class PointResult implements Serializable {
    private static final long serialVersionUID = 1L;

    private final double x;
    private final double y;
    private final double r;
    private final boolean hit;
    private final String currentTime;
    private final long executionTimeNanos;

    public PointResult(double x, double y, double r, boolean hit, String currentTime, long executionTimeNanos) {
        this.x = x;
        this.y = y;
        this.r = r;
        this.hit = hit;
        this.currentTime = currentTime;
        this.executionTimeNanos = executionTimeNanos;
    }

    public double getX() { return x; }
    public double getY() { return y; }
    public double getR() { return r; }
    public boolean isHit() { return hit; }
    public String getCurrentTime() { return currentTime; }
    public long getExecutionTimeNanos() { return executionTimeNanos; }
}
