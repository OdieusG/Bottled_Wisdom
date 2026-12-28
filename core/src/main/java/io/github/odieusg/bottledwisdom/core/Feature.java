package io.github.odieusg.bottledwisdom.core;

import java.util.Objects;

public record Feature(String id, String configSection) {
    public Feature {
        Objects.requireNonNull(id, "id");
        Objects.requireNonNull(configSection, "configSection");
    }

    public String enabledKey() {
        return configSection + ".enabled";
    }
}
