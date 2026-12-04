package com.uniasset.Model;

public class Asset {
    private final String assetId;
    private String name;
    private AssetStatus status;

    public Asset(String assetId, String name, AssetStatus status) {
        if (assetId == null || assetId.isBlank()) throw new IllegalArgumentException("Asset ID is required.");
        if (name == null || name.isBlank()) throw new IllegalArgumentException("Asset name is required.");
        this.assetId = assetId;
        this.name = name;
        this.status = status == null ? AssetStatus.AVAILABLE : status;
    }
    public String getAssetId() { return assetId; }
    public String getName() { return name; }
    public AssetStatus getStatus() { return status; }
    public void setStatus(AssetStatus status) { this.status = status; }
}
