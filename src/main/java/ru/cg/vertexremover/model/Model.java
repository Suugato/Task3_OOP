package ru.cg.vertexremover.model;

import ru.cg.vertexremover.math.Vector2f;
import ru.cg.vertexremover.math.Vector3f;

import java.util.ArrayList;
import java.util.List;

public class Model {
    private List<Vector3f> vertices = new ArrayList<>();
    private List<Vector2f> textureVertices = new ArrayList<>();
    private List<Vector3f> normals = new ArrayList<>();
    private List<Polygon> polygons = new ArrayList<>();

    public List<Vector3f> getVertices() {
        return vertices;
    }

    public void setVertices(List<Vector3f> vertices) {
        this.vertices = listOrEmpty(vertices);
    }

    public List<Vector2f> getTextureVertices() {
        return textureVertices;
    }

    public void setTextureVertices(List<Vector2f> textureVertices) {
        this.textureVertices = listOrEmpty(textureVertices);
    }

    public List<Vector3f> getNormals() {
        return normals;
    }

    public void setNormals(List<Vector3f> normals) {
        this.normals = listOrEmpty(normals);
    }

    public List<Polygon> getPolygons() {
        return polygons;
    }

    public void setPolygons(List<Polygon> polygons) {
        this.polygons = listOrEmpty(polygons);
    }

    private <T> List<T> listOrEmpty(List<T> list) {
        return list == null ? new ArrayList<>() : list;
    }
}
