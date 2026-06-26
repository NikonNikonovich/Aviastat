package com.example.aviastat.parser;

import com.example.aviastat.model.FlightData;
import java.io.IOException;

public interface DataParser {
    FlightData parse(String filePath) throws IOException;
    String getFormat();
}
