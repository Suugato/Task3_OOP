package ru.cg.vertexremover.model;

import java.util.ArrayList;
import java.util.List;

public class Polygon {
    private List<Integer> vertexIndices = new ArrayList<>();
    private List<Integer> textureVertexIndices = new ArrayList<>();
    private List<Integer> normalIndices = new ArrayList<>();

    public List<Integer> getVertexIndices() {
        return vertexIndices;
    }

    public void setVertexIndices(List<Integer> vertexIndices) {
        if (vertexIndices == null || vertexIndices.size() < 3) {
            throw new IllegalArgumentException("Polygon must have at least 3 vertices");
        }
        this.vertexIndices = new ArrayList<>(vertexIndices);
    }

    public List<Integer> getTextureVertexIndices() {
        return textureVertexIndices;
    }

    public void setTextureVertexIndices(List<Integer> textureVertexIndices) {
        this.textureVertexIndices = textureVertexIndices == null
                ? new ArrayList<>()
                : new ArrayList<>(textureVertexIndices);
    }

    public List<Integer> getNormalIndices() {
        return normalIndices;
    }

    public void setNormalIndices(List<Integer> normalIndices) {
        this.normalIndices = normalIndices == null
                ? new ArrayList<>()
                : new ArrayList<>(normalIndices);
    }
}
