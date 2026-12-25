package ru.cg.vertexremover;

import ru.cg.vertexremover.io.ModelReader;
import ru.cg.vertexremover.model.Model;
import ru.cg.vertexremover.service.VertexRemover;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class ConsoleApp {
    private final ModelReader modelReader;
    private final VertexRemover vertexRemover;

    public ConsoleApp(ModelReader modelReader, VertexRemover vertexRemover) {
        this.modelReader = modelReader;
        this.vertexRemover = vertexRemover;
    }

    public void run(Path modelPath) throws IOException {
        if (!Files.exists(modelPath)) {
            System.out.println("Модель не найдена: " + modelPath.toAbsolutePath());
            return;
        }

        String fileContent = Files.readString(modelPath);
        Model model = modelReader.read(fileContent);

        System.out.println("Загружена модель: " + modelPath.getFileName());
        System.out.println("До удаления -> Вершин: " + model.getVertices().size()
                + ", полигонов: " + model.getPolygons().size());

        List<Integer> indicesToRemove = readIndicesFromUser(model.getVertices().size());
        vertexRemover.removeVertices(model, indicesToRemove);

        System.out.println("После удаления -> Вершин: " + model.getVertices().size()
                + ", полигонов: " + model.getPolygons().size());
    }

    private List<Integer> readIndicesFromUser(int vertexCount) {
        System.out.print("Введите индексы вершин для удаления через пробел (от 0 до "
                + (vertexCount - 1) + "): ");

        Scanner scanner = new Scanner(System.in);
        String line = scanner.nextLine().trim();
        List<Integer> indices = new ArrayList<>();
        if (!line.isEmpty()) {
            for (String token : line.split("\\s+")) {
                indices.add(Integer.parseInt(token));
            }
        }
        return indices;
    }
}
