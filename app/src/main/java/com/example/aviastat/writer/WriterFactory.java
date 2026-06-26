package com.example.aviastat.writer;

public class WriterFactory {
    public static DataWriter createWriter(String format) {
        switch (format.toLowerCase()) {
            case "json": return new JsonWriter();
            case "xml": return new XmlWriter();
            default: throw new IllegalArgumentException("Unsupported format: " + format);
        }
    }
}
