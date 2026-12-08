package xyz.zcraft.dg.collector;

import xyz.zcraft.dg.controller.data.*;

import java.util.List;

final class MinecraftCommands {
    static List<Operation> parse(String line, String channel, Intensities intensities) {
        if (line.equals("death")) {
            return List.of(new Operation(OperationType.SEND_PULSE, new Pulse(Pulses.BUBBLE, 3000, channel)));
        }

        String[] parts = line.split("\\s+");
        if (parts.length != 2 || !parts[0].equals("damage"))
            throw new IllegalArgumentException("Expected damage <amount> or death");
        double damage = Double.parseDouble(parts[1]);
        if (!Double.isFinite(damage) || damage < 0)
            throw new IllegalArgumentException("Expected non-negative finite damage");
        int intensity = intensities.clamp(damage * intensities.base());
        return List.of(
                new Operation(OperationType.SET_TEMP_INTENSITY, new TemporaryIntensity(intensity, 500, channel)),
                new Operation(OperationType.SEND_PULSE, new Pulse(Pulses.BUBBLE, 500, channel)));
    }
}
