package io.github.odieusg.bottledwisdom.core;

import java.util.List;

public final class FeatureRegistry {
    private static final List<Feature> FEATURES = List.of(
            new Feature("xp_storage", "xp_storage")
    );

    private FeatureRegistry() {
    }

    public static List<Feature> all() {
        return FEATURES;
    }
}
