package ru.cg.vertexremover.io;

public class ObjReaderException extends RuntimeException {
    public ObjReaderException(String message, int lineNumber) {
        super("Error parsing OBJ on line " + lineNumber + ": " + message);
    }
}
