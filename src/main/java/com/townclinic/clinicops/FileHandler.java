package com.townclinic.clinicops;

import com.opencsv.CSVReader;
import com.opencsv.exceptions.CsvValidationException;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class FileHandler {

    private static final Logger logger = LogManager.getLogger(FileHandler.class);

    /**
     * Reads doctor details from a CSV file (UC5 simple implementation).
     * Throws exception on any parsing error.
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

                int exp;
                try {
                    exp = Integer.parseInt(expStr);
                } catch (NumberFormatException e) {
                    throw new IllegalArgumentException("Experience must be an integer '" + expStr + "' in CSV row: " + line);
                }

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

                String id = String.format("D%04d", currentId++);
                importedDoctors.add(new Doctor(id, name, spec, exp, shift));
            }
        }
        return importedDoctors;
    }

    /**
     * Reads doctor details from a CSV file using OpenCSV (UC6 implementation).
     * individual malformed rows are skipped (logged as warning) instead of throwing exception.
     * Duplicate checking is done using a combination of Name, Specialization, and Experience.
     */
    public static List<Doctor> readDoctorsWithOpenCSV(String filePath, List<Doctor> existingDoctors, int startingId) throws IOException {
        List<Doctor> importedDoctors = new ArrayList<>();
        int currentId = startingId;

        // Keep a list of all doctors (existing + newly loaded in this session) to prevent duplicates within the same file
        List<Doctor> combinedDoctors = new ArrayList<>(existingDoctors);

        try (CSVReader csvReader = new CSVReader(new FileReader(filePath))) {
            String[] data;
            boolean isHeader = true;
            int lineNumber = 0;

            while ((data = csvReader.readNext()) != null) {
                lineNumber++;
                
                // Skip empty lines
                if (data.length == 0 || (data.length == 1 && data[0].trim().isEmpty())) {
                    continue;
                }

                // Check and skip header
                if (isHeader) {
                    isHeader = false;
                    if (data[0].toLowerCase().contains("name") || data[0].toLowerCase().contains("specialization")) {
                        continue;
                    }
                }

                if (data.length < 4) {
                    logWarning("Line " + lineNumber + ": Skipped due to invalid column count (expected 4 fields).");
                    continue;
                }

                String name = data[0].trim();
                String specStr = data[1].trim();
                String expStr = data[2].trim();
                String shiftStr = data[3].trim();

                if (name.isEmpty() || specStr.isEmpty() || expStr.isEmpty() || shiftStr.isEmpty()) {
                    logWarning("Line " + lineNumber + ": Skipped due to empty fields.");
                    continue;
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
                    logWarning("Line " + lineNumber + ": Skipped due to misspelling of specialization '" + specStr + "'.");
                    continue;
                }

                // Parse Experience as integer
                int exp;
                try {
                    exp = Integer.parseInt(expStr);
                } catch (NumberFormatException e) {
                    logWarning("Line " + lineNumber + ": Skipped due to non-integer experience '" + expStr + "'.");
                    continue;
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
                    logWarning("Line " + lineNumber + ": Skipped due to misspelling of shift '" + shiftStr + "'.");
                    continue;
                }

                // Duplicate Check: Name + Specialization + Experience
                boolean isDuplicate = false;
                for (Doctor doc : combinedDoctors) {
                    if (doc.getName().equalsIgnoreCase(name)
                            && doc.getExperience() == exp
                            && doc.getSpecialization() == spec) {
                        isDuplicate = true;
                        break;
                    }
                }

                if (isDuplicate) {
                    logWarning("Line " + lineNumber + ": Skipped duplicate record for doctor '" + name + "' (Specialization: " + spec + ", Experience: " + exp + " years).");
                    continue;
                }

                // Create and add valid doctor
                String id = String.format("D%04d", currentId++);
                Doctor newDoctor = new Doctor(id, name, spec, exp, shift);
                importedDoctors.add(newDoctor);
                combinedDoctors.add(newDoctor); // add to prevent duplicate checking in next rows
            }
        } catch (CsvValidationException e) {
            logger.error("CSV validation error: " + e.getMessage());
            throw new IOException("CSV validation error on parsing: " + e.getMessage(), e);
        }

        return importedDoctors;
    }

    private static void logWarning(String message) {
        System.out.println(message);
        logger.warn(message);
    }
}
