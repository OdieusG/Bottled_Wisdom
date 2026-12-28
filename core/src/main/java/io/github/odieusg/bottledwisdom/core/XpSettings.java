package io.github.odieusg.bottledwisdom.core;

import java.util.List;

/** Typed, read-through view of the [xp_storage] settings. Values change live on set/reload. */
public final class XpSettings {
    private static final String SECTION = "xp_storage.";
    private final ConfigManager config;

    public XpSettings(ConfigManager config) {
        this.config = config;
    }

    public boolean enabled() { return bool("enabled"); }
    public int maxPerBottle() { return integer("max_per_bottle"); }
    public int maxStoredPerBlock() { return integer("max_stored_per_block"); }
    public int orbPickupRange() { return integer("orb_pickup_range"); }
    public int orbCheckInterval() { return Math.max(1, integer("orb_check_interval")); }
    public boolean breakDropsOrbs() { return bool("break_drops_orbs"); }
    public int explosionKeepPercent() { return integer("explosion_keep_percent"); }
    public boolean furnacesStoreSmeltingXp() { return bool("furnaces_store_smelting_xp"); }
    public boolean containersSoakOrbs() { return bool("containers_soak_orbs"); }
    public boolean containerEntities() { return bool("container_entities"); }
    public String fillTrigger() { return string("fill_trigger"); }
    public boolean fillNeedsSneak() { return "sneak_right_click".equals(fillTrigger()); }
    public boolean fillNeedsPermission() { return "permission".equals(string("who_can_fill")); }
    public boolean respectLandClaims() { return bool("respect_land_claims"); }
    public String orbGoesTo() { return string("orb_goes_to"); }
    public boolean hopperChains() { return bool("hopper_chains"); }
    /** 0 means "all that fits". */
    public int hopperXpPerMove() { return integer("hopper_xp_per_move"); }
    public boolean dispensersFillBottles() { return bool("dispensers_fill_bottles"); }
    public boolean doubleChestSharedPool() { return bool("double_chest_shared_pool"); }
    public boolean actionBar() { return bool("action_bar"); }
    public boolean sneakLookPopup() { return bool("sneak_look_popup"); }
    public boolean anvilCombine() { return bool("anvil_combine"); }
    public int anvilCombineCost() { return integer("anvil_combine_cost"); }
    public boolean xpCommand() { return bool("xp_command"); }

    @SuppressWarnings("unchecked")
    public boolean isExcluded(String id) {
        return ((List<String>) config.get(SECTION + "exclude")).contains(id);
    }

    private boolean bool(String key) {
        return (Boolean) config.get(SECTION + key);
    }

    private int integer(String key) {
        long value = (Long) config.get(SECTION + key);
        return (int) Math.max(Integer.MIN_VALUE, Math.min(Integer.MAX_VALUE, value));
    }

    private String string(String key) {
        return (String) config.get(SECTION + key);
    }
}
