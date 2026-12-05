package com.thehollow.ai;

import com.thehollow.TheHollowPlugin;
import com.thehollow.managers.LoreBookManager;
import com.thehollow.managers.PlayerPsychManager;
import com.thehollow.managers.RitualAndWorldManager;
import net.md_5.bungee.api.ChatMessageType;
import net.md_5.bungee.api.chat.TextComponent;
import org.bukkit.*;
import org.bukkit.block.Block;
import org.bukkit.block.Chest;
import org.bukkit.block.data.Openable;
import org.bukkit.entity.*;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.LeatherArmorMeta;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;

import java.util.*;

public class NightmareAnomalyEngine {

    private final TheHollowPlugin plugin;
    private final PlayerPsychManager psychManager;
    private final RitualAndWorldManager worldManager;
    private final LoreBookManager bookManager;
    private final Random random = new Random();

    public static final List<String> ALL_EVENTS = List.of(
            "vulto_periferico", "observador_arvore", "silhueta_janela", "sombra_caverna", "vulto_agua",
            "reflexo_atras", "olhos_no_escuro", "perseguidor_lento", "figura_no_telhado", "aparicao_relampago",
            "pesadelo_cama", "puxao_olhar", "batimento_cardiaco", "tontura_abismo", "calafrio_subito",
            "visao_tunel", "alucinacao_fome", "falso_dano_sem_hit", "efeito_chumbo", "paranoia_pico",
            "passos_espelhados", "passos_no_teto", "mineracao_fantasma", "respiracao_nuca", "disco_quebrado",
            "sino_subterraneo", "grito_longe", "batida_porta", "sculk_oculto", "creeper_fantasma",
            "piramide_7x7", "piramide_9x9_maldita", "tunel_falso", "trilha_descascada", "arvores_sem_folhas",
            "tochas_vermelhas", "apagao_tochas", "cruz_invertida_terra", "bloco_solitario", "placa_criptica",
            "vidro_quebrado", "poco_vazio", "poltergeist_portas", "bau_espiado", "rebanho_hipnotizado",
            "ovelha_negra_olha", "glitch_hotbar", "presente_macabro", "livro_perdido", "sussurro_actionbar"
    );

    public NightmareAnomalyEngine(TheHollowPlugin plugin,
                                  PlayerPsychManager psychManager,
                                  RitualAndWorldManager worldManager,
                                  LoreBookManager bookManager) {
        this.plugin = plugin;
        this.psychManager = psychManager;
        this.worldManager = worldManager;
        this.bookManager = bookManager;
    }

    public void runCycle() {
        int level = plugin.getHollowLevel();
        boolean cursed = plugin.isCursedMode();
        if (level <= 0 && !cursed) return;

        List<Player> candidates = new ArrayList<>();
        for (Player p : Bukkit.getOnlinePlayers()) {
            if (p.getGameMode() == GameMode.SURVIVAL || p.getGameMode() == GameMode.ADVENTURE) {
                candidates.add(p);
            }
        }
        if (candidates.isEmpty()) return;

        candidates.sort((a, b) -> Integer.compare(
                psychManager.getParanoia(b.getUniqueId()),
                psychManager.getParanoia(a.getUniqueId())
        ));

        Player target = (random.nextInt(100) < 72)
                ? candidates.get(0)
                : candidates.get(random.nextInt(candidates.size()));

        int paranoia = psychManager.getParanoia(target.getUniqueId());
        int chance = (level * 11) + (paranoia / 4) + (cursed ? 30 : 0);

        if (random.nextInt(100) >= chance) return;

        long cooldown = cursed ? 9000L : 14000L;
        if (!psychManager.canTriggerFor(target.getUniqueId(), cooldown)) return;

        int maxPool = cursed ? ALL_EVENTS.size() : Math.min(ALL_EVENTS.size(), 15 + (level * 7));
        String chosen = ALL_EVENTS.get(random.nextInt(maxPool));
        triggerNamedEvent(target, chosen);
    }

