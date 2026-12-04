package com.uniasset.Model;

import java.time.LocalDate;
import java.util.Objects;

public class MaintenanceRequest
{
    private final String requestId;
    private final String borrowingId;
    private final String assetId;
    private final String reportedByUserId;
    private String issueDescription;
    private MaintenanceStatus status;
    private final LocalDate dateReported;
    private LocalDate dateResolved;
    private String resolutionNotes;

    public MaintenanceRequest
            (
                    String requestId,
                    String borrowingId,
                    String assetId,
                    String reportedByUserId,
                    String issueDescription,
                    MaintenanceStatus status,
                    LocalDate dateReported,
                    LocalDate dateResolved,
                    String resolutionNotes)
    {
        this.requestId = required(requestId, "Request ID");
        this.borrowingId = safe(borrowingId);
        this.assetId = required(assetId, "Asset ID");
        this.reportedByUserId = safe(reportedByUserId);
        this.issueDescription = required(issueDescription, "Issue description");
        this.status = Objects.requireNonNull(status, "Maintenance status is required.");
        this.dateReported = dateReported != null ? dateReported : LocalDate.now();
        this.dateResolved = dateResolved;
        this.resolutionNotes = safe(resolutionNotes);
    }

    public static MaintenanceRequest fromFileLine(String line)
    {
        String[] p = line.split("\\|", -1);
        if (p.length != 9)
        {
            throw new IllegalArgumentException("Expected 9 columns, got " + p.length);
        }

        return new MaintenanceRequest(
                p[0].trim(),
                p[1].trim(),
                p[2].trim(),
                p[3].trim(),
                p[4].trim(),
                MaintenanceStatus.valueOf(p[5].trim()),
                parseDate(p[6]),
                parseDate(p[7]),
                p[8].trim()
        );
    }

    public String toFileLine()
    {
        return String.join("|",
                requestId,
                borrowingId,
                assetId,
                reportedByUserId,
                sanitize(issueDescription),
                status.name(),
                formatDate(dateReported),
                formatDate(dateResolved),
                sanitize(resolutionNotes)
        );
    }

    private static LocalDate parseDate(String value)
    {
        if (value == null) return null;
        String trimmed = value.trim();
        return (trimmed.isEmpty() || trimmed.equalsIgnoreCase("NULL")) ? null : LocalDate.parse(trimmed);
    }

    private static String formatDate(LocalDate date)
    {
        return date == null ? "NULL" : date.toString();
    }

    private static String required(String value, String label)
    {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(label + " is required.");
        }
        return sanitize(value);
    }

    private static String safe(String value)
    {
        return value == null ? "" : sanitize(value);
    }

    private static String sanitize(String value)
    {
        return value.replace("|", "/").replace("\n", " ").replace("\r", " ").trim();
    }

    public String getRequestId()
    {
        return requestId;
    }

    public String getBorrowingId()
    {
        return borrowingId;
    }

    public String getAssetId()
    {
        return assetId;
    }

    public String getReportedByUserId()
    {
        return reportedByUserId;
    }

    public String getIssueDescription()
    {
        return issueDescription;
    }

    public void setIssueDescription(String issueDescription)
    {
        this.issueDescription = required(issueDescription, "Issue description");
    }

    public MaintenanceStatus getStatus()
    {
        return status;
    }

    public void setStatus(MaintenanceStatus status)
    {
        this.status = Objects.requireNonNull(status, "Maintenance status is required.");
    }

    public LocalDate getDateReported()
    {
        return dateReported;
    }

    public LocalDate getDateResolved()
    {
        return dateResolved;
    }

    public void setDateResolved(LocalDate dateResolved)
    {
        this.dateResolved = dateResolved;
    }

    public String getResolutionNotes()
    {
        return resolutionNotes;
    }

    public void setResolutionNotes(String resolutionNotes)
    {
        this.resolutionNotes = safe(resolutionNotes);
    }
}
