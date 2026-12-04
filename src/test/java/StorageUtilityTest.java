import com.uniasset.Model.AssetStatus;
import com.uniasset.Model.BorrowingStatus;
import com.uniasset.Model.MaintenanceStatus;
import com.uniasset.Storage.FileManager;
import com.uniasset.Util.IDGenerator;

import java.util.ArrayList;

public class StorageUtilityTest {

    public static void main(String[] args) {
        System.out.println("=== MEMBER 5: STORAGE & ID UTILITY VERIFICATION ===");

        FileManager.initAllDataFiles();
        System.out.println("Initialized data/users.txt, assets.txt, borrowings.txt, maintenance.txt.");

        String testFile = "data/test_sample.txt";
        ArrayList<String> sample = new ArrayList<>();
        sample.add("TEST001|Sample line one");
        sample.add("TEST002|Sample line two");
        FileManager.writeLines(testFile, sample);

        ArrayList<String> readBack = FileManager.readLines(testFile);
        if (readBack.size() == 2 && readBack.equals(sample)) {
            System.out.println("Wrote 2 sample records and read back " + readBack.size() + " lines successfully.");
        } else {
            System.out.println("FAILED: expected 2 lines but got " + readBack.size());
        }
        new java.io.File(testFile).delete();

        ArrayList<String> empty = new ArrayList<>();
        System.out.println("IDGenerator (empty, USR)                  -> "
                + IDGenerator.generateNextId("USR", empty));

        ArrayList<String> assetIds = new ArrayList<>();
        assetIds.add("AST001");
        assetIds.add("AST002");
        assetIds.add("AST005");
        System.out.println("IDGenerator ([AST001, AST002, AST005])    -> "
                + IDGenerator.generateNextId("AST", assetIds));

        System.out.println("All prefixes (empty): "
                + IDGenerator.generateNextId("USR", empty) + ", "
                + IDGenerator.generateNextId("AST", empty) + ", "
                + IDGenerator.generateNextId("BRW", empty) + ", "
                + IDGenerator.generateNextId("MNT", empty));

        System.out.println("ID Format Check (BRW001, BRW)             -> "
                + IDGenerator.isValidIdFormat("BRW001", "BRW"));
        System.out.println("ID Format Check (BRW1, BRW)               -> "
                + IDGenerator.isValidIdFormat("BRW1", "BRW"));

        System.out.println("Enums verified: " + AssetStatus.AVAILABLE
                + " \u2502 " + BorrowingStatus.PENDING
                + " \u2502 " + MaintenanceStatus.OPEN);
    }
}
