# Bank Transaction Reconciliation System

A high-performance Java 8 tool designed to reconcile massive transaction datasets between internal logs and partner statements using memory-efficient algorithms.

## 🚀 Architectural Overview

The system is built to handle files that exceed the available JVM Heap memory. It implements a **Big Data** approach to sorting and merging:

1.  **External Merge Sort**:
    *   **Phase 1 (Split/Sort):** Large unsorted files are read in chunks, sorted in-memory, and persisted as temporary sorted runs on disk.
    *   **Phase 2 (N-Way Merge):** Uses a `PriorityQueue` (Min-Heap) to merge multiple sorted chunks into a single globally sorted file.
2.  **Reconciliation Engine**:
    *   Implements a **Sort-Merge Join** algorithm to compare two sorted streams.
    *   Uses **Lazy Loading** via custom buffers to maintain near-zero memory footprint during comparison.

## 🛠 Tech Stack

*   **Language:** Java 8 (Standard Edition)
*   **Build Tool:** Maven (Standard Directory Layout)
*   **Testing:** JUnit 5
*   **IDE:** Eclipse / IntelliJ IDEA

## 📋 Features & Business Rules

The engine identifies three types of discrepancies:
*   **Value Mismatch:** Transactions with the same ID but different amounts (using `BigDecimal` for financial precision).
*   **Missing in Partner:** Records found internally but absent in the partner's file.
*   **Extra in Partner:** Records found in the partner's file but absent in the internal log.

## 📂 Project Structure

```
src/
├── main/
│   ├── java/com/bank/reconciliation/
│   │   ├── model/      # Domain entities (Transaction)
│   │   ├── service/    # Core business logic (ReconciliationService)
│   │   ├── io/         # Low-level I/O & External Sort (FileProcessor, FileBuffer)
│   │   └── BankReconciliation.java    # Application Entry Point
│   └── resources/      # Input CSV files (file_internal.csv, file_partner.csv)
└── test/
    └── java/com/bank/reconciliation/ # Unit and Integration tests
```
  
 
## ⚙️ How to Run

**Prerequisites**

*   JDK 8 installed.
*   Maven 3.x (optional, for CLI build).

**Setup in (Eclipse/IntelliJ)**

1.  Clone the repository.
1.  Import the project as an **Existing Maven Project**.
2.  Ensure `src/main/resources` is marked as a **Source Folder** in the Build Path.
3.  Run `BankReconciliation.java` as a **Java Application**.

**Sample Output**

```
### Starting Bank Reconciliation ###
Internal File: file_internal.csv
Partner File: file_partner.csv
[VALUE MISMATCH] ID: TX065
[MISSING IN PARTNER] ID: TX080
[EXTRA IN PARTNER] ID: TX089
(...)
[MISSING IN PARTNER] ID: TX014
[VALUE MISMATCH] ID: TX018
--------------------------------------
Total Value Mismatches: 15
Total Extra in Partner: 12
Total Missing Internally: 9
---------------------------------------
Process Finished Successfully.
Total Differences: 36

```
# 🧪 Running Tests

The test suite validates the 36 discrepancies (Value Mismatch, Missing Internally, Extra in Partner) and edge cases like malformed CSVs.

In Eclipse: Right-click `src/test/java` -> Run As -> JUnit Test.

# 📊 Performance & Scalability Notes

*   Precision: Uses `BigDecimal` for all monetary calculations, preventing floating-point rounding errors critical in banking.
*   Resource Safety: Uses try-with-resources to prevent file descriptor leaks.
*   I/O Efficiency: Uses BufferedReader with internal buffering to minimize disk seek operations.

# 🛡 Business Rules (36 Discrepancies)

The current sample dataset in resources is configured to trigger:

*   9 Missing in Partner: Records only present in the internal log.
*   15 Value Mismatches: Same ID, different amounts.
*   12 Extra in Partner: Records only present in the partner's statement.

    