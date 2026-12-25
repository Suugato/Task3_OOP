package ru.cg.vertexremover.service;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import ru.cg.vertexremover.io.ModelReader;
import ru.cg.vertexremover.io.ObjReader;
import ru.cg.vertexremover.math.AbstractVector;
import ru.cg.vertexremover.math.Vector2f;
import ru.cg.vertexremover.math.Vector3f;
import ru.cg.vertexremover.model.Model;
import ru.cg.vertexremover.model.Polygon;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

class SafeVertexRemoverTest {

    private final VertexRemover vertexRemover = new SafeVertexRemover();
    private final ModelReader modelReader = new ObjReader();

    private Polygon createPolygon(Integer... indices) {
        Polygon polygon = new Polygon();
        polygon.setVertexIndices(Arrays.asList(indices));
        return polygon;
    }

    private Model createTwoTrianglesModel() {
        Model model = new Model();
        model.getVertices().add(new Vector3f(0, 0, 0)); // 0
        model.getVertices().add(new Vector3f(1, 0, 0)); // 1
        model.getVertices().add(new Vector3f(0, 1, 0)); // 2
        model.getVertices().add(new Vector3f(1, 1, 0)); // 3

        model.getPolygons().add(createPolygon(0, 1, 2));
        model.getPolygons().add(createPolygon(1, 3, 2));
        return model;
    }

    @Test
    void testRemoveSingleVertexDeletesAttachedPolygonAndRemapsIndices() {
        Model model = createTwoTrianglesModel();

        vertexRemover.removeVertices(model, List.of(0));

        Assertions.assertEquals(3, model.getVertices().size());
        Assertions.assertTrue(model.getVertices().get(0).equals(new Vector3f(1, 0, 0)));
        Assertions.assertTrue(model.getVertices().get(1).equals(new Vector3f(0, 1, 0)));
        Assertions.assertTrue(model.getVertices().get(2).equals(new Vector3f(1, 1, 0)));

        Assertions.assertEquals(1, model.getPolygons().size());
        Assertions.assertEquals(Arrays.asList(0, 2, 1), model.getPolygons().get(0).getVertexIndices());
    }

    @Test
    void testRemoveSharedVertexDeletesAllAttachedPolygons() {
        Model model = createTwoTrianglesModel();

        vertexRemover.removeVertices(model, List.of(1));

        Assertions.assertEquals(3, model.getVertices().size());
        Assertions.assertTrue(model.getPolygons().isEmpty());
    }

    @Test
    void testRemoveMultipleVerticesWithDuplicatesAndUnsortedOrder() {
        Model model = new Model();
        model.getVertices().add(new Vector3f(0, 0, 0)); // 0 (удалим)
        model.getVertices().add(new Vector3f(1, 0, 0)); // 1 -> 0
        model.getVertices().add(new Vector3f(2, 0, 0)); // 2 (удалим)
        model.getVertices().add(new Vector3f(3, 0, 0)); // 3 -> 1
        model.getVertices().add(new Vector3f(4, 0, 0)); // 4 -> 2

        model.getPolygons().add(createPolygon(1, 3, 4));
        model.getPolygons().add(createPolygon(0, 1, 2));

        vertexRemover.removeVertices(model, Arrays.asList(2, 0, 2));

        Assertions.assertEquals(3, model.getVertices().size());
        Assertions.assertEquals(1, model.getPolygons().size());
        Assertions.assertEquals(Arrays.asList(0, 1, 2), model.getPolygons().get(0).getVertexIndices());
    }

    @Test
    void testRemoveIsolatedVertexKeepsAllPolygonsAndRemapsIndices() {
        Model model = new Model();
        model.getVertices().add(new Vector3f(9, 9, 9)); // 0 — свободная
        model.getVertices().add(new Vector3f(0, 0, 0)); // 1 -> 0
        model.getVertices().add(new Vector3f(1, 0, 0)); // 2 -> 1
        model.getVertices().add(new Vector3f(0, 1, 0)); // 3 -> 2

        model.getPolygons().add(createPolygon(1, 2, 3));

        vertexRemover.removeVertices(model, List.of(0));

        Assertions.assertEquals(3, model.getVertices().size());
        Assertions.assertEquals(1, model.getPolygons().size());
        Assertions.assertEquals(Arrays.asList(0, 1, 2), model.getPolygons().get(0).getVertexIndices());
    }