    public boolean triggerNamedEvent(Player p, String name) {
        String key = name.toLowerCase(Locale.ROOT);
        switch (key) {
            // I. JUMPSCARES A DISTANCIA & APARICOES PERIFERICAS (1-10)
            case "vulto_periferico" -> distantSilhouetteJumpscare(p, 24, 9);
            case "observador_arvore" -> treeObserver(p);
            case "silhueta_janela" -> windowSilhouette(p);
            case "sombra_caverna" -> caveShadow(p);
            case "vulto_agua" -> waterWalkerShadow(p);
            case "reflexo_atras" -> behindFlashShadow(p);
            case "olhos_no_escuro" -> darkEyesParticles(p);
            case "perseguidor_lento" -> weepingStalker(p);
            case "figura_no_telhado" -> roofWatcher(p);
            case "aparicao_relampago" -> lightningFlashShadow(p);

            // II. TERROR PSICOLOGICO, CAMERA & SENTIDOS (11-20)
            case "pesadelo_cama" -> triggerBedNightmare(p);
            case "puxao_olhar" -> subtleCameraTwitch(p);
            case "batimento_cardiaco" -> heartbeatPulse(p);
            case "tontura_abismo" -> abyssVertigo(p);
            case "calafrio_subito" -> suddenChill(p);
            case "visao_tunel" -> tunnelVision(p);
            case "alucinacao_fome" -> phantomHungerShake(p);
            case "falso_dano_sem_hit" -> phantomImpactSound(p);
            case "efeito_chumbo" -> heavyStepsFatigue(p);
            case "paranoia_pico" -> paranoiaSpike(p);

            // III. SONS & ALUCINACOES AUDITIVAS 3D (21-30)
            case "passos_espelhados" -> mirrorFootsteps(p);
            case "passos_no_teto" -> roofFootsteps(p);
            case "mineracao_fantasma" -> ghostMiningSound(p);
            case "respiracao_nuca" -> neckBreathing(p);
            case "disco_quebrado" -> brokenDiscSnippet(p);
            case "sino_subterraneo" -> deepBellToll(p);
            case "grito_longe" -> distantScream(p);
            case "batida_porta" -> doorKnocking(p);
            case "sculk_oculto" -> hiddenSculkClicks(p);
            case "creeper_fantasma" -> phantomCreeperHiss(p);

            // IV. MUNDO, CONSTRUCOES & ESTRUTURAS ANOMALAS (31-42)
            case "piramide_7x7" -> worldManager.buildAnomalousPyramid(p, false);
            case "piramide_9x9_maldita" -> worldManager.buildAnomalousPyramid(p, true);
            case "tunel_falso" -> carveFalseTunnel(p);
            case "trilha_descascada" -> stripForestTrail(p);
            case "arvores_sem_folhas" -> defoliateNearbyTree(p);
            case "tochas_vermelhas" -> corruptTorchesToRedstone(p);
            case "apagao_tochas" -> extinguishTorches(p);
            case "cruz_invertida_terra" -> worldManager.carveDirtCrossMark(p);
            case "bloco_solitario" -> placeSolitaryAnomalyBlock(p);
            case "placa_criptica" -> worldManager.placeCrypticSignNear(p);
            case "vidro_quebrado" -> shatterNearbyWindow(p);
            case "poco_vazio" -> worldManager.buildMossyEmptyWell(p);

            // V. POLTERGEIST, INVENTARIO, ENTIDADES & LORE (43-50)
            case "poltergeist_portas" -> housePoltergeist(p);
            case "bau_espiado" -> chestPeekAndSlam(p);
            case "rebanho_hipnotizado" -> animalHypnoticStare(p);
            case "ovelha_negra_olha" -> loneAnimalVanish(p);
            case "glitch_hotbar" -> subtleHotbarGlitch(p);
            case "presente_macabro" -> dropCreepyGift(p);
            case "livro_perdido" -> dropLostBook(p);
            case "sussurro_actionbar" -> whisperActionBar(p);
            default -> {
                return false;
            }
        }
        return true;
    }

    // ==================== HELPER PARA SILHUETAS DE LONGE ====================

    private ArmorStand spawnShadowFigure(Location loc, boolean lookAtPlayer, Player p) {
        if (lookAtPlayer) {
            Vector dir = p.getEyeLocation().toVector().subtract(loc.toVector()).normalize();
            loc.setDirection(dir);
        }
        ArmorStand stand = (ArmorStand) loc.getWorld().spawnEntity(loc, EntityType.ARMOR_STAND);
        stand.setVisible(false);
        stand.setGravity(false);
        stand.setBasePlate(false);
        stand.setMarker(true);
        stand.setSilent(true);

        if (stand.getEquipment() != null) {
            stand.getEquipment().setHelmet(new ItemStack(Material.WITHER_SKELETON_SKULL));
            stand.getEquipment().setChestplate(blackArmor(Material.LEATHER_CHESTPLATE));
            stand.getEquipment().setLeggings(blackArmor(Material.LEATHER_LEGGINGS));
            stand.getEquipment().setBoots(blackArmor(Material.LEATHER_BOOTS));
        }
        return stand;
    }

    private ItemStack blackArmor(Material mat) {
        ItemStack item = new ItemStack(mat);
        if (item.getItemMeta() instanceof LeatherArmorMeta meta) {
            meta.setColor(Color.fromRGB(5, 5, 7));
            item.setItemMeta(meta);
        }
        return item;
    }

    private void vanishFigureOnLook(Player p, ArmorStand figure, int maxTicks, double dotThreshold) {
        new BukkitRunnable() {
            int ticks = 0;
            @Override
            public void run() {
                if (!p.isOnline() || !figure.isValid() || ticks >= maxTicks) {
                    if (figure.isValid()) figure.remove();
                    cancel();
                    return;
                }
                Vector toFig = figure.getEyeLocation().toVector().subtract(p.getEyeLocation().toVector()).normalize();
                double dot = p.getEyeLocation().getDirection().normalize().dot(toFig);
                if (dot >= dotThreshold) {
                    Location vLoc = figure.getLocation().add(0, 1.0, 0);
                    p.spawnParticle(Particle.LARGE_SMOKE, vLoc, 24, 0.3, 0.8, 0.3, 0.02);
                    p.playSound(vLoc, Sound.ENTITY_ENDERMAN_TELEPORT, 0.45f, 0.48f);
                    psychManager.addParanoia(p.getUniqueId(), 8);
                    figure.remove();
                    cancel();
                    return;
                }
                ticks += 2;
            }
        }.runTaskTimer(plugin, 2L, 2L);
    }

