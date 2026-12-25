package ru.cg.vertexremover.io;

import ru.cg.vertexremover.model.Model;

public interface ModelReader {
    Model read(String content);
}
