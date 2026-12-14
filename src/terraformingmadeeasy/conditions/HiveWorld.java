package terraformingmadeeasy.conditions;

import com.fs.starfarer.api.campaign.econ.Industry;
import com.fs.starfarer.api.campaign.econ.MarketAPI;
import com.fs.starfarer.api.campaign.econ.MarketImmigrationModifier;
import com.fs.starfarer.api.impl.campaign.econ.BaseMarketConditionPlugin;
import com.fs.starfarer.api.impl.campaign.ids.Stats;
import com.fs.starfarer.api.impl.campaign.population.PopulationComposition;
import com.fs.starfarer.api.ui.TooltipMakerAPI;
import com.fs.starfarer.api.util.Misc;
import terraformingmadeeasy.TMEIds;
import terraformingmadeeasy.Utils;

public class HiveWorld extends BaseMarketConditionPlugin implements MarketImmigrationModifier {
    public static final int MAX_MARKET_SIZE_MOD = 1;
    public static final float IMMIGRATION_MOD = 10f;
    public static final int SUPPLY_MOD = 1;

    @Override
    public void apply(String id) {
        for (MarketAPI otherMarket : Misc.getMarketsInLocation(this.market.getContainingLocation(), this.market.getFactionId())) {
            if (!hasHiveWorldModifier(otherMarket)) {
                otherMarket.addTransientImmigrationModifier(this);
            }
        }

        this.market.getStats().getDynamic().getMod(Stats.MAX_MARKET_SIZE).modifyFlat(id, MAX_MARKET_SIZE_MOD);
        for (Industry industry : this.market.getIndustries()) {
            industry.getSupplyBonusFromOther().modifyFlat(id, SUPPLY_MOD, "Hive World");
        }
    }

    protected boolean hasHiveWorldModifier(MarketAPI market) {
        for (MarketImmigrationModifier modifier : market.getTransientImmigrationModifiers()) {
            if (modifier instanceof HiveWorld) {
                return true;
            }
        }
        return false;
    }

    @Override
    public void unapply(String id) {
        // Only remove this plugin's own modifier; another hive world re-adds its own on its next apply
        for (MarketAPI otherMarket : Misc.getMarketsInLocation(this.market.getContainingLocation(), this.market.getFactionId())) {
            otherMarket.removeTransientImmigrationModifier(this);
        }

        this.market.getStats().getDynamic().getMod(Stats.MAX_MARKET_SIZE).unmodify(id);
        for (Industry industry : this.market.getIndustries()) {
            industry.getSupplyBonusFromOther().unmodify(id);
        }
    }

    @Override
    protected void createTooltipAfterDescription(TooltipMakerAPI tooltip, boolean expanded) {
        tooltip.addPara("%s immigration bonus to all markets in the system, based on the largest market size with hive world", 10f, Misc.getHighlightColor(), "+" + Math.round(getImmigrationBonus(getLargestHiveWorld())));
        tooltip.addPara("%s max market size, this market can reach up to a colony size of %s", 10f, Misc.getHighlightColor(), "+" + MAX_MARKET_SIZE_MOD, "" + getMaxMarketSize(this.market));
        tooltip.addPara("%s production to all production industries", 10f, Misc.getHighlightColor(), "+" + SUPPLY_MOD);
    }

    @Override
    public void modifyIncoming(MarketAPI market, PopulationComposition incoming) {
        MarketAPI largestHiveWorld = getLargestHiveWorld();
        float bonus = getImmigrationBonus(largestHiveWorld);
        if (bonus > 0) {
            incoming.add(market.getFactionId(), bonus);
            String source = market == largestHiveWorld ? "Hive world" : "Nearby hive world";
            incoming.getWeight().modifyFlat(getModId(), bonus, source);
        }
    }

    protected float getImmigrationBonus(MarketAPI largestHiveWorld) {
        float size = largestHiveWorld != null ? largestHiveWorld.getSize() : 3f;
        return IMMIGRATION_MOD * size;
    }

    protected MarketAPI getLargestHiveWorld() {
        return Utils.getLargestMarketWithCondition(this.market.getContainingLocation(), this.market.getFactionId(), TMEIds.HIVE_WORLD);
    }

    protected int getMaxMarketSize(MarketAPI market) {
        int maxSize = 7;
        if (market != null) {
            maxSize = Misc.getMaxMarketSize(market);
        }
        return maxSize;
    }
}
