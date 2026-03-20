package com.bank.reconciliation.io;

import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;

import com.bank.reconciliation.model.Transaction;

public class FileBuffer implements AutoCloseable {

    private BufferedReader reader;
    public Transaction currentLine;
    public String lineRaw;

    public FileBuffer(File file) throws IOException {
        this.reader = Files.newBufferedReader(file.toPath());
        this.reload();
    }

    /**
     * Reads the next available line from the file and updates the current state.
     * 
     * @return {@code true} if a new line was successfully read and parsed; 
     *         {@code false} if the End of File (EOF) has been reached.
     * @throws IOException If a low-level I/O error occurs during the read operation.
     * @throws IllegalArgumentException If the newly read line contains malformed data.
     */
    public boolean reload() throws IOException {
        this.lineRaw = reader.readLine();
        this.currentLine = (lineRaw != null) ? FileProcessor.parse(lineRaw) : null;
        return this.currentLine != null;
    }

    /**
     * Closes the underlying file reader and releases any associated system resources.
     * 
     * @throws IOException If an I/O error occurs while closing the stream.
     */
    @Override
    public void close() throws IOException { 
    	if (reader != null) reader.close();
    }
    
}
