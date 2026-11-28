package xyz.zcraft.dg.collector;

import java.util.Map;

final class MinecraftCommands {
    static Event<?> parse(String line) {
        if (line.equals("death")) return new Event<>("minecraft-v1", "player_death", Map.of());

        String[] parts = line.split("\\s+");
        if (parts.length != 2 || !parts[0].equals("damage"))
            throw new IllegalArgumentException("Expected damage <amount> or death");
        double damage = Double.parseDouble(parts[1]);
        if (!Double.isFinite(damage) || damage < 0)
            throw new IllegalArgumentException("Expected non-negative finite damage");
        return new Event<>("minecraft-v1", "player_damage_take", new Damage(damage));
    }

    private record Damage(double damage) {
    }
}
