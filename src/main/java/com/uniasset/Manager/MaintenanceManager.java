package com.uniasset.Manager;

import com.uniasset.Model.AssetStatus;
import com.uniasset.Model.Borrowing;
import com.uniasset.Model.BorrowingStatus;
import com.uniasset.Model.MaintenanceRequest;
import com.uniasset.Model.MaintenanceStatus;
import com.uniasset.Storage.FileManager;
import com.uniasset.Util.IDGenerator;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Objects;

public class MaintenanceManager {
    private final ArrayList<MaintenanceRequest> requests = new ArrayList<>();
    private final String filePath;
    private final AssetManager assetManager;
    private final BorrowingManager borrowingManager;

    public MaintenanceManager(AssetManager assetManager, BorrowingManager borrowingManager) {
        this(assetManager, borrowingManager, FileManager.MAINTENANCE_FILE);
    }

    public MaintenanceManager(AssetManager assetManager, BorrowingManager borrowingManager, String filePath) {
        this.assetManager = Objects.requireNonNull(assetManager, "AssetManager is required.");
        this.borrowingManager = Objects.requireNonNull(borrowingManager, "BorrowingManager is required.");
        this.filePath = Objects.requireNonNull(filePath, "File path is required.");
        loadRequests();
    }

    public  final void loadRequests() {
        requests.clear();
        for (String line : FileManager.readLines(filePath)) {
            try {
                requests.add(MaintenanceRequest.fromFileLine(line));
            } catch (RuntimeException ex) {
                System.err.println("Skipped invalid maintenance row: " + ex.getMessage());
            }
        }
    }

    public void saveRequests() {
        ArrayList<String> rows = new ArrayList<>();
        for (MaintenanceRequest req : requests) {
            rows.add(req.toFileLine());
        }
        FileManager.writeLines(filePath, rows);
    }

    public ArrayList<MaintenanceRequest> getAllRequests() {
        return new ArrayList<>(requests);
    }

    public ArrayList<Borrowing> getActiveBorrowings() {
        return borrowingManager.getActiveBorrowings();
    }

    public MaintenanceRequest findById(String requestId) {
        if (requestId == null) return null;
        for (MaintenanceRequest req : requests) {
            if (req.getRequestId().equalsIgnoreCase(requestId.trim())) {
                return req;
            }
        }
        return null;
    }

    public MaintenanceRequest processReturn(
            String borrowingId,
            String assetIdOverride,
            String reportedByOverride,
            boolean damaged,
            String issueDescription) {

        if (borrowingId == null || borrowingId.isBlank()) {
            throw new IllegalArgumentException("Borrowing ID is required.");
        }

        Borrowing borrowing = borrowingManager.findBorrowingById(borrowingId.trim());
        if (borrowing == null) {
            throw new IllegalArgumentException("Borrowing record not found.");
        }
        if (borrowing.getStatus() == BorrowingStatus.RETURNED) {
            throw new IllegalStateException("This borrowing has already been returned.");
        }

        String targetAssetId = (assetIdOverride != null && !assetIdOverride.isBlank())
                ? assetIdOverride.trim()
                : borrowing.getAssetId();

        String reporterId = (reportedByOverride != null && !reportedByOverride.isBlank())
                ? reportedByOverride.trim()
                : borrowing.getStudentId();

        borrowing.setReturnDate(LocalDate.now());
        borrowing.setStatus(BorrowingStatus.RETURNED);
        borrowingManager.saveBorrowings();

        if (!damaged) {
            assetManager.updateAssetStatus(targetAssetId, AssetStatus.AVAILABLE);
            return null;
        }

        String desc = (issueDescription == null || issueDescription.isBlank())
                ? "Reported damaged upon return"
                : issueDescription.trim();

        MaintenanceRequest ticket = createMaintenanceTicket(
                borrowing.getBorrowingId(),
                targetAssetId,
                reporterId,
                desc
        );

        assetManager.updateAssetStatus(targetAssetId, AssetStatus.MAINTENANCE);
        return ticket;
    }

    public MaintenanceRequest createMaintenanceTicket(
            String borrowingId,
            String assetId,
            String reportedByUserId,
            String issueDescription) {

        ArrayList<String> existingIds = new ArrayList<>();
        for (MaintenanceRequest req : requests) {
            existingIds.add(req.getRequestId());
        }

        String newId = IDGenerator.generateNextId("MNT", existingIds);

        MaintenanceRequest request = new MaintenanceRequest(
                newId,
                borrowingId,
                assetId,
                reportedByUserId,
                issueDescription,
                MaintenanceStatus.OPEN,
                LocalDate.now(),
                null,
                ""
        );

        requests.add(request);
        saveRequests();
        return request;
    }

    public boolean updateTicketStatus(String requestId, MaintenanceStatus newStatus, String resolutionNotes) {
        MaintenanceRequest req = findById(requestId);
        if (req == null || newStatus == null) {
            return false;
        }

        req.setStatus(newStatus);

        if (resolutionNotes != null && !resolutionNotes.isBlank()) {
            req.setResolutionNotes(resolutionNotes.trim());
        }

        if (newStatus == MaintenanceStatus.COMPLETED) {
            if (req.getDateResolved() == null) {
                req.setDateResolved(LocalDate.now());
            }
            assetManager.updateAssetStatus(req.getAssetId(), AssetStatus.AVAILABLE);
        } else if (newStatus == MaintenanceStatus.OPEN || newStatus == MaintenanceStatus.IN_PROGRESS) {
            assetManager.updateAssetStatus(req.getAssetId(), AssetStatus.MAINTENANCE);
        }

        saveRequests();
        return true;
    }
}