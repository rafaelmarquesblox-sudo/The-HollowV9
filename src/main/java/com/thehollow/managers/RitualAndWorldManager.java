package com.thehollow.managers;

import com.thehollow.TheHollowPlugin;
import net.md_5.bungee.api.ChatMessageType;
import net.md_5.bungee.api.chat.TextComponent;
import org.bukkit.*;
import org.bukkit.block.Block;
import org.bukkit.block.Chest;
import org.bukkit.block.Sign;
import org.bukkit.block.data.Lightable;
import org.bukkit.block.sign.Side;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.Random;

public class RitualAndWorldManager {

    private final TheHollowPlugin plugin;
    private final LoreBookManager bookManager;
    private final PlayerPsychManager psychManager;
    private final Random random = new Random();

    public RitualAndWorldManager(TheHollowPlugin plugin, LoreBookManager bookManager, PlayerPsychManager psychManager) {
        this.plugin = plugin;
        this.bookManager = bookManager;
        this.psychManager = psychManager;
    }

    // ==================== 1. RITUAL DA CRUZ DE OBSIDIANA CHORONA ====================

    public boolean checkAndTriggerCursedCross(Player player, Block placed) {
        if (placed.getType() != Material.CRYING_OBSIDIAN) return false;

        Block center = findCrossCenter(placed, Material.CRYING_OBSIDIAN);
        if (center == null) return false;

        plugin.setCursedMode(true);
        plugin.setHollowLevel(6);
        psychManager.setParanoia(player.getUniqueId(), 100);

        World w = center.getWorld();
        Location loc = center.getLocation().add(0.5, 0.5, 0.5);

        center.getRelative(0, -1, 0).setType(Material.SOUL_SOIL);
        center.getRelative(0, -2, 0).setType(Material.SOUL_SAND);

        w.strikeLightningEffect(loc);
        w.spawnParticle(Particle.SOUL, loc, 60, 1.0, 1.4, 1.0, 0.03);
        w.spawnParticle(Particle.LARGE_SMOKE, loc, 45, 1.2, 1.2, 1.2, 0.02);

        for (Player p : w.getPlayers()) {
            psychManager.addParanoia(p.getUniqueId(), 40);
            p.playSound(p.getLocation(), Sound.BLOCK_RESPAWN_ANCHOR_DEPLETE, 1.0f, 0.42f);
            p.playSound(p.getLocation(), Sound.ENTITY_WARDEN_NEARBY_CLOSEST, 0.9f, 0.5f);
            p.spigot().sendMessage(ChatMessageType.ACTION_BAR,
                    TextComponent.fromLegacyText("§8[§k||||§8] §4O selo foi rompido §8[§k||||§8]"));
        }

        buildAnomalousPyramid(player, true);
        return true;
    }

    private Block findCrossCenter(Block origin, Material mat) {
        for (int dx = -1; dx <= 1; dx++) {
            for (int dy = -1; dy <= 1; dy++) {
                for (int dz = -1; dz <= 1; dz++) {
                    Block c = origin.getRelative(dx, dy, dz);
                    if (isValidCrossAt(c, mat)) return c;
                }
            }
        }
        return null;
    }

    private boolean isValidCrossAt(Block c, Material mat) {
        if (c.getType() != mat) return false;
        if (c.getRelative(0, 1, 0).getType() != mat) return false;
        if (c.getRelative(0, -1, 0).getType() != mat) return false;

        boolean armsX = c.getRelative(1, 0, 0).getType() == mat && c.getRelative(-1, 0, 0).getType() == mat;
        boolean armsZ = c.getRelative(0, 0, 1).getType() == mat && c.getRelative(0, 0, -1).getType() == mat;
        return armsX || armsZ;
    }

    // ==================== 2. ALTAR DE PURIFICACAO (FOGUEIRA DAS ALMAS + 4 OUROS) ====================

