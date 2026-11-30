package Manager;

import Model.Asset;
import Model.AssetStatus;
import Model.Borrowing;
import Model.BorrowingStatus;
import Storage.FileManager;
import Util.IDGenerator;

import java.time.LocalDate;
import java.util.ArrayList;

/** Member 3 business logic. AssetManager is injected to avoid hard-coded global dependencies. */
public class BorrowingManager {
    private final ArrayList<Borrowing> borrowings = new ArrayList<>();
    private final String filePath;
    private final AssetManager assetManager;
    private static final int MAX_ACTIVE_BORROWINGS = 3;

    public BorrowingManager(AssetManager assetManager) { this(assetManager, "data/borrowings.txt"); }
    public BorrowingManager(AssetManager assetManager, String filePath) {
        this.assetManager = java.util.Objects.requireNonNull(assetManager, "AssetManager is required.");
        this.filePath = java.util.Objects.requireNonNull(filePath, "File path is required.");
        loadBorrowings();
    }
    public final void loadBorrowings() {
        borrowings.clear();
        for (String line : FileManager.readLines(filePath)) {
            try {
                String[] p = line.split("\\|", -1);
                if (p.length != 8) continue;
                borrowings.add(new Borrowing(p[0], p[1], p[2], parseDate(p[3]), parseDate(p[4]),
                        parseDate(p[5]), parseDate(p[6]), BorrowingStatus.valueOf(p[7])));
            } catch (RuntimeException ex) {
                System.err.println("Skipped invalid borrowing row: " + ex.getMessage());
            }
        }
    }
    private LocalDate parseDate(String value) {
        return value.equals("NULL") || value.isBlank() ? null : LocalDate.parse(value);
    }
    public void saveBorrowings() {
        ArrayList<String> rows = new ArrayList<>();
        for (Borrowing b : borrowings) rows.add(b.toFileString());
        FileManager.writeLines(filePath, rows);
    }
    public Borrowing createRequest(String studentId, String assetId, LocalDate dueDate) {
        if (studentId == null || studentId.isBlank()) throw new IllegalArgumentException("Student ID is required.");
        if (dueDate == null) throw new IllegalArgumentException("A due date is required.");
        Asset asset = assetManager.findAssetById(assetId);
        if (asset == null) throw new IllegalArgumentException("Asset was not found.");
        if (asset.getStatus() != AssetStatus.AVAILABLE) throw new IllegalArgumentException("Asset is not available.");
        long active = getBorrowingsByStudent(studentId).stream()
                .filter(b -> b.getStatus() == BorrowingStatus.PENDING || b.getStatus() == BorrowingStatus.BORROWED).count();
        if (active >= MAX_ACTIVE_BORROWINGS) throw new IllegalArgumentException("Maximum 3 active borrowings reached.");
        ArrayList<String> ids = new ArrayList<>();
        for (Borrowing b : borrowings) ids.add(b.getBorrowingId());
        Borrowing created = new Borrowing(IDGenerator.generateNextId("BRW", ids), studentId, assetId,
                LocalDate.now(), null, dueDate, null, BorrowingStatus.PENDING);
        borrowings.add(created);
        saveBorrowings();
        return created;
    }
    public boolean approveRequest(String id) {
        Borrowing b = findBorrowingById(id);
        if (b == null || b.getStatus() != BorrowingStatus.PENDING) return false;
        Asset asset = assetManager.findAssetById(b.getAssetId());
        if (asset == null || asset.getStatus() != AssetStatus.AVAILABLE) return false;
        if (!assetManager.updateAssetStatus(b.getAssetId(), AssetStatus.BORROWED)) return false;
        b.setBorrowDate(LocalDate.now());
        b.setStatus(BorrowingStatus.BORROWED);
        saveBorrowings();
        return true;
    }
    public boolean rejectRequest(String id) {
        Borrowing b = findBorrowingById(id);
        if (b == null || b.getStatus() != BorrowingStatus.PENDING) return false;
        b.setStatus(BorrowingStatus.REJECTED);
        saveBorrowings();
        return true;
    }
    public Borrowing findBorrowingById(String id) {
        if (id == null) return null;
        for (Borrowing b : borrowings) if (b.getBorrowingId().equalsIgnoreCase(id)) return b;
        return null;
    }
    public ArrayList<Borrowing> getBorrowingsByStudent(String id) {
        ArrayList<Borrowing> result = new ArrayList<>();
        for (Borrowing b : borrowings) if (b.getStudentId().equalsIgnoreCase(id)) result.add(b);
        return result;
    }
    public ArrayList<Borrowing> getPendingRequests() {
        ArrayList<Borrowing> result = new ArrayList<>();
        for (Borrowing b : borrowings) if (b.getStatus() == BorrowingStatus.PENDING) result.add(b);
        return result;
    }
    public ArrayList<Borrowing> getOverdueBorrowings() {
        ArrayList<Borrowing> result = new ArrayList<>();
        for (Borrowing b : borrowings) if (b.isOverdue()) result.add(b);
        return result;
    }
    public ArrayList<Borrowing> getAllBorrowings() { return new ArrayList<>(borrowings); }
    public ArrayList<Borrowing> getActiveBorrowings() {
        ArrayList<Borrowing> result = new ArrayList<>();
        for (Borrowing b : borrowings) if (b.getStatus() == BorrowingStatus.BORROWED) result.add(b);
        return result;
    }
}
