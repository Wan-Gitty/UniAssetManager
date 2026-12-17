package Manager;

import Model.Asset;
import Model.AssetStatus;

import java.util.ArrayList;
import java.util.List;

/** Small integration adapter for Member 3. Replace with the team's full AssetManager when merging. */
public class AssetManager {
    private final ArrayList<Asset> assets = new ArrayList<>();
    public void addAsset(Asset asset) { assets.add(asset); }
    public Asset findAssetById(String id) {
        if (id == null) return null;
        for (Asset asset : assets) if (asset.getAssetId().equalsIgnoreCase(id)) return asset;
        return null;
    }
    public boolean updateAssetStatus(String id, AssetStatus status) {
        Asset asset = findAssetById(id);
        if (asset == null) return false;
        asset.setStatus(status);
        return true;
    }
    public ArrayList<Asset> getAvailableAssets() {
        ArrayList<Asset> result = new ArrayList<>();
        for (Asset asset : assets) if (asset.getStatus() == AssetStatus.AVAILABLE) result.add(asset);
        return result;
    }
    public List<Asset> getAllAssets() { return List.copyOf(assets); }
}
