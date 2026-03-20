package com.bank.reconciliation.io;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.PriorityQueue;

import com.bank.reconciliation.model.Transaction;

public class FileProcessor {

	private static final int CHUNK_SIZE = 50;
	
	/**
	 * Parses a single CSV line into a {@link Transaction} object.
	 * <p>
	 * Expected format: {@code id,amount,currency} (e.g., "TX001,150.50,EUR").
	 * 
	 * @param line The raw CSV line string to be transformed.
	 * @return A {@link Transaction} object, or {@code null} if the line is empty/null.
	 * @throws IllegalArgumentException If the CSV format is malformed or missing fields.
	 */
    public static Transaction parse(String line) {
    	
    	if (line == null || line.trim().isEmpty()) return null;
    	
        String[] parts = line.split(",");
        return new Transaction(parts[0], new BigDecimal(parts[1]), parts[2]);
    }
    
	/**
	 * Splits a large input file into multiple smaller, sorted chunks (Initial Run Generation).
	 * 
	 * @param inputFile The large, unsorted source file to be processed.
	 * @return A list of {@link File} objects representing the sorted temporary chunks.
	 * @throws IOException If a disk I/O error occurs during splitting or sorting.
	 */
    public static List<File> splitAndSort(File inputFile) throws IOException {
    	
        List<File> tempFiles = new ArrayList<>();
        
        try (BufferedReader reader = new BufferedReader(new FileReader(inputFile))) {
        	
            List<String> batch = new ArrayList<>();
            String line = reader.readLine();
            
            while (line != null) {
            	
                batch.add(line);
                
                if (batch.size() >= CHUNK_SIZE) {
                    tempFiles.add(sortAndSave(batch));
                    batch.clear();
                }
                
                line = reader.readLine();
            }
            
            if (!batch.isEmpty()) tempFiles.add(sortAndSave(batch));
        }
        return tempFiles;
    }
        
    /**
     * Merges multiple sorted temporary files (chunks) into a single globally sorted file.
     *
     * @param tempFiles      A list of pre-sorted temporary files to be merged.
     * @param outputFilePath The file system path where the final sorted file will be created.
     * @return A {@link java.io.File} object pointing to the newly created and fully sorted file.
     * @throws java.io.IOException If an I/O error occurs during the reading of chunks or 
     *                             writing of the final output.
     */
    public static File mergeSortedFiles(List<File> tempFiles, String outputFilePath) throws IOException {
    	
        // PriorityQueue stores the current row of each file for quick comparison 
        PriorityQueue<FileBuffer> queue = new PriorityQueue<>(
            Comparator.comparing(fileBuffer -> fileBuffer.currentLine.getId())
        );

        for (File file : tempFiles) {
            FileBuffer fileBuffer = new FileBuffer(file);
            if (fileBuffer.currentLine != null) queue.add(fileBuffer);
        }

        File outputFile = new File("target/" + outputFilePath);
        
        try (BufferedWriter writer = Files.newBufferedWriter(outputFile.toPath())) {
        	
            while (!queue.isEmpty()) {
            	
                FileBuffer minBuffer = queue.poll();
                writer.write(minBuffer.lineRaw);
                writer.newLine();

                if (minBuffer.reload()) {
                    queue.add(minBuffer);
                } else {
                    minBuffer.close();
                }
            }
        }
        return outputFile;
    }
    
    private static File sortAndSave(List<String> batch) throws IOException {
    	
        batch.sort(Comparator.comparing(line -> line.split(",")[0]));
        File temp = File.createTempFile("reconcile_chunk_", ".tmp");
        temp.deleteOnExit();
        Files.write(temp.toPath(), batch);
        
        return temp;
    }
}
