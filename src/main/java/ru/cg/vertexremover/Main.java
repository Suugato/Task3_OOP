package ru.cg.vertexremover;

import ru.cg.vertexremover.io.ModelReader;
import ru.cg.vertexremover.io.ObjReader;
import ru.cg.vertexremover.service.SafeVertexRemover;
import ru.cg.vertexremover.service.VertexRemover;

import java.io.IOException;
import java.nio.file.Path;

public class Main {

    public static void main(String[] args) throws IOException {
        ModelReader reader = new ObjReader();
        VertexRemover remover = new SafeVertexRemover();

        ConsoleApp app = new ConsoleApp(reader, remover);
        app.run(Path.of("models", "cube.obj"));
    }
}
