package com.uniasset.manager;

import com.uniasset.model.Asset;
import com.uniasset.model.AssetStatus;
import com.uniasset.model.ITEquipment;
import com.uniasset.model.LaboratoryEquipment;
import com.uniasset.storage.FileManager;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Manages all assets: CRUD, persistence, searching.
 * Member 2 - OOP focus: Method Overloading (searchAssets).
 */
public class AssetManager {

    private static final String FILE_PATH = "data/assets.txt";
    private final ArrayList<Asset> assets = new ArrayList<>();

    public AssetManager() {
        loadAssets();
    }

    // ================= Load & Save =================

    public void loadAssets() {
        assets.clear();
        List<String> lines = FileManager.readLines(FILE_PATH);
        if (lines == null) return;

        for (String line : lines) {
            if (line == null || line.isBlank()) continue;
            try {
                String[] p = line.split("\\|");
                // p[0]=type p[1]=id p[2]=name p[3]=status p[4]=condition p[5],p[6]=extra
                AssetStatus status = AssetStatus.valueOf(p[3].trim());
                if (p[0].equals("IT")) {
                    assets.add(new ITEquipment(p[1], p[2], status, p[4], p[5], p[6]));
                } else if (p[0].equals("LAB")) {
                    assets.add(new LaboratoryEquipment(p[1], p[2], status, p[4],
                            p[5], LocalDate.parse(p[6])));
                }
            } catch (Exception e) {
                System.err.println("Skipping bad asset line: " + line);
            }
        }
    }

    public void saveAssets() {
        List<String> lines = new ArrayList<>();
        for (Asset a : assets) {
            lines.add(a.toFileString());   // runtime polymorphism
        }
        FileManager.writeLines(FILE_PATH, lines);
    }

    // ================= CRUD =================

    /** @return false if an asset with the same ID already exists. */
    public boolean addAsset(Asset asset) {
        if (findAssetById(asset.getAssetId()) != null) return false;
        assets.add(asset);
        saveAssets();
        return true;
    }

    /** Replaces the stored asset that has the same ID. */
    public boolean updateAsset(Asset updated) {
        for (int i = 0; i < assets.size(); i++) {
            if (assets.get(i).getAssetId().equals(updated.getAssetId())) {
                assets.set(i, updated);
                saveAssets();
                return true;
            }
        }
        return false;
    }

    public boolean deleteAsset(String id) {
        Asset a = findAssetById(id);
        if (a == null) return false;
        assets.remove(a);
        saveAssets();
        return true;
    }

    public Asset findAssetById(String id) {
        for (Asset a : assets) {
            if (a.getAssetId().equalsIgnoreCase(id)) return a;
        }
        return null;
    }

    public ArrayList<Asset> getAllAssets() {
        return new ArrayList<>(assets);
    }

    public ArrayList<Asset> getAvailableAssets() {
        ArrayList<Asset> result = new ArrayList<>();
        for (Asset a : assets) {
            if (a.getStatus() == AssetStatus.AVAILABLE) result.add(a);
        }
        return result;
    }

    // ================= Cross-module helpers (Members 3 & 4) =================

    public boolean updateAssetStatus(String id, AssetStatus newStatus) {
        Asset a = findAssetById(id);
        if (a == null) return false;
        a.setStatus(newStatus);
        saveAssets();
        return true;
    }

    public boolean updateAssetCondition(String id, String newCondition) {
        Asset a = findAssetById(id);
        if (a == null) return false;
        a.setCondition(newCondition);
        saveAssets();
        return true;
    }

    /** Next free ID in the form AST001, AST002, ... */
    public String generateNextId() {
        int max = 0;
        for (Asset a : assets) {
            try {
                max = Math.max(max, Integer.parseInt(a.getAssetId().replaceAll("\\D", "")));
            } catch (NumberFormatException ignored) { }
        }
        return String.format("AST%03d", max + 1);
    }

    // ================= Method Overloading: searchAssets =================

    /** Matches assetId, name or category (case-insensitive). Empty keyword = all. */
    public ArrayList<Asset> searchAssets(String keyword) {
        ArrayList<Asset> result = new ArrayList<>();
        String k = (keyword == null) ? "" : keyword.trim().toLowerCase();
        for (Asset a : assets) {
            if (a.getAssetId().toLowerCase().contains(k)
                    || a.getName().toLowerCase().contains(k)
                    || a.getCategory().toLowerCase().contains(k)) {
                result.add(a);
            }
        }
        return result;
    }

    /** Overload: same keyword match AND status filter (null status = no filter). */
    public ArrayList<Asset> searchAssets(String keyword, AssetStatus statusFilter) {
        ArrayList<Asset> result = new ArrayList<>();
        for (Asset a : searchAssets(keyword)) {
            if (statusFilter == null || a.getStatus() == statusFilter) result.add(a);
        }
        return result;
    }

    // ================= Bonus =================

    /** Lab devices whose calibration date is more than 1 year old. */
    public ArrayList<LaboratoryEquipment> getAssetsNeedingCalibration() {
        ArrayList<LaboratoryEquipment> result = new ArrayList<>();
        LocalDate cutoff = LocalDate.now().minusYears(1);
        for (Asset a : assets) {
            if (a instanceof LaboratoryEquipment) {
                LaboratoryEquipment lab = (LaboratoryEquipment) a;
                if (lab.getCalibrationDate() != null && lab.getCalibrationDate().isBefore(cutoff)) {
                    result.add(lab);
                }
            }
        }
        return result;
    }
}
