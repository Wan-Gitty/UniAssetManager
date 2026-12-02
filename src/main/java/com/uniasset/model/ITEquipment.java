package com.uniasset.model;

/** IT equipment such as laptops, projectors, tablets. */
public class ITEquipment extends Asset {

    private String brand;
    private String serialNumber;

    public ITEquipment(String id, String name, AssetStatus status, String condition,
                       String brand, String serialNumber) {
        super(id, name, "IT", status, condition);
        this.brand = brand;
        this.serialNumber = serialNumber;
    }

    public String getBrand()        { return brand; }
    public String getSerialNumber() { return serialNumber; }
    public void setBrand(String brand)               { this.brand = brand; }
    public void setSerialNumber(String serialNumber) { this.serialNumber = serialNumber; }

    @Override
    public String getAssetDetails() {
        return "[IT] Brand: " + brand + " | S/N: " + serialNumber;
    }

    /** IT|assetId|name|status|condition|brand|serialNumber */
    @Override
    public String toFileString() {
        return "IT|" + super.toFileString() + "|" + brand + "|" + serialNumber;
    }
}
