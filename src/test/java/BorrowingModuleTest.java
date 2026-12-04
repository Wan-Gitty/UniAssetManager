import com.uniasset.Manager.AssetManager;
import com.uniasset.Manager.BorrowingManager;
import com.uniasset.Model.Asset;
import com.uniasset.Model.AssetStatus;
import com.uniasset.Model.Borrowing;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;

/** Safe smoke test. Uses a temporary data file and does not alter your team's data. */
public class BorrowingModuleTest {
    public static void main(String[] args) throws Exception {
        Path tempDir = Files.createTempDirectory("uniasset-member3-test");
        String testFile = tempDir.resolve("borrowings.txt").toString();
        AssetManager assets = new AssetManager();
        assets.addAsset(new Asset("AST001", "Laptop", AssetStatus.AVAILABLE));
        BorrowingManager manager = new BorrowingManager(assets, testFile);

        System.out.println("=== MEMBER 3: BORROWING MODULE VERIFICATION ===");
        Borrowing request = manager.createRequest("USR001", "AST001", LocalDate.now().minusDays(1));
        System.out.println("Created Request: " + request.getBorrowingId() + " | Student: "
                + request.getStudentId() + " | Asset: " + request.getAssetId()
                + " | Status: " + request.getStatus());
        if (!manager.approveRequest(request.getBorrowingId())) throw new AssertionError("Approval failed.");
        System.out.println("Approved " + request.getBorrowingId() + " -> Borrowing Status: "
                + request.getStatus() + " | Asset AST001 Status: " + assets.findAssetById("AST001").getStatus());
        System.out.println("Pending Requests Count: " + manager.getPendingRequests().size());
        System.out.println("Overdue Check: isOverdue() = " + request.isOverdue());
        BorrowingManager reloaded = new BorrowingManager(assets, testFile);
        if (reloaded.getAllBorrowings().size() != 1) throw new AssertionError("Persistence reload failed.");
        System.out.println("Saved and reloaded " + reloaded.getAllBorrowings().size() + " record from temporary test storage.");
        System.out.println("TEST PASSED. Original project data was not changed.");
    }
}
