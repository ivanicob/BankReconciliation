package com.bank.reconciliation.service;

import java.io.File;
import java.io.IOException;

import com.bank.reconciliation.io.FileBuffer;

public class ReconciliationService {

	/**
	 * Performs a reconciliation between two sorted transaction files.
	 *
	 * @param internalSorted The internal transaction file, pre-sorted by ID.
	 * @param partnerSorted  The partner's transaction file, pre-sorted by ID.
	 * @throws IOException If an I/O error occurs while reading the files.
	 * @throws IllegalArgumentException If the file format or content is malformed.
	 */
	public int reconcile(File internalSorted, File partnerSorted) throws IOException {
    	
        try (FileBuffer internal = new FileBuffer(internalSorted);
                FileBuffer partner = new FileBuffer(partnerSorted)) {
			
			int totalDifferences = 0;
			int totalValue = 0;
			int totalInternal = 0;
			int totalPartner = 0;
			
	        while (internal.currentLine != null && partner.currentLine != null) {
	        	
	            int cmp = internal.currentLine.getId().compareTo(partner.currentLine.getId());
	
	            if (cmp == 0) {
	            	
	                // Same IDs, verify amount
	                if (internal.currentLine.getAmount().compareTo(partner.currentLine.getAmount()) != 0) {
	                    System.err.println("[VALUE MISMATCH] ID: " + internal.currentLine.getId());
	                    totalDifferences++;
	                    totalValue++;
	                }
	                
	                internal.reload();
	                partner.reload();
	                
	            } else if (cmp < 0) {
	            	
	                System.err.println("[MISSING IN PARTNER] ID: " + internal.currentLine.getId());
	                internal.reload();
	                totalDifferences++;
	                totalInternal++;
	                
	            } else {
	            	
	                System.err.println("[EXTRA IN PARTNER] ID: " + partner.currentLine.getId());
	                partner.reload();
	                totalDifferences++;
	                totalPartner++;
	            }
	        }
	
	        while (internal.currentLine != null) {
	            System.err.println("[MISSING IN PARTNER] ID: " + internal.currentLine.getId());
	            internal.reload();
	            totalDifferences++;
	            totalInternal++;
	        }
	        
	        while (partner.currentLine != null) {
	            System.err.println("[EXTRA IN PARTNER] ID: " + partner.currentLine.getId());
	            partner.reload();
	            totalDifferences++;
	            totalPartner++;
	        }
	        
	        System.out.println("---------------------------------------");
	        System.out.println("Total Value Mismatches: " + totalValue);
	        System.out.println("Total Extra in Partner: " + totalPartner);
	        System.out.println("Total Missing Internally: " + totalInternal);
	        
	        return totalDifferences;
        }
    }
}
