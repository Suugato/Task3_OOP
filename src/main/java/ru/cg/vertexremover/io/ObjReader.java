package ru.cg.vertexremover.io;

import ru.cg.vertexremover.math.Vector2f;
import ru.cg.vertexremover.math.Vector3f;
import ru.cg.vertexremover.model.Model;
import ru.cg.vertexremover.model.Polygon;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class ObjReader implements ModelReader {

    @Override
    public Model read(String content) {
        if (content == null) {
            throw new IllegalArgumentException("OBJ content must not be null");
        }

        Model model = new Model();
        int lineNumber = 0;

        try (Scanner scanner = new Scanner(content)) {
            while (scanner.hasNextLine()) {
                lineNumber++;
                String line = scanner.nextLine().trim();
                if (line.isEmpty() || line.startsWith("#")) {
                    continue;
                }

                String[] tokens = line.split("\\s+");
                switch (tokens[0]) {
                    case "v" -> model.getVertices().add(parseVector3f(tokens, lineNumber));
                    case "vt" -> model.getTextureVertices().add(parseVector2f(tokens, lineNumber));
                    case "vn" -> model.getNormals().add(parseVector3f(tokens, lineNumber));
                    case "f" -> model.getPolygons().add(parsePolygon(tokens, model, lineNumber));
                    default -> {
                    }
                }
            }
        }

        return model;
    }

    private Vector3f parseVector3f(String[] tokens, int lineNumber) {
        if (tokens.length < 4) {
            throw new ObjReaderException("Too few arguments for 3D vector.", lineNumber);
        }
        try {
            return new Vector3f(
                    Float.parseFloat(tokens[1]),
                    Float.parseFloat(tokens[2]),
                    Float.parseFloat(tokens[3])
            );
        } catch (NumberFormatException e) {
            throw new ObjReaderException("Failed to parse float value.", lineNumber);
        }
    }

    private Vector2f parseVector2f(String[] tokens, int lineNumber) {
        if (tokens.length < 3) {
            throw new ObjReaderException("Too few arguments for texture vertex.", lineNumber);
        }
        try {
            return new Vector2f(
                    Float.parseFloat(tokens[1]),
                    Float.parseFloat(tokens[2])
            );
        } catch (NumberFormatException e) {
            throw new ObjReaderException("Failed to parse float value.", lineNumber);
        }
    }

    private Polygon parsePolygon(String[] tokens, Model model, int lineNumber) {
        if (tokens.length < 4) {
            throw new ObjReaderException("Polygon must have at least 3 vertices.", lineNumber);
        }

        List<Integer> vertexIndices = new ArrayList<>();
        List<Integer> textureIndices = new ArrayList<>();
        List<Integer> normalIndices = new ArrayList<>();

        for (int i = 1; i < tokens.length; i++) {
            String[] parts = tokens[i].split("/");
            vertexIndices.add(resolveIndex(parts[0], model.getVertices().size(), lineNumber));

            if (parts.length > 1 && !parts[1].isEmpty()) {
                textureIndices.add(resolveIndex(parts[1], model.getTextureVertices().size(), lineNumber));
            }
            if (parts.length > 2 && !parts[2].isEmpty()) {
                normalIndices.add(resolveIndex(parts[2], model.getNormals().size(), lineNumber));
            }
        }

        Polygon polygon = new Polygon();
        polygon.setVertexIndices(vertexIndices);
        polygon.setTextureVertexIndices(textureIndices);
        polygon.setNormalIndices(normalIndices);
        return polygon;
    }

    private int resolveIndex(String rawIndex, int currentSize, int lineNumber) {
        try {
            int idx = Integer.parseInt(rawIndex);
            if (idx > 0) {
                return idx - 1;
            }
            if (idx < 0) {
                return currentSize + idx;
            }
            throw new ObjReaderException("Index cannot be zero.", lineNumber);
        } catch (NumberFormatException e) {
            throw new ObjReaderException("Invalid index format: " + rawIndex, lineNumber);
        }
    }
}
