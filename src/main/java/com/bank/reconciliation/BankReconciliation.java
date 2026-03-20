package com.bank.reconciliation;

import java.io.File;
import java.io.IOException;
import java.util.List;

import com.bank.reconciliation.io.FileProcessor;
import com.bank.reconciliation.service.ReconciliationService;

public class BankReconciliation {

	public static void main(String[] args) {
        try {
        	
            File internalFile = new File(BankReconciliation.class.getClassLoader().getResource("file_internal.csv").getFile());
            File partenerFile = new File(BankReconciliation.class.getClassLoader().getResource("file_partner.csv").getFile());

            if (!isValidFile(internalFile) || !isValidFile(partenerFile)) {
            	System.err.println("Error: Files CSV not found or invalid in src/main/resources");
            	return;
            }
            
            System.out.println("### Starting Bank Reconciliation ###\n");
            System.out.println("Internal File: " + internalFile.getName());
            System.out.println("Partner File: " + partenerFile.getName());
            
            // 1. Split (Phase 1)
            List<File> internalChunks = FileProcessor.splitAndSort(internalFile);
            List<File> partnerChunks = FileProcessor.splitAndSort(partenerFile);

            // 2. Merge using PriorityQueue (Phase 2)
            File sortedInternal = FileProcessor.mergeSortedFiles(internalChunks, "internal_sorted.tmp");
            File sortedPartner = FileProcessor.mergeSortedFiles(partnerChunks, "partner_sorted.tmp");

            // 3. Reconciliation (Phase 3)        	
            ReconciliationService service = new ReconciliationService();
        	int totalDifferences = service.reconcile(sortedInternal, sortedPartner);

            System.out.println("---------------------------------------");
            System.out.println("Process Finished Successfully.");
            System.out.println("Total Differences: " + totalDifferences + "\n");

		} catch (IOException e) {
		    throw new RuntimeException("Critical execution failure", e);
		}
    }
	
	private static boolean isValidFile(File file) {
	    return file.exists()            
	           && file.isFile()         
	           && file.canRead()        
	           && file.length() > 0;    
	}
}