package com.thehollow.managers;

import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.entity.Player;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class PlayerPsychManager {

    private final Map<UUID, Integer> paranoiaMap = new HashMap<>();
    private final Map<UUID, Integer> isolationTicks = new HashMap<>();
    private final Map<UUID, Long> lastAnomalyTime = new HashMap<>();

    public int getParanoia(UUID uuid) {
        return paranoiaMap.getOrDefault(uuid, 8);
    }

    public void setParanoia(UUID uuid, int value) {
        paranoiaMap.put(uuid, Math.max(0, Math.min(100, value)));
    }

    public void addParanoia(UUID uuid, int delta) {
        setParanoia(uuid, getParanoia(uuid) + delta);
    }

    public void removePlayer(UUID uuid) {
        paranoiaMap.remove(uuid);
        isolationTicks.remove(uuid);
        lastAnomalyTime.remove(uuid);
    }

    public boolean canTriggerFor(UUID uuid, long cooldownMillis) {
        long now = System.currentTimeMillis();
        long last = lastAnomalyTime.getOrDefault(uuid, 0L);
        if (now - last < cooldownMillis) {
            return false;
        }
        lastAnomalyTime.put(uuid, now);
        return true;
    }

    public boolean isPlayerAlone(Player p, double radius) {
        double rSq = radius * radius;
        for (Player other : p.getWorld().getPlayers()) {
            if (!other.equals(p)
                    && other.getGameMode() != GameMode.SPECTATOR
                    && other.getLocation().distanceSquared(p.getLocation()) <= rSq) {
                return false;
            }
        }
        return true;
    }

    public void updateAllPlayers(boolean cursedMode) {
        for (Player p : Bukkit.getOnlinePlayers()) {
            if (p.getGameMode() == GameMode.CREATIVE || p.getGameMode() == GameMode.SPECTATOR) {
                continue;
            }

            UUID id = p.getUniqueId();
            boolean alone = isPlayerAlone(p, 26.0);
            int light = p.getLocation().getBlock().getLightLevel();
            double y = p.getLocation().getY();
            long time = p.getWorld().getTime();
            boolean night = time > 13000 && time < 23000;

            int delta = 0;
            if (alone) {
                delta += 3;
                isolationTicks.put(id, isolationTicks.getOrDefault(id, 0) + 1);
            } else {
                delta -= 5;
                isolationTicks.put(id, 0);
            }

            if (light <= 5) delta += 3;
            else if (light >= 12 && !night && !cursedMode) delta -= 2;

            if (y < 52) delta += 2;
            if (y < 0) delta += 3;
            if (night) delta += 2;
            if (isolationTicks.getOrDefault(id, 0) >= 6) delta += 2;
            if (cursedMode) delta += 5;

            addParanoia(id, delta);
        }
    }
}
