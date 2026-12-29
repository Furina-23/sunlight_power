package com.furina23.sunlightpower.integration;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.furina23.sunlightpower.logic.SolarPanelTier;
import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ResourceIntegrationTest {
    private static final Path ROOT = Path.of("src/main/resources");

    @Test
    void modResourcesContainACompletePanelDefinition() {
        List<String> required = List.of(
                "fabric.mod.json",
                "pack.mcmeta",
                "assets/sunlight_power/blockstates/solar_panel.json",
                "assets/sunlight_power/models/block/solar_panel.json",
                "assets/sunlight_power/models/item/solar_panel_i.json",
                "assets/sunlight_power/textures/block/solar_panel_slab_top.png",
                "assets/sunlight_power/textures/block/solar_panel_slab_side.png",
                "assets/sunlight_power/textures/block/solar_panel_slab_bottom.png",
                "data/sunlight_power/recipes/solar_panel.json",
                "data/sunlight_power/loot_tables/blocks/solar_panel.json");
        for (String path : required) {
            assertTrue(Files.isRegularFile(ROOT.resolve(path)), "缺少资源: " + path);
        }
    }

    @Test
    void eachTierHasItsOwnModelsDropAndBothTranslations() throws Exception {
        Path assets = ROOT.resolve("assets/sunlight_power");
        var pickaxeTag = readJson(ROOT.resolve("data/minecraft/tags/blocks/mineable/pickaxe.json"))
                .getAsJsonArray("values");
        for (SolarPanelTier tier : SolarPanelTier.values()) {
            String id = tier.blockId();
            String itemId = tier.itemId();
            String modelId = "sunlight_power:block/" + id;
            assertEquals(modelId, readJson(assets.resolve("blockstates/" + id + ".json"))
                    .getAsJsonObject("variants").getAsJsonObject("").get("model").getAsString());
            assertEquals(modelId, readJson(assets.resolve("models/item/" + itemId + ".json")).get("parent").getAsString());
            String texture = readJson(assets.resolve("models/block/" + id + ".json"))
                    .getAsJsonObject("textures").get("top").getAsString();
            assertTrue(texture.startsWith("sunlight_power:block/"), id);
            assertTrue(Files.isRegularFile(assets.resolve("textures/" + texture.split(":", 2)[1] + ".png")), id);
            var drop = readJson(ROOT.resolve("data/sunlight_power/loot_tables/blocks/" + id + ".json"))
                    .getAsJsonArray("pools").get(0).getAsJsonObject()
                    .getAsJsonArray("entries").get(0).getAsJsonObject();
            assertEquals("sunlight_power:" + itemId, drop.get("name").getAsString());
            assertTrue(pickaxeTag.asList().stream().anyMatch(entry -> entry.getAsString().equals("sunlight_power:" + id)));
            for (String locale : List.of("en_us", "zh_cn")) {
                JsonObject translations = language(locale);
                String blockName = translations.get("block.sunlight_power." + id).getAsString();
                assertFalse(blockName.isBlank());
                assertEquals(blockName, translations.get("item.sunlight_power." + itemId).getAsString());
            }
        }
    }

    @Test
    void craftingRecipesMatchTheRequestedNineSlotsAndResults() throws Exception {
        Map<Character, String> ingredients = Map.ofEntries(
                Map.entry('G', "minecraft:glass_pane"), Map.entry('I', "minecraft:iron_ingot"),
                Map.entry('D', "minecraft:daylight_detector"), Map.entry('C', "minecraft:copper_ingot"),
                Map.entry('R', "minecraft:redstone"), Map.entry('A', "minecraft:gold_ingot"),
                Map.entry('Q', "minecraft:quartz"), Map.entry('1', "sunlight_power:solar_panel_i"),
                Map.entry('2', "sunlight_power:solar_panel_ii"), Map.entry('3', "sunlight_power:solar_panel_iii"),
                Map.entry('4', "sunlight_power:solar_panel_iv"));
        assertCraftingRecipe("solar_panel", "i", "GGG", "IDI", "III", ingredients);
        assertCraftingRecipe("solar_panel_ii_upgrade", "ii", "CCC", "G1G", "III", ingredients);
        assertCraftingRecipe("solar_panel_ii_direct", "ii", "CCC", "IDI", "III", ingredients);
        assertCraftingRecipe("solar_panel_iii_upgrade", "iii", "GRG", "G2G", "III", ingredients);
        assertCraftingRecipe("solar_panel_iii_direct", "iii", "RRR", "IDI", "III", ingredients);
        assertCraftingRecipe("solar_panel_iv_upgrade", "iv", "GAG", "G3G", "III", ingredients);
        assertCraftingRecipe("solar_panel_iv_direct", "iv", "ARA", "IDI", "III", ingredients);
        assertCraftingRecipe("solar_panel_v_upgrade", "v", "GAG", "I4I", "III", ingredients);
        assertCraftingRecipe("solar_panel_v_direct", "v", "AAA", "QDQ", "III", ingredients);
    }

    private static void assertCraftingRecipe(String id, String outputTier, String top, String middle, String bottom,
                                             Map<Character, String> ingredients) throws Exception {
        JsonObject recipe = readJson(ROOT.resolve("data/sunlight_power/recipes/" + id + ".json"));
        assertEquals("minecraft:crafting_shaped", recipe.get("type").getAsString(), id);
        JsonObject result = recipe.getAsJsonObject("result");
        assertEquals("sunlight_power:solar_panel_" + outputTier, result.get("item").getAsString(), id);
        assertEquals(1, result.get("count").getAsInt(), id);
        var pattern = recipe.getAsJsonArray("pattern");
        JsonObject key = recipe.getAsJsonObject("key");
        assertEquals(3, pattern.size(), id);
        Set<String> usedKeys = new TreeSet<>();
        List<String> expected = List.of(top, middle, bottom);
        for (int row = 0; row < 3; row++) {
            String actualRow = pattern.get(row).getAsString();
            assertEquals(3, actualRow.length(), id);
            for (int col = 0; col < 3; col++) {
                String symbol = String.valueOf(actualRow.charAt(col));
                usedKeys.add(symbol);
                assertEquals(ingredients.get(expected.get(row).charAt(col)), key.getAsJsonObject(symbol).get("item").getAsString(),
                        id + " at row " + (row + 1) + ", column " + (col + 1));
            }
        }
        assertEquals(usedKeys, key.keySet(), id);
    }

    @Test
    void sourceDoesNotReferenceForgeEnergyApi() throws Exception {
        try (var paths = Files.walk(Path.of("src/main/java"))) {
            paths.filter(path -> path.toString().endsWith(".java")).forEach(path -> {
                try {
                    String source = Files.readString(path);
                    assertTrue(!source.contains("net.minecraftforge") && !source.contains("net.neoforged"),
                            "发现 Forge/NeoForge 引用: " + path);
                } catch (Exception exception) {
                    throw new RuntimeException(exception);
                }
            });
        }
    }

    @Test
    void bothLanguagesContainEveryPlayerVisibleTranslation() throws Exception {
        JsonObject english = language("en_us");
        JsonObject chinese = language("zh_cn");
        assertEquals(english.keySet(), chinese.keySet(), "中英文语言文件的键必须一致");

        Set<String> required = new TreeSet<>();
        for (SolarPanelTier tier : SolarPanelTier.values()) {
            required.add("block.sunlight_power." + tier.blockId());
            required.add("item.sunlight_power." + tier.itemId());
        }
        Pattern translationKey = Pattern.compile("\"((?:block|item|itemGroup|tooltip|gui)\\.sunlight_power\\.[^\"]+)\"");
        for (Path root : List.of(Path.of("src/main/java"), Path.of("src/client/java"))) {
            try (var paths = Files.walk(root)) {
                for (Path path : paths.filter(file -> file.toString().endsWith(".java")).toList()) {
                    var matcher = translationKey.matcher(Files.readString(path));
                    while (matcher.find()) required.add(matcher.group(1));
                }
            }
        }
        for (JsonObject language : List.of(english, chinese)) {
            for (String key : required) {
                assertTrue(language.has(key), "缺少翻译: " + key);
                assertTrue(language.get(key).isJsonPrimitive()
                        && language.getAsJsonPrimitive(key).isString(), "翻译必须为字符串: " + key);
                assertFalse(language.get(key).getAsString().isBlank(), "翻译不能为空: " + key);
            }
        }
    }

    @Test
    void translatedNumbersAndPercentagesHaveMatchingArguments() throws Exception {
        Map<String, Integer> argumentCounts = Map.ofEntries(
                Map.entry("tooltip.sunlight_power.generation", 1),
                Map.entry("tooltip.sunlight_power.capacity", 1),
                Map.entry("tooltip.sunlight_power.output", 1),
                Map.entry("gui.sunlight_power.stored", 1),
                Map.entry("gui.sunlight_power.stored_total", 2),
                Map.entry("gui.sunlight_power.capacity", 1),
                Map.entry("gui.sunlight_power.generation", 1),
                Map.entry("gui.sunlight_power.efficiency", 1),
                Map.entry("gui.sunlight_power.sun_intensity", 1));
        Pattern placeholders = Pattern.compile("%%|%s");
        for (String locale : List.of("en_us", "zh_cn")) {
            JsonObject language = language(locale);
            for (var entry : argumentCounts.entrySet()) {
                String translation = language.get(entry.getKey()).getAsString();
                long count = placeholders.matcher(translation).results()
                        .filter(match -> match.group().equals("%s")).count();
                assertEquals(entry.getValue().longValue(), count, locale + ": " + entry.getKey());
                String formatted = assertDoesNotThrow(() -> String.format(Locale.ROOT, translation, 123456, 654321));
                assertTrue(formatted.contains("123456"), locale + ": " + entry.getKey());
                if (entry.getValue() == 2) assertTrue(formatted.contains("654321"));
            }
        }
        JsonObject english = language("en_us");
        JsonObject chinese = language("zh_cn");
        for (String key : List.of("tooltip.sunlight_power.generation", "tooltip.sunlight_power.capacity",
                "tooltip.sunlight_power.output")) {
            assertNotEquals(english.get(key).getAsString(), chinese.get(key).getAsString(), key);
        }
    }

    private static JsonObject language(String locale) throws Exception {
        return readJson(ROOT.resolve("assets/sunlight_power/lang/" + locale + ".json"));
    }

    private static JsonObject readJson(Path path) throws Exception {
        return JsonParser.parseString(Files.readString(path)).getAsJsonObject();
    }
}
