package ru.cg.vertexremover.math;

public abstract class AbstractVector {
    public static final float EPS = 1e-6f;

    public abstract int getDimension();

    public abstract float length();

    public boolean isZero() {
        return length() < EPS;
    }
}
