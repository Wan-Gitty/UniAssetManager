package com.uniasset.Manager;

import com.uniasset.Model.Asset;
import com.uniasset.Model.AssetStatus;
import com.uniasset.Util.IDGenerator;

import java.util.ArrayList;
import java.util.List;

public class AssetManager {
    private final ArrayList<Asset> assets = new ArrayList<>();

    public void addAsset(Asset asset) {
        if (asset != null) {
            assets.add(asset);
        }
    }

    public Asset findAssetById(String id) {
        if (id == null) return null;
        for (Asset asset : assets) {
            if (asset.getAssetId().equalsIgnoreCase(id.trim())) {
                return asset;
            }
        }
        return null;
    }

    public boolean updateAssetStatus(String id, AssetStatus status) {
        Asset asset = findAssetById(id);
        if (asset == null) return false;
        asset.setStatus(status);
        return true;
    }

    public boolean updateAsset(Asset updated) {
        if (updated == null || updated.getAssetId() == null) return false;
        for (int i = 0; i < assets.size(); i++) {
            if (assets.get(i).getAssetId().equalsIgnoreCase(updated.getAssetId())) {
                assets.set(i, updated);
                return true;
            }
        }
        return false;
    }

    public boolean deleteAsset(String id) {
        if (id == null) return false;
        return assets.removeIf(a -> a.getAssetId().equalsIgnoreCase(id.trim()));
    }

    public List<Asset> searchAssets(String query) {
        if (query == null || query.isBlank()) {
            return new ArrayList<>(assets);
        }
        String q = query.trim().toLowerCase();
        ArrayList<Asset> result = new ArrayList<>();
        for (Asset a : assets) {
            boolean matchesId = a.getAssetId() != null && a.getAssetId().toLowerCase().contains(q);
            boolean matchesName = a.getName() != null && a.getName().toLowerCase().contains(q);
            boolean matchesCat = a.getCategory() != null && a.getCategory().toLowerCase().contains(q);
            if (matchesId || matchesName || matchesCat) {
                result.add(a);
            }
        }
        return result;
    }

    public String generateNextId() {
        ArrayList<String> existingIds = new ArrayList<>();
        for (Asset a : assets) {
            existingIds.add(a.getAssetId());
        }
        return IDGenerator.generateNextId("AST", existingIds);
    }

    public ArrayList<Asset> getAvailableAssets() {
        ArrayList<Asset> result = new ArrayList<>();
        for (Asset asset : assets) {
            if (asset.getStatus() == AssetStatus.AVAILABLE) {
                result.add(asset);
            }
        }
        return result;
    }

    public List<Asset> getAllAssets() {
        return List.copyOf(assets);
    }
}