    @Test
    void testRemoveVertexFromLoadedObjModel() {
        String obj = """
                v -1 0 -1
                v  1 0 -1
                v  1 0  1
                v -1 0  1
                v  0 2  0
                f 1 2 3 4
                f 1 2 5
                f 2 3 5
                f 3 4 5
                f 4 1 5
                """;
        Model pyramid = modelReader.read(obj);

        vertexRemover.removeVertices(pyramid, List.of(4));

        Assertions.assertEquals(4, pyramid.getVertices().size());
        Assertions.assertEquals(1, pyramid.getPolygons().size());
        Assertions.assertEquals(Arrays.asList(0, 1, 2, 3), pyramid.getPolygons().get(0).getVertexIndices());
    }

    @Test
    void testVectorPolymorphism() {
        List<AbstractVector> vectors = Arrays.asList(
                new Vector2f(3, 4),
                new Vector3f(0, 3, 4),
                new Vector3f(0, 0, 0)
        );

        Assertions.assertEquals(2, vectors.get(0).getDimension());
        Assertions.assertEquals(5.0f, vectors.get(0).length(), AbstractVector.EPS);
        Assertions.assertEquals(3, vectors.get(1).getDimension());
        Assertions.assertEquals(5.0f, vectors.get(1).length(), AbstractVector.EPS);
        Assertions.assertTrue(vectors.get(2).isZero());
    }

    @Test
    void testRemoveAllVertices() {
        Model model = createTwoTrianglesModel();

        vertexRemover.removeVertices(model, Arrays.asList(0, 1, 2, 3));

        Assertions.assertTrue(model.getVertices().isEmpty());
        Assertions.assertTrue(model.getPolygons().isEmpty());
    }

    @Test
    void testRemoveEmptyListDoesNothing() {
        Model model = createTwoTrianglesModel();

        vertexRemover.removeVertices(model, Collections.emptyList());

        Assertions.assertEquals(4, model.getVertices().size());
        Assertions.assertEquals(2, model.getPolygons().size());
    }

    @Test
    void testPreservesTextureAndNormalIndicesOnRemainingPolygons() {
        Model model = createTwoTrianglesModel();
        model.getPolygons().get(1).setTextureVertexIndices(Arrays.asList(10, 11, 12));
        model.getPolygons().get(1).setNormalIndices(Arrays.asList(20, 21, 22));

        vertexRemover.removeVertices(model, List.of(0));

        Assertions.assertEquals(1, model.getPolygons().size());
        Assertions.assertEquals(Arrays.asList(10, 11, 12), model.getPolygons().get(0).getTextureVertexIndices());
        Assertions.assertEquals(Arrays.asList(20, 21, 22), model.getPolygons().get(0).getNormalIndices());
    }

    @Test
    void testNegativeIndexThrows() {
        Model model = createTwoTrianglesModel();
        Assertions.assertThrows(IndexOutOfBoundsException.class,
                () -> vertexRemover.removeVertices(model, List.of(-1)));
    }

    @Test
    void testIndexOutOfBoundsThrows() {
        Model model = createTwoTrianglesModel();
        Assertions.assertThrows(IndexOutOfBoundsException.class,
                () -> vertexRemover.removeVertices(model, List.of(4)));
    }

    @Test
    void testNullModelThrows() {
        Assertions.assertThrows(IllegalArgumentException.class,
                () -> vertexRemover.removeVertices(null, List.of(0)));
    }

    @Test
    void testNullIndicesCollectionThrows() {
        Model model = createTwoTrianglesModel();
        Assertions.assertThrows(IllegalArgumentException.class,
                () -> vertexRemover.removeVertices(model, null));
    }

    @Test
    void testNullElementInIndicesThrows() {
        Model model = createTwoTrianglesModel();
        List<Integer> indicesWithNull = new ArrayList<>();
        indicesWithNull.add(0);
        indicesWithNull.add(null);

        Assertions.assertThrows(IllegalArgumentException.class,
                () -> vertexRemover.removeVertices(model, indicesWithNull));
    }
}
