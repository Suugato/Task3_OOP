package ru.cg.vertexremover.math;

public class Vector2f extends AbstractVector {
    private final float x;
    private final float y;

    public Vector2f(float x, float y) {
        this.x = x;
        this.y = y;
    }

    public float getX() {
        return x;
    }

    public float getY() {
        return y;
    }

    @Override
    public int getDimension() {
        return 2;
    }

    @Override
    public float length() {
        return (float) Math.sqrt(x * x + y * y);
    }

    public boolean equals(Vector2f other) {
        if (other == null) {
            return false;
        }
        return Math.abs(x - other.x) < EPS && Math.abs(y - other.y) < EPS;
    }

    @Override
    public String toString() {
        return String.format("(%.4f, %.4f)", x, y);
    }
}