    // ==================== 1 - 10: JUMPSCARES DE LONGE ====================

    private void distantSilhouetteJumpscare(Player p, int baseDist, int sideOffset) {
        World w = p.getWorld();
        Location eye = p.getEyeLocation();
        Vector forward = eye.getDirection().setY(0).normalize();
        Vector right = forward.clone().crossProduct(new Vector(0, 1, 0)).normalize();

        double sign = random.nextBoolean() ? 1.0 : -1.0;
        Location target = eye.clone()
                .add(forward.multiply(baseDist + random.nextInt(8)))
                .add(right.multiply(sign * (sideOffset + random.nextInt(5))));

        int y = w.getHighestBlockYAt(target);
        if (Math.abs(y - eye.getY()) > 10) return;
        target.setY(y + 1);

        ArmorStand fig = spawnShadowFigure(target, true, p);
        vanishFigureOnLook(p, fig, 180, 0.90);
    }

    private void treeObserver(Player p) {
        Location center = p.getLocation();
        for (int i = 0; i < 25; i++) {
            int dx = random.nextInt(36) - 18;
            int dz = random.nextInt(36) - 18;
            if (dx * dx + dz * dz < 144) continue;
            Block b = center.clone().add(dx, 1, dz).getBlock();
            if (b.getType().name().endsWith("_LOG")) {
                Location behindTree = b.getLocation().add(0.5, 0, 0.5);
                ArmorStand fig = spawnShadowFigure(behindTree, true, p);
                vanishFigureOnLook(p, fig, 200, 0.92);
                return;
            }
        }
        distantSilhouetteJumpscare(p, 26, 10);
    }

    private void windowSilhouette(Player p) {
        Location center = p.getLocation();
        for (int x = -10; x <= 10; x++) {
            for (int y = 0; y <= 3; y++) {
                for (int z = -10; z <= 10; z++) {
                    Block b = center.clone().add(x, y, z).getBlock();
                    if (b.getType() == Material.GLASS_PANE || b.getType() == Material.GLASS) {
                        Vector out = b.getLocation().toVector().subtract(center.toVector()).setY(0).normalize();
                        Location outside = b.getLocation().add(out.multiply(1.4)).add(0.5, -1, 0.5);
                        if (outside.getBlock().getType() == Material.AIR) {
                            ArmorStand fig = spawnShadowFigure(outside, true, p);
                            p.playSound(b.getLocation(), Sound.BLOCK_GLASS_BREAK, 0.15f, 0.4f);
                            vanishFigureOnLook(p, fig, 50, 0.85);
                            return;
                        }
                    }
                }
            }
        }
        distantSilhouetteJumpscare(p, 22, 8);
    }

    private void caveShadow(Player p) {
        Location eye = p.getEyeLocation();
        Vector dir = eye.getDirection().setY(0).normalize();
        Location loc = eye.clone().add(dir.multiply(14));
        if (loc.getBlock().getType() != Material.AIR) {
            distantSilhouetteJumpscare(p, 25, 8);
            return;
        }
        loc.setY(p.getLocation().getY());
        ArmorStand fig = spawnShadowFigure(loc, true, p);
        p.addPotionEffect(new PotionEffect(PotionEffectType.DARKNESS, 45, 0, false, false, false));
        vanishFigureOnLook(p, fig, 40, 0.80);
    }

    private void waterWalkerShadow(Player p) {
        Location center = p.getLocation();
        for (int i = 0; i < 30; i++) {
            int dx = random.nextInt(40) - 20;
            int dz = random.nextInt(40) - 20;
            if (dx * dx + dz * dz < 169) continue;
            int y = p.getWorld().getHighestBlockYAt(center.getBlockX() + dx, center.getBlockZ() + dz);
            Block surface = p.getWorld().getBlockAt(center.getBlockX() + dx, y, center.getBlockZ() + dz);
            if (surface.getType() == Material.WATER) {
                Location onWater = surface.getLocation().add(0.5, 1.0, 0.5);
                ArmorStand fig = spawnShadowFigure(onWater, true, p);
                vanishFigureOnLook(p, fig, 140, 0.90);
                return;
            }
        }
        distantSilhouetteJumpscare(p, 28, 9);
    }

    private void behindFlashShadow(Player p) {
        Location back = p.getLocation().clone().add(
                p.getLocation().getDirection().setY(0).normalize().multiply(-7.5)
        );
        if (back.getBlock().getType() != Material.AIR) return;
        ArmorStand fig = spawnShadowFigure(back, true, p);
        p.playSound(back, Sound.BLOCK_GRAVEL_STEP, 0.5f, 0.6f);
        vanishFigureOnLook(p, fig, 35, 0.78);
    }

