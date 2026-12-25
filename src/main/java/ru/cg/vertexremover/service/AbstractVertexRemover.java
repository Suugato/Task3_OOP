package ru.cg.vertexremover.service;

import ru.cg.vertexremover.model.Model;

import java.util.Collection;
import java.util.HashSet;
import java.util.Set;

public abstract class AbstractVertexRemover implements VertexRemover {

    @Override
    public final void removeVertices(Model model, Collection<Integer> vertexIndicesToRemove) {
        validateModel(model);
        if (vertexIndicesToRemove == null) {
            throw new IllegalArgumentException("Vertex indices collection must not be null");
        }
        if (vertexIndicesToRemove.isEmpty()) {
            return;
        }

        Set<Integer> uniqueIndices = validateAndCollectIndices(vertexIndicesToRemove, model.getVertices().size());
        doRemoveVertices(model, uniqueIndices);
    }

    protected abstract void doRemoveVertices(Model model, Set<Integer> uniqueIndicesToRemove);

    private void validateModel(Model model) {
        if (model == null) {
            throw new IllegalArgumentException("Model must not be null");
        }
        if (model.getVertices() == null || model.getPolygons() == null) {
            throw new IllegalArgumentException("Model vertices and polygons must not be null");
        }
    }

    private Set<Integer> validateAndCollectIndices(Collection<Integer> indices, int vertexCount) {
        Set<Integer> uniqueIndices = new HashSet<>();
        for (Integer index : indices) {
            if (index == null) {
                throw new IllegalArgumentException("Vertex index must not be null");
            }
            if (index < 0 || index >= vertexCount) {
                throw new IndexOutOfBoundsException(
                        "Vertex index out of bounds: " + index + " (vertices count: " + vertexCount + ")"
                );
            }
            uniqueIndices.add(index);
        }
        return uniqueIndices;
    }
}
