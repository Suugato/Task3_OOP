package ru.cg.vertexremover.service;

import ru.cg.vertexremover.math.Vector3f;
import ru.cg.vertexremover.model.Model;
import ru.cg.vertexremover.model.Polygon;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public class SafeVertexRemover extends AbstractVertexRemover {

    @Override
    protected void doRemoveVertices(Model model, Set<Integer> uniqueIndicesToRemove) {
        int vertexCount = model.getVertices().size();
        int[] indexMapping = new int[vertexCount];

        List<Vector3f> updatedVertices = buildUpdatedVertices(model.getVertices(), uniqueIndicesToRemove, indexMapping);
        List<Polygon> updatedPolygons = buildUpdatedPolygons(model.getPolygons(), indexMapping);

        model.setVertices(updatedVertices);
        model.setPolygons(updatedPolygons);
    }

    private List<Vector3f> buildUpdatedVertices(
            List<Vector3f> oldVertices,
            Set<Integer> indicesToRemove,
            int[] indexMapping
    ) {
        List<Vector3f> newVertices = new ArrayList<>(oldVertices.size() - indicesToRemove.size());
        int newIndex = 0;

        for (int oldIndex = 0; oldIndex < oldVertices.size(); oldIndex++) {
            if (indicesToRemove.contains(oldIndex)) {
                indexMapping[oldIndex] = -1;
                continue;
            }
            indexMapping[oldIndex] = newIndex;
            newVertices.add(oldVertices.get(oldIndex));
            newIndex++;
        }

        return newVertices;
    }

    private List<Polygon> buildUpdatedPolygons(List<Polygon> oldPolygons, int[] indexMapping) {
        List<Polygon> newPolygons = new ArrayList<>();

        for (Polygon polygon : oldPolygons) {
            if (polygon == null || polygon.getVertexIndices() == null) {
                continue;
            }
            if (containsRemovedVertex(polygon, indexMapping)) {
                continue;
            }

            List<Integer> remappedIndices = remapVertexIndices(polygon.getVertexIndices(), indexMapping);
            polygon.setVertexIndices(remappedIndices);
            newPolygons.add(polygon);
        }

        return newPolygons;
    }

    private boolean containsRemovedVertex(Polygon polygon, int[] indexMapping) {
        for (int vertexIndex : polygon.getVertexIndices()) {
            if (vertexIndex < 0 || vertexIndex >= indexMapping.length) {
                throw new IndexOutOfBoundsException("Polygon references invalid vertex index: " + vertexIndex);
            }
            if (indexMapping[vertexIndex] == -1) {
                return true;
            }
        }
        return false;
    }

    private List<Integer> remapVertexIndices(List<Integer> oldIndices, int[] indexMapping) {
        List<Integer> newIndices = new ArrayList<>(oldIndices.size());
        for (int oldIndex : oldIndices) {
            newIndices.add(indexMapping[oldIndex]);
        }
        return newIndices;
    }
}
