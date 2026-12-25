package ru.cg.vertexremover.service;

import ru.cg.vertexremover.model.Model;

import java.util.Collection;

public interface VertexRemover {
    void removeVertices(Model model, Collection<Integer> vertexIndicesToRemove);
}
