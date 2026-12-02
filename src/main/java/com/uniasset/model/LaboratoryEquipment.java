package com.uniasset.model;

import java.time.LocalDate;

/** Laboratory equipment such as microscopes and oscilloscopes. */
public class LaboratoryEquipment extends Asset {

    private String labLocation;
    private LocalDate calibrationDate;

    public LaboratoryEquipment(String id, String name, AssetStatus status, String condition,
                               String labLocation, LocalDate calibrationDate) {
        super(id, name, "LAB", status, condition);
        this.labLocation = labLocation;
        this.calibrationDate = calibrationDate;
    }

    public String getLabLocation()          { return labLocation; }
    public LocalDate getCalibrationDate()   { return calibrationDate; }
    public void setLabLocation(String labLocation)              { this.labLocation = labLocation; }
    public void setCalibrationDate(LocalDate calibrationDate)   { this.calibrationDate = calibrationDate; }

    @Override
    public String getAssetDetails() {
        return "[LAB] Room: " + labLocation + " | Calibrated: " + calibrationDate;
    }

    /** LAB|assetId|name|status|condition|labLocation|calibrationDate */
    @Override
    public String toFileString() {
        return "LAB|" + super.toFileString() + "|" + labLocation + "|" + calibrationDate;
    }
}
