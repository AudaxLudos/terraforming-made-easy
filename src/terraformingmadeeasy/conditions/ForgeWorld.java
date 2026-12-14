package terraformingmadeeasy.conditions;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.impl.campaign.econ.BaseMarketConditionPlugin;
import com.fs.starfarer.api.impl.campaign.ids.Industries;
import com.fs.starfarer.api.impl.campaign.ids.Stats;
import com.fs.starfarer.api.ui.TooltipMakerAPI;
import com.fs.starfarer.api.util.Misc;
import terraformingmadeeasy.Utils;

public class ForgeWorld extends BaseMarketConditionPlugin {
    public static final float FLEET_QUALITY_MOD = 0.50f;
    public static final float CUSTOM_PRODUCTION_MULT = 0.50f;
    public static final int MAX_INDUSTRIES_BONUS = 1;
    public static final int SUPPLY_BONUS = 1;
    // Industries that get the supply bonus. AoTD: VoK ids that replace or upgrade the vanilla ones;
    // ids the market does not have (e.g. AoTD not installed) are skipped
    public static final String[] INDUSTRY_IDS = {
            // Vanilla
            Industries.ORBITALWORKS, Industries.MINING, Industries.REFINING, Industries.FUELPROD,
            // AoTD heavy industry
            "triheavy", "hegeheavy", "aotd_macro_industrial_complex", "nidavelir_complex",
            // AoTD mining
            "aotd_extractive_operation", "aotd_plasma_harvester", "aotd_mining_megaplex", "pluto_station",
            // AoTD refining
            "aotd_smelting", "aotd_crystalizator", "aotd_enrichment_facility",
            // AoTD fuel production
            "aotd_fuel_refinery",
    };

    @Override
    public void apply(String id) {
        this.market.getStats().getDynamic().getMod(Stats.PRODUCTION_QUALITY_MOD).modifyFlat(id, FLEET_QUALITY_MOD, "Forge World");
        Global.getSector().getPlayerStats().getDynamic().getMod(Stats.CUSTOM_PRODUCTION_MOD).modifyMult(id, 1f + CUSTOM_PRODUCTION_MULT, "Forge World (" + this.market.getName() + ")");
        this.market.getStats().getDynamic().getMod(Stats.MAX_INDUSTRIES).modifyFlat(id, MAX_INDUSTRIES_BONUS, "Forge World");
        Utils.modifySupplyBonus(this.market, id, INDUSTRY_IDS, SUPPLY_BONUS, "Forge World");
    }

    @Override
    public void unapply(String id) {
        this.market.getStats().getDynamic().getMod(Stats.PRODUCTION_QUALITY_MOD).unmodify(id);
        Global.getSector().getPlayerStats().getDynamic().getMod(Stats.CUSTOM_PRODUCTION_MOD).unmodify(id);
        this.market.getStats().getDynamic().getMod(Stats.MAX_INDUSTRIES).unmodify(id);
        Utils.unmodifySupplyBonus(this.market, id, INDUSTRY_IDS);
    }

    @Override
    protected void createTooltipAfterDescription(TooltipMakerAPI tooltip, boolean expanded) {
        tooltip.addPara("%s ship quality", 10f, Misc.getHighlightColor(), "+" + Math.round(FLEET_QUALITY_MOD * 100f) + "%");
        tooltip.addPara("%s maximum value of custom ship and weapon production per month", 10f, Misc.getHighlightColor(), "+" + Math.round(CUSTOM_PRODUCTION_MULT * 100f) + "%");
        tooltip.addPara("%s maximum number of industries", 10f, Misc.getHighlightColor(), "+" + MAX_INDUSTRIES_BONUS);
        tooltip.addPara("%s production to orbital works, refining, mining and fuel production. Applies to all similar structures", 10f, Misc.getHighlightColor(), "+" + SUPPLY_BONUS);
    }
}
