package com.example.aviastat.writer;

import com.example.aviastat.model.FlightData;
import java.io.IOException;

public interface DataWriter {
    void write(FlightData data, String filePath) throws IOException;
    String getFormat();
}
