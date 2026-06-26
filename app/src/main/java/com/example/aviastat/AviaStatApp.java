package com.example.aviastat;

import com.example.aviastat.converter.DataConverter;
import com.example.aviastat.model.FlightData;
import com.example.aviastat.parser.*;
import com.example.aviastat.writer.*;

import java.io.File;
import java.util.*;

public class AviaStatApp {
    public static void main(String[] args) {
        try {
            Map<String, String> params = parseArguments(args);
            validateRequiredParams(params);
            
            String inputPath = params.get("input");
            String outputPath = params.get("output");
            String outputFormat = params.get("output-format").toLowerCase();
            
            String inputFormat = params.get("input-format");
            if (inputFormat == null || inputFormat.isEmpty()) {
                inputFormat = detectFormat(inputPath);
                System.out.println("Detected input format: " + inputFormat);
            }
            
            System.out.println("Reading from: " + inputPath);
            DataParser parser = ParserFactory.createParser(inputFormat);
            FlightData data = parser.parse(inputPath);
            System.out.println("  Specialists: " + data.getFlightSpecialists().size());
            System.out.println("  Flights: " + data.getFlights().size());
            
            System.out.println("\nConverting data...");
            DataConverter converter = new DataConverter();
            converter.convert(data);
            
            System.out.println("\nWriting to: " + outputPath);
            DataWriter writer = WriterFactory.createWriter(outputFormat);
            writer.write(data, outputPath);
            
            System.out.println("Task is done");
            
        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
            printUsage();
            System.exit(1);
        }
    }
    
    private static Map<String, String> parseArguments(String[] args) {
        Map<String, String> params = new HashMap<>();
        
        for (int i = 0; i < args.length; i++) {
            String arg = args[i];
            
            if (arg.equals("--help") || arg.equals("-h")) {
                printUsage();
                System.exit(0);
            }
            
            if (arg.startsWith("--")) {
                String key = arg.substring(2);
                if (i + 1 < args.length && !args[i + 1].startsWith("-")) {
                    params.put(key, args[++i]);
                }
            } else if (arg.startsWith("-") && arg.length() == 2) {
                String key = switch (arg.substring(1)) {
                    case "i" -> "input";
                    case "o" -> "output";
                    default -> arg.substring(1);
                };
                if (i + 1 < args.length && !args[i + 1].startsWith("-")) {
                    params.put(key, args[++i]);
                }
            }
        }
        
        return params;
    }
    
    private static void validateRequiredParams(Map<String, String> params) {
        if (!params.containsKey("input")) throw new IllegalArgumentException("Missing --input");
        if (!params.containsKey("output")) throw new IllegalArgumentException("Missing --output");
        if (!params.containsKey("output-format")) throw new IllegalArgumentException("Missing --output-format");
    }
    
    private static String detectFormat(String filePath) {
        String name = new File(filePath).getName().toLowerCase();
        if (name.endsWith(".json")) return "json";
        if (name.endsWith(".xml")) return "xml";
        throw new IllegalArgumentException("Cannot detect format for: " + filePath);
    }
    
    private static void printUsage() {
        System.out.println("""
            Usage: java -jar aviastat.jar [OPTIONS]
            
            OPTIONS:
              -i, --input <path>           Input file path (required)
              -o, --output <path>          Output file path (required)
              --input-format <format>      Input format: json, xml
              --output-format <format>     Output format: json, xml (required)
              -h, --help                   Show this help
            """);
    }
}