    private void darkEyesParticles(Player p) {
        Location ahead = p.getEyeLocation().clone().add(
                p.getEyeLocation().getDirection().setY(0).normalize().multiply(11.0)
        );
        Vector right = p.getEyeLocation().getDirection().crossProduct(new Vector(0, 1, 0)).normalize();
        Location leftEye = ahead.clone().add(right.clone().multiply(-0.22));
        Location rightEye = ahead.clone().add(right.clone().multiply(0.22));

        new BukkitRunnable() {
            int count = 0;
            @Override
            public void run() {
                if (!p.isOnline() || count >= 8) {
                    cancel();
                    return;
                }
                p.spawnParticle(Particle.SCULK_SOUL, leftEye, 1, 0, 0, 0, 0);
                p.spawnParticle(Particle.SCULK_SOUL, rightEye, 1, 0, 0, 0, 0);
                count++;
            }
        }.runTaskTimer(plugin, 0L, 5L);
    }

    private void weepingStalker(Player p) {
        Location eye = p.getEyeLocation();
        Vector forward = eye.getDirection().setY(0).normalize();
        Location start = eye.clone().add(forward.multiply(24));
        int y = p.getWorld().getHighestBlockYAt(start);
        if (Math.abs(y - eye.getY()) > 8) return;
        start.setY(y + 1);

        ArmorStand stalker = spawnShadowFigure(start, true, p);
        new BukkitRunnable() {
            int ticks = 0;
            @Override
            public void run() {
                if (!p.isOnline() || !stalker.isValid() || ticks >= 180) {
                    if (stalker.isValid()) stalker.remove();
                    cancel();
                    return;
                }
                Vector toStalker = stalker.getEyeLocation().toVector().subtract(p.getEyeLocation().toVector()).normalize();
                double dot = p.getEyeLocation().getDirection().normalize().dot(toStalker);

                if (dot < 0.55) {
                    // Jogador nao esta olhando: aproxima 1.2 blocos silenciosamente
                    Vector step = p.getLocation().toVector().subtract(stalker.getLocation().toVector()).setY(0).normalize().multiply(1.2);
                    Location next = stalker.getLocation().add(step);
                    next.setDirection(p.getEyeLocation().toVector().subtract(next.toVector()).normalize());
                    stalker.teleport(next);
                    if (stalker.getLocation().distanceSquared(p.getLocation()) < 36.0) {
                        p.spawnParticle(Particle.LARGE_SMOKE, stalker.getLocation().add(0, 1, 0), 25, 0.3, 0.8, 0.3, 0.02);
                        p.playSound(p.getLocation(), Sound.ENTITY_ENDERMAN_STARE, 0.6f, 0.5f);
                        stalker.remove();
                        cancel();
                        return;
                    }
                } else if (dot > 0.94 && ticks > 30) {
                    p.spawnParticle(Particle.LARGE_SMOKE, stalker.getLocation().add(0, 1, 0), 20, 0.3, 0.8, 0.3, 0.02);
                    stalker.remove();
                    cancel();
                    return;
                }
                ticks += 10;
            }
        }.runTaskTimer(plugin, 10L, 10L);
    }

    private void roofWatcher(Player p) {
        Location base = p.getLocation().clone().add(
                p.getLocation().getDirection().setY(0).normalize().multiply(18)
        );
        int topY = p.getWorld().getHighestBlockYAt(base);
        if (topY > p.getLocation().getBlockY() + 3 && topY < p.getLocation().getBlockY() + 18) {
            Location roof = new Location(p.getWorld(), base.getX(), topY + 1, base.getZ());
            ArmorStand fig = spawnShadowFigure(roof, true, p);
            vanishFigureOnLook(p, fig, 140, 0.90);
        } else {
            distantSilhouetteJumpscare(p, 26, 8);
        }
    }

