package me.uiopka.minetierstagger;

import net.minecraft.util.Formatting;

public class TierColors {
    public static Formatting getColor(String tier) {
        if (tier == null || tier.isEmpty() || tier.equals("...")) return Formatting.GRAY;
        return switch (tier.toUpperCase()) {
            case "HT1", "LT1" -> Formatting.GOLD;
            case "HT2", "LT2" -> Formatting.RED;
            case "HT3", "LT3" -> Formatting.LIGHT_PURPLE;
            case "HT4", "LT4" -> Formatting.BLUE;
            case "HT5", "LT5" -> Formatting.DARK_GRAY;
            default -> Formatting.GRAY;
        };
    }
}