    public boolean checkAndTriggerPurificationAltar(Player player, Block placed) {
        if (placed.getType() != Material.SOUL_CAMPFIRE && placed.getType() != Material.GOLD_BLOCK) {
            return false;
        }
        Block fire = (placed.getType() == Material.SOUL_CAMPFIRE) ? placed : findAdjacentSoulCampfire(placed);
        if (fire == null) return false;

        if (fire.getBlockData() instanceof Lightable lightable && !lightable.isLit()) {
            return false;
        }

        boolean goldCross = fire.getRelative(1, -1, 0).getType() == Material.GOLD_BLOCK
                && fire.getRelative(-1, -1, 0).getType() == Material.GOLD_BLOCK
                && fire.getRelative(0, -1, 1).getType() == Material.GOLD_BLOCK
                && fire.getRelative(0, -1, -1).getType() == Material.GOLD_BLOCK;

        if (!goldCross) return false;

        if (plugin.isCursedMode() || plugin.getHollowLevel() > 3) {
            plugin.setCursedMode(false);
            plugin.setHollowLevel(3);
        }
        psychManager.setParanoia(player.getUniqueId(), 15);

        World w = fire.getWorld();
        Location loc = fire.getLocation().add(0.5, 0.8, 0.5);
        w.spawnParticle(Particle.SOUL_FIRE_FLAME, loc, 40, 0.6, 0.8, 0.6, 0.02);
        player.playSound(loc, Sound.BLOCK_CONDUIT_AMBIENT, 0.9f, 1.2f);
        player.spigot().sendMessage(ChatMessageType.ACTION_BAR,
                TextComponent.fromLegacyText("§8[§b...§8] §7A pressao ao redor recuou por enquanto §8[§b...§8]"));
        return true;
    }

