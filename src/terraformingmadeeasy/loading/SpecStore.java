package terraformingmadeeasy.loading;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.campaign.CustomEntitySpecAPI;
import com.fs.starfarer.api.campaign.PlanetSpecAPI;
import com.fs.starfarer.api.characters.MarketConditionSpecAPI;
import com.fs.starfarer.api.impl.campaign.procgen.PlanetGenDataSpec;
import org.json.JSONArray;
import org.json.JSONObject;
import terraformingmadeeasy.TMEIds;
import terraformingmadeeasy.loading.specs.MegastructureProjectSpec;
import terraformingmadeeasy.loading.specs.TerraformingProjectSpec;

import java.util.Objects;

public class SpecStore {
    public static void loadTerraformingProjectSpecs() {
        try {
            JSONArray jsonArray = Global.getSettings().getMergedSpreadsheetDataForMod("id", "data/campaign/terraformingmadeeasy/terraforming_projects.csv", TMEIds.MOD_ID);
            for (int i = 0; i < jsonArray.length(); i++) {
                JSONObject rowData = jsonArray.getJSONObject(i);
                TerraformingProjectSpec spec = new TerraformingProjectSpec();
                if (rowData.getString("id").isEmpty() || rowData.getString("id").contains("#")) {
                    continue;
                }
                if (rowData.getString("structureId").isEmpty() || rowData.getString("structureId").contains("#")) {
                    continue;
                }
                if (rowData.getString("conditionId").isEmpty() || rowData.getString("conditionId").contains("#")) {
                    continue;
                }
                spec.setId(rowData.getString("id"));
                spec.setStructureId(rowData.getString("structureId"));
                spec.setConditionId(rowData.getString("conditionId"));
                spec.setPlanetSpecOverride(rowData.optString("planetSpecOverride"));
                MarketConditionSpecAPI condSpec = spec.getConditionSpec();
                if (condSpec == null) {
                    continue;
                }
                spec.setName(condSpec.getName());
                spec.setIcon(condSpec.getIcon());

                spec.setUnlocked(rowData.optBoolean("unlocked"));
                spec.setChangeGasGiants(rowData.optBoolean("changeGasGiants"));

                spec.setCost((float) rowData.optDouble("cost", 1f));
                spec.setBuildTime((float) rowData.optDouble("buildTime", 1f));

                spec.setLikedConditions(rowData.optString("likedConditions"));
                spec.setHatedConditions(rowData.optString("hatedConditions"));
                spec.setLikedIndustries(rowData.optString("likedIndustries"));
                spec.setHatedIndustries(rowData.optString("hatedIndustries"));

                Global.getSettings().putSpec(TerraformingProjectSpec.class, spec.getId(), spec);
            }
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public static void loadPlanetaryHologramProjectSpecs() {
        try {
            for (PlanetGenDataSpec planetGenSpec : Global.getSettings().getAllSpecs(PlanetGenDataSpec.class)) {
                for (PlanetSpecAPI planetSpec : Global.getSettings().getAllPlanetSpecs()) {
                    if (!Objects.equals(planetGenSpec.getId(), planetSpec.getPlanetType())) {
                        continue;
                    }
                    TerraformingProjectSpec spec = new TerraformingProjectSpec();

                    spec.setId("tme_planetary_hologram_" + planetGenSpec.getId());
                    spec.setStructureId(TMEIds.PLANETARY_HOLOGRAM);
                    spec.setConditionId(null);
                    spec.setPlanetSpecOverride(planetGenSpec.getId());
                    spec.setName(planetSpec.getName());
                    spec.setIcon(planetSpec.getTexture());

                    spec.setUnlocked(true);
                    spec.setChangeGasGiants(true);

                    spec.setCost(100000f);
                    spec.setBuildTime(30f);

                    spec.setLikedConditions("");
                    spec.setHatedConditions("");
                    spec.setLikedIndustries("");
                    spec.setHatedIndustries("");

                    Global.getSettings().putSpec(TerraformingProjectSpec.class, spec.getId(), spec);
                }
            }
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public static void loadMegastructureProjectSpecs() {
        try {
            JSONArray jsonArray = Global.getSettings().getMergedSpreadsheetDataForMod("id", "data/campaign/terraformingmadeeasy/megastructure_projects.csv", TMEIds.MOD_ID);
            for (int i = 0; i < jsonArray.length(); i++) {
                JSONObject rowData = jsonArray.getJSONObject(i);
                MegastructureProjectSpec spec = new MegastructureProjectSpec();
                if (rowData.getString("id").isEmpty() || rowData.getString("id").contains("#")) {
                    continue;
                }
                if (rowData.getString("customEntityId").isEmpty() || rowData.getString("customEntityId").contains("#")) {
                    continue;
                }
                spec.setId(rowData.getString("id"));
                spec.setCustomEntityId(rowData.getString("customEntityId"));
                CustomEntitySpecAPI entitySpec = spec.getCustomEntitySpec();
                if (entitySpec == null) {
                    continue;
                }
                spec.setName(entitySpec.getDefaultName());
                spec.setIcon(entitySpec.getInteractionImage());

                spec.setUnlocked(rowData.optBoolean("unlocked"));

                spec.setCost((float) rowData.optDouble("cost", 1f));
                spec.setBuildTime((float) rowData.optDouble("buildTime", 1f));
                spec.setBuildLimit((float) rowData.optDouble("buildLimit", 1f));

                Global.getSettings().putSpec(MegastructureProjectSpec.class, spec.getId(), spec);
            }
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
