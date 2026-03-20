package com.bank.reconciliation.io;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import java.io.File;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.util.Arrays;
import java.util.List;

import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

import com.bank.reconciliation.model.Transaction;

public class FileProcessorTest {

    @Rule
    public TemporaryFolder tempFolder = new TemporaryFolder();

    @Test
    public void testParseValidLine() {
        String line = "TX001,150.50,EUR";
        Transaction transaction = FileProcessor.parse(line);
        
        assertNotNull(transaction);
        assertEquals("TX001", transaction.getId());
        assertEquals(new BigDecimal("150.50"), transaction.getAmount());
        assertEquals("EUR", transaction.getCurrency());
    }

    @Test(expected = Exception.class)
    public void testParseInvalidLine() {
        String invalidLine = "TX001,invalid_amount,EUR";
        FileProcessor.parse(invalidLine);
    }

    @Test
    public void testSplitAndSortCreatesMultipleFiles() throws IOException {
    	
        // Create file with 110 lines (should generate 3 chunks: 50, 50, 10)
        File inputFile = tempFolder.newFile("large_input.csv");
        StringBuilder content = new StringBuilder();
        
        for (int i = 110; i > 0; i--) {
            content.append(String.format("TX%03d,10.00,EUR\n", i));
        }
        Files.write(inputFile.toPath(), content.toString().getBytes());

        List<File> chunks = FileProcessor.splitAndSort(inputFile);

        assertEquals("Should generate 3 chunks for 110 records (CHUNK_SIZE=50)", 3, chunks.size());
        
        // Check if the first chunk is internally ordered
        List<String> firstChunkLines = Files.readAllLines(chunks.get(0).toPath());
        assertTrue("First ID must be TX061 (sorted within the first batch of 50)", 
                   firstChunkLines.get(0).startsWith("TX061"));
    }

    @Test
    public void testMergeSortedFilesGlobalOrder() throws IOException {
    	
        // Create two pre-ordered chunks manually
        File chunk1 = tempFolder.newFile("chunk1.tmp");
        Files.write(chunk1.toPath(), Arrays.asList("TX001,10.00,EUR", "TX003,30.00,EUR"));

        File chunk2 = tempFolder.newFile("chunk2.tmp");
        Files.write(chunk2.toPath(), Arrays.asList("TX002,20.00,EUR", "TX004,40.00,EUR"));

        String outputPath = tempFolder.getRoot().getAbsolutePath() + "/merged.csv";
        File result = FileProcessor.mergeSortedFiles(Arrays.asList(chunk1, chunk2), outputPath);

        List<String> mergedLines = Files.readAllLines(result.toPath());

        // Check global order
        assertEquals(4, mergedLines.size());
        assertTrue(mergedLines.get(0).startsWith("TX001"));
        assertTrue(mergedLines.get(1).startsWith("TX002"));
        assertTrue(mergedLines.get(2).startsWith("TX003"));
        assertTrue(mergedLines.get(3).startsWith("TX004"));
    }

    @Test
    public void testParseEmptyOrNull() {
        assertNull(FileProcessor.parse(""));
        assertNull(FileProcessor.parse(null));
        assertNull(FileProcessor.parse("   "));
    }
}