    private Block findAdjacentSoulCampfire(Block origin) {
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                Block above = origin.getRelative(dx, 1, dz);
                if (above.getType() == Material.SOUL_CAMPFIRE) return above;
            }
        }
        return null;
    }

    // ==================== 3. PIRAMIDES ESCALONADAS (7x7 E 9x9 MALDITA) ====================

    public void buildAnomalousPyramid(Player nearPlayer, boolean largeCursed) {
        if (!plugin.isSubtleBlockEditAllowed()) return;

        World w = nearPlayer.getWorld();
        double rad = Math.toRadians(random.nextInt(360));
        int dist = 34 + random.nextInt(26);

        int cx = nearPlayer.getLocation().getBlockX() + (int) (Math.cos(rad) * dist);
        int cz = nearPlayer.getLocation().getBlockZ() + (int) (Math.sin(rad) * dist);
        int cy = w.getHighestBlockYAt(cx, cz);

        Block baseCheck = w.getBlockAt(cx, cy, cz);
        if (baseCheck.isLiquid()) return;

        int halfSize = largeCursed ? 4 : 3; // 9x9 no modo maldito, 7x7 normal

        // Plataforma de fundacao sutil
        for (int x = -halfSize; x <= halfSize; x++) {
            for (int z = -halfSize; z <= halfSize; z++) {
                Block floor = w.getBlockAt(cx + x, cy, cz + z);
                if (floor.getType() == Material.AIR || floor.getType() == Material.SHORT_GRASS || floor.getType() == Material.TALL_GRASS) {
                    floor.setType(Material.SANDSTONE);
                }
            }
        }

        // Camadas escalonadas com camara interna oca
        for (int layer = 0; layer <= halfSize; layer++) {
            int radius = halfSize - layer;
            int y = cy + 1 + layer;
            for (int x = -radius; x <= radius; x++) {
                for (int z = -radius; z <= radius; z++) {
                    Block b = w.getBlockAt(cx + x, y, cz + z);
                    boolean isShell = Math.abs(x) == radius || Math.abs(z) == radius || layer == halfSize;
                    if (isShell) {
                        if (layer == halfSize) {
                            b.setType(Material.CHISELED_SANDSTONE);
                        } else if ((x + z + layer) % 2 == 0) {
                            b.setType(Material.SMOOTH_SANDSTONE);
                        } else {
                            b.setType(Material.CUT_SANDSTONE);
                        }
                    } else {
                        b.setType(Material.AIR);
                    }
                }
            }
        }

        // Entrada estreita de 1x2 no lado norte da piramide
        w.getBlockAt(cx, cy + 1, cz - halfSize).setType(Material.AIR);
        w.getBlockAt(cx, cy + 2, cz - halfSize).setType(Material.AIR);

        // Interior da camara: areia das almas, tocha das almas e bau de registros
        w.getBlockAt(cx, cy + 1, cz).setType(Material.SOUL_SAND);
        w.getBlockAt(cx, cy + 2, cz).setType(Material.SOUL_TORCH);

        if (largeCursed) {
            w.getBlockAt(cx - 1, cy + 1, cz + 1).setType(Material.REDSTONE_TORCH);
            w.getBlockAt(cx + 1, cy + 1, cz + 1).setType(Material.REDSTONE_TORCH);
        }

        Block chestBlock = w.getBlockAt(cx + 1, cy + 1, cz);
        chestBlock.setType(Material.CHEST);
        if (chestBlock.getState() instanceof Chest chest) {
            chest.getBlockInventory().addItem(bookManager.createCrypticBook());
            chest.getBlockInventory().addItem(new ItemStack(Material.DEAD_BUSH, 1));
            if (largeCursed) {
                chest.getBlockInventory().addItem(new ItemStack(Material.BONE, 2));
            }
        }
    }

    // ==================== 4. OUTRAS ESTRUTURAS & ALTERACOES SUTIS ====================

    public void buildMossyEmptyWell(Player p) {
        if (!plugin.isSubtleBlockEditAllowed()) return;
        World w = p.getWorld();
        double rad = Math.toRadians(random.nextInt(360));
        int dist = 24 + random.nextInt(18);
        int cx = p.getLocation().getBlockX() + (int) (Math.cos(rad) * dist);
        int cz = p.getLocation().getBlockZ() + (int) (Math.sin(rad) * dist);
        int cy = w.getHighestBlockYAt(cx, cz);

        if (w.getBlockAt(cx, cy, cz).isLiquid()) return;

        for (int depth = 0; depth <= 5; depth++) {
            for (int x = -1; x <= 1; x++) {
                for (int z = -1; z <= 1; z++) {
                    Block b = w.getBlockAt(cx + x, cy - depth, cz + z);
                    if (x == 0 && z == 0) {
                        b.setType(depth >= 4 ? Material.WATER : Material.AIR);
                    } else {
                        b.setType(random.nextBoolean() ? Material.MOSSY_COBBLESTONE : Material.COBBLESTONE);
                    }
                }
            }
        }
        w.getBlockAt(cx - 1, cy + 1, cz - 1).setType(Material.MOSSY_COBBLESTONE);
        w.getBlockAt(cx + 1, cy + 1, cz + 1).setType(Material.MOSSY_COBBLESTONE);
    }

    public void placeCrypticSignNear(Player p) {
        if (!plugin.isSubtleBlockEditAllowed()) return;
        Location base = p.getLocation().clone().add(
                p.getLocation().getDirection().setY(0).normalize().multiply(-5.0)
        );
        World w = p.getWorld();
        int y = w.getHighestBlockYAt(base);
        if (Math.abs(y - p.getLocation().getY()) > 4) return;

        Block signBlock = w.getBlockAt(base.getBlockX(), y + 1, base.getBlockZ());
        if (signBlock.getType() != Material.AIR) return;

        signBlock.setType(Material.OAK_SIGN);
        if (signBlock.getState() instanceof Sign sign) {
            String[][] messages = {
                    {"", "02:18", "nao olhe", ""},
                    {"X: " + (base.getBlockX() + 140), "Y: -22", "Z: " + (base.getBlockZ() - 90), "ProJunior01"},
                    {"", "VOCE ESTA", "SOZINHO?", ""},
                    {"", "VOLTE", "AGORA", ""},
                    {"", "4 / 20", "ONLINE", ""}
            };
            String[] chosen = messages[random.nextInt(messages.length)];
            for (int i = 0; i < 4; i++) {
                sign.getSide(Side.FRONT).setLine(i, chosen[i]);
            }
            sign.update();
        }
    }

    public void carveDirtCrossMark(Player p) {
        if (!plugin.isSubtleBlockEditAllowed()) return;
        Location loc = p.getLocation().clone().add(random.nextInt(14) - 7, 0, random.nextInt(14) - 7);
        World w = p.getWorld();
        int y = w.getHighestBlockYAt(loc);
        Block center = w.getBlockAt(loc.getBlockX(), y, loc.getBlockZ());
        if (center.getType() != Material.GRASS_BLOCK && center.getType() != Material.DIRT) return;

        center.setType(Material.AIR);
        center.getRelative(1, 0, 0).setType(Material.AIR);
        center.getRelative(-1, 0, 0).setType(Material.AIR);
        center.getRelative(0, 0, 1).setType(Material.AIR);
        center.getRelative(0, 0, -1).setType(Material.AIR);
        center.getRelative(0, 0, -2).setType(Material.AIR);
    }
}
