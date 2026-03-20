package com.bank.reconciliation.service;

import static org.junit.Assert.assertEquals;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;

import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

public class ReconciliationServiceTest {

   @Rule
    public TemporaryFolder tempFolder = new TemporaryFolder();

    @Test
    public void testReconcileShouldReturnExact36Differences() throws IOException {
    	
        // 1. Setup: Creating temporary files with the ratio 15 (value), 9 (internal), 12 (partner)
        File internalFile = tempFolder.newFile("internal.csv");
        File partnerFile = tempFolder.newFile("partner.csv");

        List<String> internalData = new ArrayList<>();
        List<String> partnerData = new ArrayList<>();

        // 64 Matching Records (Base for reaching 100)
        for (int i = 1; i <= 64; i++) {
            String line = String.format("TX%03d,100.00,EUR", i);
            internalData.add(line);
            partnerData.add(line);
        }

        // 15 Value Discrepancies (65 to 79)
        for (int i = 65; i <= 79; i++) {
            internalData.add(String.format("TX%03d,100.00,EUR", i));
            partnerData.add(String.format("TX%03d,200.00,EUR", i));
        }

        // 9 Exclusive Internal Records (80 to 88)
        for (int i = 80; i <= 88; i++) {
            internalData.add(String.format("TX%03d,100.00,EUR", i));
        }

        // 12 Exclusive Partner Records (89 to 100)
        for (int i = 89; i <= 100; i++) {
            partnerData.add(String.format("TX%03d,100.00,EUR", i));
        }

        Files.write(internalFile.toPath(), internalData);
        Files.write(partnerFile.toPath(), partnerData);

        // 2. Execution
        ReconciliationService service = new ReconciliationService();
        int result = service.reconcile(internalFile, partnerFile);

        // 3. Return Validation (Total: 15 + 9 + 12 = 36)
        assertEquals("The total number of discrepancies must be exactly 36", 36, result);
    }

    @Test(expected = IOException.class)
    public void testReconcileWithNonExistentFileShouldThrowException() throws IOException {
        ReconciliationService service = new ReconciliationService();
        File fakeFile = new File("non_existent_path.csv");
        
        // Should throw an IOException when trying to open the FileBuffer
        service.reconcile(fakeFile, fakeFile);
    }

    @Test(expected = Exception.class)
    public void testReconcileWithMalformedFileShouldFail() throws IOException {
        File malformedFile = tempFolder.newFile("malformed.csv");
        Files.write(malformedFile.toPath(), "ID_WITHOUT_VALUE_AND_CURRENCY".getBytes());

        ReconciliationService service = new ReconciliationService();
        service.reconcile(malformedFile, malformedFile);
    }
}