    private void lightningFlashShadow(Player p) {
        Location loc = p.getLocation().clone().add(
                p.getLocation().getDirection().setY(0).normalize().multiply(20)
        );
        int y = p.getWorld().getHighestBlockYAt(loc);
        loc.setY(y + 1);
        ArmorStand fig = spawnShadowFigure(loc, true, p);
        p.getWorld().strikeLightningEffect(loc.clone().add(0, 0, 4));
        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            if (fig.isValid()) {
                p.spawnParticle(Particle.SMOKE, fig.getLocation().add(0, 1, 0), 15, 0.3, 0.7, 0.3, 0.01);
                fig.remove();
            }
        }, 12L);
    }

    // ==================== 11 - 20: TERROR PSICOLOGICO & SENTIDOS ====================

    public void triggerBedNightmare(Player p) {
        psychManager.addParanoia(p.getUniqueId(), 25);
        p.addPotionEffect(new PotionEffect(PotionEffectType.DARKNESS, 100, 0, false, false, false));
        p.addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, 50, 1, false, false, false));
        p.playSound(p.getLocation(), Sound.ENTITY_WARDEN_HEARTBEAT, 0.9f, 0.55f);
        p.playSound(p.getLocation(), Sound.BLOCK_WOOD_STEP, 0.6f, 0.65f);
        p.getWorld().dropItemNaturally(p.getLocation().add(0, 0.5, 0), bookManager.createCrypticBook());
        p.spigot().sendMessage(ChatMessageType.ACTION_BAR,
                TextComponent.fromLegacyText("§8[§k||§8] §7...voce nao deveria estar dormindo... §8[§k||§8]"));
    }

    private void subtleCameraTwitch(Player p) {
        Location loc = p.getLocation().clone();
        float yawOffset = (random.nextBoolean() ? 1f : -1f) * (22f + random.nextInt(18));
        loc.setYaw(loc.getYaw() + yawOffset);
        p.teleport(loc);
        p.playSound(loc, Sound.ENTITY_PLAYER_BREATH, 0.35f, 0.6f);
    }

    private void heartbeatPulse(Player p) {
        p.addPotionEffect(new PotionEffect(PotionEffectType.DARKNESS, 65, 0, false, false, false));
        p.playSound(p.getLocation(), Sound.ENTITY_WARDEN_HEARTBEAT, 0.9f, 0.6f);
        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            if (p.isOnline()) p.playSound(p.getLocation(), Sound.ENTITY_WARDEN_HEARTBEAT, 0.9f, 0.6f);
        }, 18L);
    }

    private void abyssVertigo(Player p) {
        p.addPotionEffect(new PotionEffect(PotionEffectType.NAUSEA, 70, 0, false, false, false));
        p.addPotionEffect(new PotionEffect(PotionEffectType.DARKNESS, 55, 0, false, false, false));
        p.playSound(p.getLocation(), Sound.AMBIENT_BASALT_DELTAS_MOOD, 0.7f, 0.5f);
    }

    private void suddenChill(Player p) {
        p.addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, 35, 1, false, false, false));
        p.playSound(p.getLocation(), Sound.AMBIENT_SOUL_SAND_VALLEY_MOOD, 0.65f, 0.55f);
    }

    private void tunnelVision(Player p) {
        p.addPotionEffect(new PotionEffect(PotionEffectType.BLINDNESS, 45, 0, false, false, false));
        p.playSound(p.getLocation(), Sound.ENTITY_WARDEN_LISTENING, 0.6f, 0.55f);
    }

    private void phantomHungerShake(Player p) {
        p.addPotionEffect(new PotionEffect(PotionEffectType.HUNGER, 60, 0, false, false, false));
        p.playSound(p.getLocation(), Sound.ENTITY_WARDEN_AMBIENT, 0.4f, 0.5f);
    }

    private void phantomImpactSound(Player p) {
        p.playSound(p.getLocation(), Sound.ENTITY_PLAYER_BREATH, 0.8f, 0.5f);
        p.setVelocity(p.getLocation().getDirection().setY(0).normalize().multiply(0.18));
    }

    private void heavyStepsFatigue(Player p) {
        p.addPotionEffect(new PotionEffect(PotionEffectType.MINING_FATIGUE, 70, 0, false, false, false));
        p.playSound(p.getLocation(), Sound.BLOCK_DEEPSLATE_STEP, 0.7f, 0.55f);
    }

    private void paranoiaSpike(Player p) {
        psychManager.addParanoia(p.getUniqueId(), 18);
        p.playSound(p.getLocation(), Sound.AMBIENT_CAVE, 0.8f, 0.45f);
    }

    // ==================== 21 - 30: SONS & ALUCINACOES AUDITIVAS ====================

    private void mirrorFootsteps(Player p) {
        Location stepLoc = p.getLocation().clone().add(
                p.getLocation().getDirection().setY(0).normalize().multiply(-3.0)
        );
        new BukkitRunnable() {
            int steps = 0;
            @Override
            public void run() {
                if (!p.isOnline() || steps >= 6) {
                    cancel();
                    return;
                }
                stepLoc.add(p.getLocation().getDirection().setY(0).normalize().multiply(0.45));
                p.playSound(stepLoc, Sound.BLOCK_STONE_STEP, 0.6f, 0.68f);
                steps++;
            }
        }.runTaskTimer(plugin, 0L, 6L);
    }

    private void roofFootsteps(Player p) {
        Location above = p.getLocation().clone().add(0, 4.5, 0);
        new BukkitRunnable() {
            int steps = 0;
            @Override
            public void run() {
                if (!p.isOnline() || steps >= 5) {
                    cancel();
                    return;
                }
                above.add(0.6, 0, 0.4);
                p.playSound(above, Sound.BLOCK_WOOD_STEP, 0.65f, 0.65f);
                steps++;
            }
        }.runTaskTimer(plugin, 0L, 7L);
    }

    private void ghostMiningSound(Player p) {
        Location wall = p.getLocation().clone().add(
                p.getLocation().getDirection().setY(0).normalize().multiply(-4.5)
        );
        new BukkitRunnable() {
            int hits = 0;
            @Override
            public void run() {
                if (!p.isOnline() || hits >= 5) {
                    cancel();
                    return;
                }
                p.playSound(wall, Sound.BLOCK_DEEPSLATE_BREAK, 0.55f, 0.72f);
                hits++;
            }
        }.runTaskTimer(plugin, 0L, 8L);
    }

    private void neckBreathing(Player p) {
        Location behindHead = p.getEyeLocation().clone().add(
                p.getEyeLocation().getDirection().normalize().multiply(-0.7)
        );
        p.playSound(behindHead, Sound.ENTITY_PLAYER_BREATH, 0.75f, 0.48f);
    }

    private void brokenDiscSnippet(Player p) {
        Location below = p.getLocation().clone().add(0, -5, 0);
        Sound disc = random.nextBoolean() ? Sound.MUSIC_DISC_11 : Sound.MUSIC_DISC_13;
        p.playSound(below, disc, 0.45f, 0.55f);
        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            if (p.isOnline()) p.stopSound(disc);
        }, 48L);
    }

    private void deepBellToll(Player p) {
        Location deep = p.getLocation().clone().add(random.nextInt(16) - 8, -12, random.nextInt(16) - 8);
        p.playSound(deep, Sound.BLOCK_BELL_RESONATE, 0.7f, 0.42f);
    }

    private void distantScream(Player p) {
        Location far = p.getLocation().clone().add(random.nextInt(30) - 15, 2, random.nextInt(30) - 15);
        Sound s = random.nextBoolean() ? Sound.ENTITY_ENDERMAN_SCREAM : Sound.ENTITY_GHAST_AMBIENT;
        p.playSound(far, s, 0.35f, 0.42f);
    }

    private void doorKnocking(Player p) {
        Location center = p.getLocation();
        for (int x = -10; x <= 10; x++) {
            for (int y = -2; y <= 3; y++) {
                for (int z = -10; z <= 10; z++) {
                    Block b = center.clone().add(x, y, z).getBlock();
                    if (b.getType().name().endsWith("_DOOR")) {
                        Location doorLoc = b.getLocation();
                        new BukkitRunnable() {
                            int knocks = 0;
                            @Override
                            public void run() {
                                if (!p.isOnline() || knocks >= 3) {
                                    cancel();
                                    return;
                                }
                                p.playSound(doorLoc, Sound.ENTITY_ZOMBIE_BREAK_WOODEN_DOOR, 0.45f, 0.7f);
                                knocks++;
                            }
                        }.runTaskTimer(plugin, 0L, 8L);
                        return;
                    }
                }
            }
        }
        mirrorFootsteps(p);
    }

    private void hiddenSculkClicks(Player p) {
        Location under = p.getLocation().clone().add(0, -2, 0);
        p.playSound(under, Sound.BLOCK_SCULK_SENSOR_CLICKING, 0.65f, 0.55f);
        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            if (p.isOnline()) p.playSound(under, Sound.BLOCK_SCULK_SHRIEKER_SHRIEK, 0.35f, 0.45f);
        }, 16L);
    }

    private void phantomCreeperHiss(Player p) {
        Location behind = p.getLocation().clone().add(
                p.getLocation().getDirection().setY(0).normalize().multiply(-1.8)
        );
        p.playSound(behind, Sound.ENTITY_CREEPER_PRIMED, 0.65f, 0.8f);
        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            if (p.isOnline()) p.stopSound(Sound.ENTITY_CREEPER_PRIMED);
        }, 15L);
    }

    // ==================== 31 - 42: ALTERACOES DE MUNDO ====================

    private void carveFalseTunnel(Player p) {
        if (!plugin.isSubtleBlockEditAllowed()) return;
        Location base = p.getLocation().clone().add(
                p.getLocation().getDirection().setY(0).normalize().multiply(-5)
        );
        Vector dir = p.getLocation().getDirection().setY(0).normalize().multiply(-1);
        for (int i = 0; i < 4; i++) {
            Location step = base.clone().add(dir.clone().multiply(i));
            Block b1 = step.getBlock();
            Block b2 = step.clone().add(0, 1, 0).getBlock();
            if (b1.getType() == Material.STONE || b1.getType() == Material.DEEPSLATE) {
                b1.setType(Material.AIR);
                if (b2.getType() == Material.STONE || b2.getType() == Material.DEEPSLATE) {
                    b2.setType(Material.AIR);
                }
            }
        }
        p.getWorld().dropItemNaturally(base, new ItemStack(Material.TORCH));
        p.playSound(base, Sound.BLOCK_STONE_BREAK, 0.5f, 0.7f);
    }

    private void stripForestTrail(Player p) {
        if (!plugin.isSubtleBlockEditAllowed()) return;
        Location center = p.getLocation();
        int count = 0;
        for (int x = -16; x <= 16; x++) {
            for (int y = -2; y <= 6; y++) {
                for (int z = -16; z <= 16; z++) {
                    Block b = center.clone().add(x, y, z).getBlock();
                    Material m = b.getType();
                    if (m == Material.OAK_LOG) b.setType(Material.STRIPPED_OAK_LOG);
                    else if (m == Material.SPRUCE_LOG) b.setType(Material.STRIPPED_SPRUCE_LOG);
                    else if (m == Material.BIRCH_LOG) b.setType(Material.STRIPPED_BIRCH_LOG);
                    else if (m == Material.DARK_OAK_LOG) b.setType(Material.STRIPPED_DARK_OAK_LOG);
                    else continue;

                    count++;
                    if (count >= 6) return;
                }
            }
        }
    }

    private void defoliateNearbyTree(Player p) {
        if (!plugin.isSubtleBlockEditAllowed()) return;
        Location center = p.getLocation();
        for (int x = -18; x <= 18; x++) {
            for (int z = -18; z <= 18; z++) {
                if (x * x + z * z < 64) continue;
                int y = p.getWorld().getHighestBlockYAt(center.getBlockX() + x, center.getBlockZ() + z);
                Block top = p.getWorld().getBlockAt(center.getBlockX() + x, y, center.getBlockZ() + z);
                if (top.getType().name().endsWith("_LEAVES")) {
                    for (int lx = -3; lx <= 3; lx++) {
                        for (int ly = -4; ly <= 2; ly++) {
                            for (int lz = -3; lz <= 3; lz++) {
                                Block leaf = top.getRelative(lx, ly, lz);
                                if (leaf.getType().name().endsWith("_LEAVES")) {
                                    leaf.setType(Material.AIR);
                                }
                            }
                        }
                    }
                    return;
                }
            }
        }
    }

    private void corruptTorchesToRedstone(Player p) {
        if (!plugin.isSubtleBlockEditAllowed()) return;
        Location center = p.getLocation();
        int changed = 0;
        for (int x = -10; x <= 10; x++) {
            for (int y = -3; y <= 4; y++) {
                for (int z = -10; z <= 10; z++) {
                    Block b = center.clone().add(x, y, z).getBlock();
                    if (b.getType() == Material.TORCH) {
                        b.setType(Material.REDSTONE_TORCH);
                        changed++;
                        if (changed >= 2) return;
                    }
                }
            }
        }
    }

    private void extinguishTorches(Player p) {
        if (!plugin.isSubtleBlockEditAllowed()) return;
        Location center = p.getLocation();
        int broken = 0;
        int limit = plugin.isCursedMode() ? 3 : 1;
        for (int x = -9; x <= 9; x++) {
            for (int y = -3; y <= 4; y++) {
                for (int z = -9; z <= 9; z++) {
                    Block b = center.clone().add(x, y, z).getBlock();
                    if (b.getType() == Material.TORCH || b.getType() == Material.WALL_TORCH) {
                        b.breakNaturally();
                        p.playSound(b.getLocation(), Sound.BLOCK_FIRE_EXTINGUISH, 0.65f, 0.72f);
                        broken++;
                        if (broken >= limit) return;
                    }
                }
            }
        }
    }

    private void placeSolitaryAnomalyBlock(Player p) {
        if (!plugin.isSubtleBlockEditAllowed()) return;
        Location loc = p.getLocation().clone().add(random.nextInt(12) - 6, 0, random.nextInt(12) - 6);
        int y = p.getWorld().getHighestBlockYAt(loc);
        Block b = p.getWorld().getBlockAt(loc.getBlockX(), y + 1, loc.getBlockZ());
        if (b.getType() == Material.AIR) {
            b.setType(random.nextBoolean() ? Material.POLISHED_DEEPSLATE : Material.SOUL_SAND);
        }
    }

    private void shatterNearbyWindow(Player p) {
        if (!plugin.isSubtleBlockEditAllowed()) return;
        Location center = p.getLocation();
        for (int x = -10; x <= 10; x++) {
            for (int y = 0; y <= 3; y++) {
                for (int z = -10; z <= 10; z++) {
                    Block b = center.clone().add(x, y, z).getBlock();
                    if (b.getType() == Material.GLASS_PANE) {
                        b.setType(Material.AIR);
                        p.playSound(b.getLocation(), Sound.BLOCK_GLASS_BREAK, 0.8f, 0.7f);
                        return;
                    }
                }
            }
        }
    }

    // ==================== 43 - 50: POLTERGEIST, ENTIDADES & LORE ====================

    private void housePoltergeist(Player p) {
        Location center = p.getLocation();
        List<Block> openables = new ArrayList<>();
        for (int x = -12; x <= 12; x++) {
            for (int y = -3; y <= 4; y++) {
                for (int z = -12; z <= 12; z++) {
                    Block b = center.clone().add(x, y, z).getBlock();
                    if (b.getBlockData() instanceof Openable) {
                        openables.add(b);
                    }
                }
            }
        }
        if (openables.isEmpty()) {
            mirrorFootsteps(p);
            return;
        }
        Collections.shuffle(openables);
        int count = Math.min(openables.size(), plugin.isCursedMode() ? 6 : 3);
        new BukkitRunnable() {
            int idx = 0;
            @Override
            public void run() {
                if (!p.isOnline() || idx >= count) {
                    cancel();
                    return;
                }
                Block b = openables.get(idx);
                if (b.getBlockData() instanceof Openable op) {
                    op.setOpen(!op.isOpen());
                    b.setBlockData(op);
                    p.playSound(b.getLocation(), Sound.BLOCK_WOODEN_DOOR_CLOSE, 0.75f, 0.62f);
                }
                idx++;
            }
        }.runTaskTimer(plugin, 0L, 10L);
    }

    private void chestPeekAndSlam(Player p) {
        Location center = p.getLocation();
        for (int x = -10; x <= 10; x++) {
            for (int y = -2; y <= 3; y++) {
                for (int z = -10; z <= 10; z++) {
                    Block b = center.clone().add(x, y, z).getBlock();
                    if (b.getState() instanceof Chest chest) {
                        chest.open();
                        p.playSound(b.getLocation(), Sound.BLOCK_CHEST_OPEN, 0.55f, 0.58f);
                        Bukkit.getScheduler().runTaskLater(plugin, () -> {
                            if (b.getState() instanceof Chest c2) {
                                c2.close();
                                p.playSound(b.getLocation(), Sound.BLOCK_CHEST_CLOSE, 0.9f, 0.52f);
                            }
                        }, 24L);
                        return;
                    }
                }
            }
        }
    }

    private void animalHypnoticStare(Player p) {
        List<LivingEntity> mobs = new ArrayList<>();
        for (Entity e : p.getNearbyEntities(20, 8, 20)) {
            if (e instanceof Animals || e instanceof Villager) {
                mobs.add((LivingEntity) e);
            }
        }
        if (mobs.isEmpty()) return;

        for (LivingEntity mob : mobs) {
            mob.setAI(false);
        }

        new BukkitRunnable() {
            int ticks = 0;
            @Override
            public void run() {
                if (!p.isOnline() || ticks >= 95) {
                    for (LivingEntity mob : mobs) {
                        if (mob.isValid()) mob.setAI(true);
                    }
                    cancel();
                    return;
                }
                for (LivingEntity mob : mobs) {
                    if (mob.isValid()) {
                        Location mLoc = mob.getLocation();
                        Vector dir = p.getEyeLocation().toVector().subtract(mLoc.toVector()).normalize();
                        mLoc.setDirection(dir);
                        mob.teleport(mLoc);
                    }
                }
                ticks += 5;
            }
        }.runTaskTimer(plugin, 0L, 5L);
    }

    private void loneAnimalVanish(Player p) {
        for (Entity e : p.getNearbyEntities(16, 6, 16)) {
            if (e instanceof Animals animal) {
                animal.setAI(false);
                Location loc = animal.getLocation();
                loc.setDirection(p.getEyeLocation().toVector().subtract(loc.toVector()).normalize());
                animal.teleport(loc);
                Bukkit.getScheduler().runTaskLater(plugin, () -> {
                    if (animal.isValid()) {
                        p.spawnParticle(Particle.LARGE_SMOKE, animal.getLocation().add(0, 0.5, 0), 18, 0.3, 0.5, 0.3, 0.01);
                        p.playSound(animal.getLocation(), Sound.ENTITY_ENDERMAN_TELEPORT, 0.4f, 0.5f);
                        animal.remove();
                    }
                }, 45L);
                return;
            }
        }
    }

    private void subtleHotbarGlitch(Player p) {
        int slotA = random.nextInt(9);
        int slotB = random.nextInt(9);
        if (slotA != slotB) {
            ItemStack a = p.getInventory().getItem(slotA);
            ItemStack b = p.getInventory().getItem(slotB);
            p.getInventory().setItem(slotA, b);
            p.getInventory().setItem(slotB, a);
        }
    }

    private void dropCreepyGift(Player p) {
        Location behind = p.getLocation().clone().add(
                p.getLocation().getDirection().setY(0).normalize().multiply(-2.5)
        );
        Material[] items = {Material.DEAD_BUSH, Material.BONE, Material.ROTTEN_FLESH};
        p.getWorld().dropItemNaturally(behind, new ItemStack(items[random.nextInt(items.length)]));
    }

    private void dropLostBook(Player p) {
        Location behind = p.getLocation().clone().add(
                p.getLocation().getDirection().setY(0).normalize().multiply(-3.0)
        );
        p.getWorld().dropItemNaturally(behind, bookManager.createCrypticBook());
        p.playSound(behind, Sound.ITEM_BOOK_PAGE_TURN, 0.7f, 0.75f);
    }

    private void whisperActionBar(Player p) {
        String[] whispers = {
                "§8[§k||§8] §7...ele ainda esta olhando... §8[§k||§8]",
                "§8[§k|||§8] §7...nao cave mais fundo... §8[§k|||§8]",
                "§8[§k||§8] §7...voce ouviu esses passos? §8[§k||§8]",
                "§8[§k||||§8] §7...ProJunior01 saiu do jogo... §8[§k||||§8]",
                "§8[§k|||§8] §7...olha pra janela... §8[§k|||§8]"
        };
        p.spigot().sendMessage(ChatMessageType.ACTION_BAR,
                TextComponent.fromLegacyText(whispers[random.nextInt(whispers.length)]));
    }
}
