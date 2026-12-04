package com.uniasset.Model;

import java.time.LocalDate;

/** Represents one borrowing transaction. */
public class Borrowing {
    private final String borrowingId;
    private final String studentId;
    private final String assetId;
    private final LocalDate requestDate;
    private LocalDate borrowDate;
    private final LocalDate dueDate;
    private LocalDate returnDate;
    private BorrowingStatus status;

    public Borrowing(String borrowingId, String studentId, String assetId,
                     LocalDate requestDate, LocalDate borrowDate, LocalDate dueDate,
                     LocalDate returnDate, BorrowingStatus status) {
        this.borrowingId = required(borrowingId, "Borrowing ID");
        this.studentId = required(studentId, "Student ID");
        this.assetId = required(assetId, "Asset ID");
        this.requestDate = requestDate;
        this.borrowDate = borrowDate;
        this.dueDate = dueDate;
        this.returnDate = returnDate;
        this.status = java.util.Objects.requireNonNull(status, "Status is required.");
    }
    private static String required(String value, String label) {
        if (value == null || value.isBlank() || value.contains("|") || value.contains("\n"))
            throw new IllegalArgumentException(label + " is invalid.");
        return value;
    }
    public String getBorrowingId() { return borrowingId; }
    public String getStudentId() { return studentId; }
    public String getAssetId() { return assetId; }
    public LocalDate getRequestDate() { return requestDate; }
    public LocalDate getBorrowDate() { return borrowDate; }
    public LocalDate getDueDate() { return dueDate; }
    public LocalDate getReturnDate() { return returnDate; }
    public BorrowingStatus getStatus() { return status; }
    public void setBorrowDate(LocalDate date) { borrowDate = date; }
    public void setReturnDate(LocalDate date) { returnDate = date; }
    public void setStatus(BorrowingStatus value) { status = java.util.Objects.requireNonNull(value); }
    public boolean isOverdue() {
        return status == BorrowingStatus.BORROWED && dueDate != null && LocalDate.now().isAfter(dueDate);
    }
    private static String date(LocalDate value) { return value == null ? "NULL" : value.toString(); }
    public String toFileString() {
        return borrowingId + "|" + studentId + "|" + assetId + "|" + date(requestDate) + "|"
                + date(borrowDate) + "|" + date(dueDate) + "|" + date(returnDate) + "|" + status.name();
    }
    @Override public String toString() {
        return borrowingId + " | " + studentId + " | " + assetId + " | " + status;
    }
}
