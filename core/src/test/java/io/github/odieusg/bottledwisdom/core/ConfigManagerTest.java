package io.github.odieusg.bottledwisdom.core;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ConfigManagerTest {
    @TempDir
    Path temporaryDirectory;

    @Test
    void writesAllDefaultsWithCommentsToANewFile() throws Exception {
        Path file = temporaryDirectory.resolve("config.toml");
        ConfigManager config = new ConfigManager(file);

        config.loadOrCreate();

        String contents = Files.readString(file);
        assertTrue(contents.startsWith("[xp_storage]\n"));
        assertTrue(contents.contains("# Enable the XP storage feature.\nenabled = true"));
        assertTrue(contents.contains("# Maximum XP stored in one bottle.\nmax_per_bottle = 100"));
        assertTrue(contents.contains("# Block or entity ids excluded from XP storage.\nexclude = []"));
        assertEquals(24, ConfigManager.keys().size());
        assertEquals(24, contents.lines().filter(line -> line.startsWith("# ")).count());
    }

    @Test
    void loadsAFileSavedWithAUtf8Bom() throws Exception {
        Path file = temporaryDirectory.resolve("config.toml");
        Files.writeString(file, "\uFEFF[xp_storage]\nmax_per_bottle = 42\n");
        ConfigManager config = new ConfigManager(file);

        assertEquals(null, config.loadOrCreate());

        assertEquals(42L, config.get("xp_storage.max_per_bottle"));
        assertEquals(null, config.loadError());
    }

    @Test
    void invalidFileAtStartupUsesDefaultsLeavesFileAndRefusesSet() throws Exception {
        Path file = temporaryDirectory.resolve("config.toml");
        String broken = "[xp_storage]\nmax_per_bottle = = 7\n";
        Files.writeString(file, broken);
        ConfigManager config = new ConfigManager(file);

        String error = config.loadOrCreate();

        assertTrue(error != null && !error.isBlank());
        assertEquals(100L, config.get("xp_storage.max_per_bottle"));
        assertEquals(broken, Files.readString(file));
        assertThrows(ConfigException.class, () -> config.set("xp_storage.max_per_bottle", "50"));
        assertEquals(broken, Files.readString(file));
    }

    @Test
    void fixingTheFileAndReloadingClearsTheErrorAndAllowsSet() throws Exception {
        Path file = temporaryDirectory.resolve("config.toml");
        Files.writeString(file, "[xp_storage]\nexplosion_keep_percent = 300\n");
        ConfigManager config = new ConfigManager(file);
        assertTrue(config.loadOrCreate() != null);

        Files.writeString(file, "[xp_storage]\nexplosion_keep_percent = 30\n");
        config.reload();

        assertEquals(null, config.loadError());
        assertEquals(30L, config.get("xp_storage.explosion_keep_percent"));
        config.set("xp_storage.max_per_bottle", "50");
        assertEquals(50L, config.get("xp_storage.max_per_bottle"));
    }

    @Test
    void addsMissingKeysAndKeepsExistingValues() throws Exception {
        Path file = temporaryDirectory.resolve("config.toml");
        Files.writeString(file, "[xp_storage]\nmax_per_bottle = 42\n");
        ConfigManager config = new ConfigManager(file);

        config.loadOrCreate();

        assertEquals(42L, config.get("xp_storage.max_per_bottle"));
        assertEquals(500L, config.get("xp_storage.max_stored_per_block"));
        assertTrue(Files.readString(file).contains("max_stored_per_block = 500"));
        assertEquals(24, Files.readString(file).lines().filter(line -> line.startsWith("# ")).count());
    }

    @ParameterizedTest
    @MethodSource("invalidSetValues")
    void rejectsEveryInvalidValueWithoutChangingTheCurrentValue(String key, String value) throws Exception {
        Path file = temporaryDirectory.resolve("config.toml");
        ConfigManager config = new ConfigManager(file);
        config.loadOrCreate();
        Object original = config.get(key);
        String originalFile = Files.readString(file);

        assertThrows(ConfigException.class, () -> config.set(key, value));

        assertEquals(original, config.get(key));
        assertEquals(originalFile, Files.readString(file));
    }

    @Test
    void rejectsInvalidReloadWithoutApplyingAnyValues() throws Exception {
        Path file = temporaryDirectory.resolve("config.toml");
        ConfigManager config = new ConfigManager(file);
        config.loadOrCreate();
        config.set("xp_storage.max_per_bottle", "75");
        Files.writeString(file, "[xp_storage]\nmax_per_bottle = 101\n");

        assertThrows(ConfigException.class, config::reload);

        assertEquals(75L, config.get("xp_storage.max_per_bottle"));
    }

    @Test
    void rejectsWrongSectionTypeWithoutReplacingTheFileOrCurrentValues() throws Exception {
        Path file = temporaryDirectory.resolve("config.toml");
        ConfigManager config = new ConfigManager(file);
        config.loadOrCreate();
        config.set("xp_storage.max_per_bottle", "75");
        Files.writeString(file, "xp_storage = true\n");
        String invalidFile = Files.readString(file);

        assertThrows(ConfigException.class, config::reload);

        assertEquals(75L, config.get("xp_storage.max_per_bottle"));
        assertEquals(invalidFile, Files.readString(file));
    }

    @Test
    void rejectsWrongTomlValueTypeWithoutApplyingOrRewriting() throws Exception {
        Path file = temporaryDirectory.resolve("config.toml");
        ConfigManager config = new ConfigManager(file);
        config.loadOrCreate();
        config.set("xp_storage.max_per_bottle", "75");
        Files.writeString(file, "[xp_storage]\nmax_per_bottle = \"80\"\n");
        String invalidFile = Files.readString(file);

        assertThrows(ConfigException.class, config::reload);

        assertEquals(75L, config.get("xp_storage.max_per_bottle"));
        assertEquals(invalidFile, Files.readString(file));
    }

    @Test
    void rejectsNonArrayExcludeValueWithoutReplacingItWithTheDefault() throws Exception {
        Path file = temporaryDirectory.resolve("config.toml");
        ConfigManager config = new ConfigManager(file);
        config.loadOrCreate();
        config.set("xp_storage.exclude", "[\"minecraft:chest\"]");
        Files.writeString(file, "[xp_storage]\nexclude = \"minecraft:barrel\"\n");
        String invalidFile = Files.readString(file);

        assertThrows(ConfigException.class, config::reload);

        assertEquals(List.of("minecraft:chest"), config.get("xp_storage.exclude"));
        assertEquals(invalidFile, Files.readString(file));
    }

    @Test
    void rejectsUnknownSetKeys() throws Exception {
        ConfigManager config = new ConfigManager(temporaryDirectory.resolve("config.toml"));
        config.loadOrCreate();

        assertThrows(ConfigException.class, () -> config.set("xp_storage.unknown", "true"));
    }

    @Test
    void setSaveAndReloadRetainTheSameValues() throws Exception {
        Path file = temporaryDirectory.resolve("config.toml");
        ConfigManager config = new ConfigManager(file);
        config.loadOrCreate();
        config.set("xp_storage.max_stored_per_block", "1000");
        config.set("xp_storage.fill_trigger", "right_click");
        config.set("xp_storage.exclude", "[\"minecraft:chest\", \"minecraft:barrel\"]");

        assertEquals(0, config.reload());
        assertEquals(1000L, config.get("xp_storage.max_stored_per_block"));
        assertEquals("right_click", config.get("xp_storage.fill_trigger"));
        assertEquals(List.of("minecraft:chest", "minecraft:barrel"), config.get("xp_storage.exclude"));
        assertEquals(0, config.reload());
    }

    @Test
    void reloadAppliesValidExternalChangesAndReportsTheirCount() throws Exception {
        Path file = temporaryDirectory.resolve("config.toml");
        ConfigManager config = new ConfigManager(file);
        config.loadOrCreate();
        Files.writeString(file, "[xp_storage]\nmax_per_bottle = 80\n");

        assertEquals(1, config.reload());
        assertEquals(80L, config.get("xp_storage.max_per_bottle"));
    }

    @Test
    void registersXpStorageAsAFeatureWithItsEnabledKey() {
        assertEquals(1, FeatureRegistry.all().size());
        assertEquals("xp_storage", FeatureRegistry.all().get(0).id());
        assertEquals("xp_storage.enabled", FeatureRegistry.all().get(0).enabledKey());
    }

    @Test
    void acceptsInclusiveNumericBoundaries() throws Exception {
        ConfigManager config = new ConfigManager(temporaryDirectory.resolve("config.toml"));
        config.loadOrCreate();

        config.set("xp_storage.max_per_bottle", "1");
        config.set("xp_storage.max_per_bottle", "100");
        config.set("xp_storage.max_stored_per_block", "0");
        config.set("xp_storage.orb_pickup_range", "0");
        config.set("xp_storage.orb_check_interval", "1");
        config.set("xp_storage.explosion_keep_percent", "0");
        config.set("xp_storage.explosion_keep_percent", "100");
        config.set("xp_storage.hopper_xp_per_move", "0");

        assertEquals(1L, config.get("xp_storage.orb_check_interval"));
        assertEquals(100L, config.get("xp_storage.explosion_keep_percent"));
    }

    private static Stream<Arguments> invalidSetValues() {
        return Stream.of(
                Arguments.of("xp_storage.enabled", "1"),
                Arguments.of("xp_storage.max_per_bottle", "0"),
                Arguments.of("xp_storage.max_per_bottle", "101"),
                Arguments.of("xp_storage.max_stored_per_block", "1.5"),
                Arguments.of("xp_storage.max_stored_per_block", "-1"),
                Arguments.of("xp_storage.orb_pickup_range", "-1"),
                Arguments.of("xp_storage.orb_check_interval", "0"),
                Arguments.of("xp_storage.break_drops_orbs", "yes"),
                Arguments.of("xp_storage.explosion_keep_percent", "-1"),
                Arguments.of("xp_storage.explosion_keep_percent", "101"),
                Arguments.of("xp_storage.furnaces_store_smelting_xp", "0"),
                Arguments.of("xp_storage.containers_soak_orbs", "1"),
                Arguments.of("xp_storage.container_entities", "1"),
                Arguments.of("xp_storage.exclude", "not a toml list"),
                Arguments.of("xp_storage.exclude", "[\"invalid id\"]"),
                Arguments.of("xp_storage.exclude", "[1]"),
                Arguments.of("xp_storage.fill_trigger", "left_click"),
                Arguments.of("xp_storage.who_can_fill", "admins"),
                Arguments.of("xp_storage.respect_land_claims", "1"),
                Arguments.of("xp_storage.orb_goes_to", "random"),
                Arguments.of("xp_storage.hopper_chains", "1"),
                Arguments.of("xp_storage.hopper_xp_per_move", "-1"),
                Arguments.of("xp_storage.dispensers_fill_bottles", "1"),
                Arguments.of("xp_storage.double_chest_shared_pool", "1"),
                Arguments.of("xp_storage.action_bar", "1"),
                Arguments.of("xp_storage.xp_command", "1")
        );
    }
}
