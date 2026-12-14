package terraformingmadeeasy.conditions;

import com.fs.starfarer.api.campaign.econ.Industry;
import com.fs.starfarer.api.impl.campaign.econ.BaseMarketConditionPlugin;
import com.fs.starfarer.api.impl.campaign.ids.Industries;
import com.fs.starfarer.api.impl.campaign.ids.Stats;
import com.fs.starfarer.api.ui.TooltipMakerAPI;
import com.fs.starfarer.api.util.Misc;
import terraformingmadeeasy.Utils;

public class FortressWorld extends BaseMarketConditionPlugin {
    public static final float FLEET_SIZE_MULT = 0.50f;
    public static final float GROUND_DEFENSE_MULT = 0.50f;
    public static final int HEAVY_PATROL_BONUS = 1;
    public static final int SUPPLY_BONUS = 1;
    // Industries that get the supply bonus. AoTD: VoK ids that replace or upgrade the vanilla ones;
    // ids the market does not have (e.g. AoTD not installed) are skipped
    public static final String[] INDUSTRY_IDS = {
            // Vanilla
            Industries.POPULATION, Industries.ORBITALWORKS, Industries.HIGHCOMMAND, Industries.FUELPROD,
            // AoTD heavy industry
            "triheavy", "hegeheavy", "aotd_macro_industrial_complex", "nidavelir_complex",
            // AoTD fuel production
            "aotd_fuel_refinery",
    };

    @Override
    public void apply(String id) {
        this.market.getStats().getDynamic().getMod(Stats.COMBAT_FLEET_SIZE_MULT).modifyMult(id, 1f + FLEET_SIZE_MULT, "Fortress World");
        this.market.getStats().getDynamic().getMod(Stats.GROUND_DEFENSES_MOD).modifyMult(id, 1f + GROUND_DEFENSE_MULT, "Fortress World");
        Utils.modifySupplyBonus(this.market, id, INDUSTRY_IDS, SUPPLY_BONUS, "Fortress World");

        Industry highCommand = this.market.getIndustry(Industries.HIGHCOMMAND);
        if (highCommand != null) {
            if (highCommand.getSpec().hasTag(Industries.TAG_PATROL)) {
                this.market.getStats().getDynamic().getMod(Stats.PATROL_NUM_MEDIUM_MOD).modifyFlat(id, HEAVY_PATROL_BONUS);
            } else {
                this.market.getStats().getDynamic().getMod(Stats.PATROL_NUM_HEAVY_MOD).modifyFlat(id, HEAVY_PATROL_BONUS);
            }
        }
    }

    @Override
    public void unapply(String id) {
        this.market.getStats().getDynamic().getMod(Stats.COMBAT_FLEET_SIZE_MULT).unmodify(id);
        this.market.getStats().getDynamic().getMod(Stats.GROUND_DEFENSES_MOD).unmodify(id);
        this.market.getStats().getDynamic().getMod(Stats.PATROL_NUM_MEDIUM_MOD).unmodify(id);
        this.market.getStats().getDynamic().getMod(Stats.PATROL_NUM_HEAVY_MOD).unmodify(id);
        Utils.unmodifySupplyBonus(this.market, id, INDUSTRY_IDS);
    }

    @Override
    protected void createTooltipAfterDescription(TooltipMakerAPI tooltip, boolean expanded) {
        tooltip.addPara("%s fleet size", 10f, Misc.getHighlightColor(), "+" + Math.round(FLEET_SIZE_MULT * 100f) + "%");
        tooltip.addPara("%s ground defense", 10f, Misc.getHighlightColor(), "+" + Math.round(GROUND_DEFENSE_MULT * 100f) + "%");
        tooltip.addPara("%s number of heavy patrols", 10f, Misc.getHighlightColor(), "+" + HEAVY_PATROL_BONUS);
        tooltip.addPara("%s production to population & infrastructure, orbital works, high command, and fuel production. Applies to all similar structures", 10f, Misc.getHighlightColor(), "+" + SUPPLY_BONUS);
    }
}
