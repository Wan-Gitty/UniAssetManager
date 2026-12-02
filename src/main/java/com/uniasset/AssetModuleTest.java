package com.uniasset;

import com.uniasset.manager.AssetManager;
import com.uniasset.model.*;

import java.time.LocalDate;
import java.util.List;

/** Standalone driver for Member 2 - run this without JavaFX or other modules. */
public class AssetModuleTest {

    public static void main(String[] args) {
        System.out.println("=== MEMBER 2: ASSET MODULE VERIFICATION ===");

        AssetManager manager = new AssetManager();
        // Make the test re-runnable
        manager.deleteAsset("AST001");
        manager.deleteAsset("AST002");

        manager.addAsset(new ITEquipment("AST001", "Dell Latitude 5420",
                AssetStatus.AVAILABLE, "Good", "Dell", "DL-8841"));
        manager.addAsset(new LaboratoryEquipment("AST002", "Digital Microscope",
                AssetStatus.AVAILABLE, "Good", "BioLab-2", LocalDate.of(2026, 9, 1)));

        // Reload from data/assets.txt to prove persistence works
        manager.loadAssets();

        // Runtime polymorphism
        for (Asset a : manager.getAllAssets()) {
            System.out.printf("%s │ %-20s │ %-11s │ %s%n",
                    a.getAssetId(), a.getName(), a.getStatus(), a.getAssetDetails());
        }

        // Overloaded search #1
        List<Asset> r1 = manager.searchAssets("Dell");
        System.out.println("Search(\"Dell\"): " + r1.size() + " match found -> "
                + (r1.isEmpty() ? "none" : r1.get(0).getAssetId()));

        // Overloaded search #2
        List<Asset> r2 = manager.searchAssets("", AssetStatus.AVAILABLE);
        System.out.println("Search(\"\", AVAILABLE): " + r2.size() + " available assets found.");

        // Cross-module helper
        manager.updateAssetStatus("AST001", AssetStatus.BORROWED);
        System.out.println("Updated AST001 status -> BORROWED (saved to data/assets.txt).");

        // Bonus
        System.out.println("Needing calibration: " + manager.getAssetsNeedingCalibration().size());
    }
}
