package com.townclinic.clinicops;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class FileHandler {

    /**
     * Reads doctor details from a CSV file.
     * Throws an exception on any parsing/validation errors (format sensitive).
     *
     * @param filePath   The path to the CSV file.
     * @param startingId The ID counter to begin auto-generation.
     * @return A list of parsed Doctor objects.
     * @throws IOException If file reading fails.
     */
    public static List<Doctor> readDoctorsFromCSV(String filePath, int startingId) throws IOException {
        List<Doctor> importedDoctors = new ArrayList<>();
        int currentId = startingId;

        try (BufferedReader br = new BufferedReader(new FileReader(filePath))) {
            String line;
            boolean isHeader = true;
            while ((line = br.readLine()) != null) {
                if (line.trim().isEmpty()) {
                    continue;
                }
                
                // Parse and skip header if present
                if (isHeader) {
                    isHeader = false;
                    if (line.toLowerCase().contains("name") || line.toLowerCase().contains("specialization")) {
                        continue;
                    }
                }

                String[] data = line.split(",");
                if (data.length < 4) {
                    throw new IllegalArgumentException("Invalid row format. Expected 4 fields: Name,Specialization,Experience,Shift");
                }

                String name = data[0].trim();
                String specStr = data[1].trim();
                String expStr = data[2].trim();
                String shiftStr = data[3].trim();

                if (name.isEmpty() || specStr.isEmpty() || expStr.isEmpty() || shiftStr.isEmpty()) {
                    throw new IllegalArgumentException("CSV row contains empty fields: " + line);
                }

                // Match Specialization Enum case-insensitively
                Specialization spec = null;
                for (Specialization s : Specialization.values()) {
                    if (s.name().equalsIgnoreCase(specStr) || s.getDisplayName().equalsIgnoreCase(specStr)) {
                        spec = s;
                        break;
                    }
                }
                if (spec == null) {
                    throw new IllegalArgumentException("Invalid specialization '" + specStr + "' in CSV row: " + line);
                }

                // Parse Experience as integer
                int exp;
                try {
                    exp = Integer.parseInt(expStr);
                } catch (NumberFormatException e) {
                    throw new IllegalArgumentException("Experience must be an integer '" + expStr + "' in CSV row: " + line);
                }

                // Match Shift Enum case-insensitively
                Shift shift = null;
                for (Shift s : Shift.values()) {
                    if (s.name().equalsIgnoreCase(shiftStr) || s.getDisplayName().equalsIgnoreCase(shiftStr)
                            || s.getDisplayName().toLowerCase().startsWith(shiftStr.toLowerCase())) {
                        shift = s;
                        break;
                    }
                }
                if (shift == null) {
                    throw new IllegalArgumentException("Invalid shift '" + shiftStr + "' in CSV row: " + line);
                }

                // Auto-generate Unique Padded ID
                String id = String.format("D%04d", currentId++);
                importedDoctors.add(new Doctor(id, name, spec, exp, shift));
            }
        }
        return importedDoctors;
    }
}
