package com.example.aviastat.parser;

public class ParserFactory {
    public static DataParser createParser(String format) {
        switch (format.toLowerCase()) {
            case "json": return new JsonParser();
            case "xml": return new XmlParser();
            default: throw new IllegalArgumentException("Unsupported format: " + format);
        }
    }
}