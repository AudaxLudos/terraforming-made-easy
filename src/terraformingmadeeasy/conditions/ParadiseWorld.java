package terraformingmadeeasy.conditions;

import com.fs.starfarer.api.impl.campaign.econ.BaseMarketConditionPlugin;
import com.fs.starfarer.api.impl.campaign.ids.Industries;
import com.fs.starfarer.api.ui.TooltipMakerAPI;
import com.fs.starfarer.api.util.Misc;
import terraformingmadeeasy.Utils;

public class ParadiseWorld extends BaseMarketConditionPlugin {
    public static final float INCOME_MULT = 0.50f;
    public static final float ACCESSIBILITY_MOD = 0.50f;
    public static final int STABILITY_BONUS = 4;
    public static final int SUPPLY_BONUS = 1;
    // Industries that get the supply bonus. AoTD: VoK ids that replace or upgrade the vanilla ones;
    // ids the market does not have (e.g. AoTD not installed) are skipped
    public static final String[] INDUSTRY_IDS = {
            // Vanilla
            Industries.POPULATION, Industries.FARMING, Industries.AQUACULTURE, Industries.LIGHTINDUSTRY,
            // AoTD farming
            "aotd_monoculture_plots", "aotd_artisanal_farming", "aotd_subsidised_farming", "aotd_fishing_harbour",
            // AoTD light industry
            "aotd_light_production", "aotd_hightech_industry", "aotd_druglight", "aotd_commercial_manu",
    };

    @Override
    public void apply(String id) {
        this.market.getIncomeMult().modifyMult(id, 1f + INCOME_MULT, "Paradise World");
        this.market.getAccessibilityMod().modifyFlat(id, ACCESSIBILITY_MOD, "Paradise World");
        this.market.getStability().modifyFlat(id, STABILITY_BONUS, "Paradise World");
        Utils.modifySupplyBonus(this.market, id, INDUSTRY_IDS, SUPPLY_BONUS, "Paradise World");
    }

    @Override
    public void unapply(String id) {
        this.market.getStability().unmodify(id);
        this.market.getIncomeMult().unmodify(id);
        this.market.getAccessibilityMod().unmodify(id);
        Utils.unmodifySupplyBonus(this.market, id, INDUSTRY_IDS);
    }

    @Override
    protected void createTooltipAfterDescription(TooltipMakerAPI tooltip, boolean expanded) {
        tooltip.addPara("%s income", 10f, Misc.getHighlightColor(), "+" + Math.round(INCOME_MULT * 100f) + "%");
        tooltip.addPara("%s accessibility", 10f, Misc.getHighlightColor(), "+" + Math.round(ACCESSIBILITY_MOD * 100f) + "%");
        tooltip.addPara("%s stability", 10f, Misc.getHighlightColor(), "+" + STABILITY_BONUS);
        tooltip.addPara("%s production to population & infrastructure, farming, and light industry. Applies to all similar structures", 10f, Misc.getHighlightColor(), "+" + SUPPLY_BONUS);
    }
}
