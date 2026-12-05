package com.thehollow.events;

import com.thehollow.TheHollowPlugin;
import com.thehollow.ai.NightmareAnomalyEngine;
import com.thehollow.managers.PlayerPsychManager;
import com.thehollow.managers.RitualAndWorldManager;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.player.PlayerBedEnterEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;

import java.util.Random;

public class HollowEventListener implements Listener {

    private final TheHollowPlugin plugin;
    private final PlayerPsychManager psychManager;
    private final RitualAndWorldManager worldManager;
    private final NightmareAnomalyEngine engine;
    private final Random random = new Random();

    public HollowEventListener(TheHollowPlugin plugin,
                               PlayerPsychManager psychManager,
                               RitualAndWorldManager worldManager,
                               NightmareAnomalyEngine engine) {
        this.plugin = plugin;
        this.psychManager = psychManager;
        this.worldManager = worldManager;
        this.engine = engine;
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        psychManager.setParanoia(event.getPlayer().getUniqueId(), 10);
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        psychManager.removePlayer(event.getPlayer().getUniqueId());
    }

    @EventHandler
    public void onBlockPlace(BlockPlaceEvent event) {
        Player p = event.getPlayer();
        if (worldManager.checkAndTriggerCursedCross(p, event.getBlockPlaced())) {
            return;
        }
        worldManager.checkAndTriggerPurificationAltar(p, event.getBlockPlaced());
    }

    @EventHandler
    public void onBlockBreak(BlockBreakEvent event) {
        Player p = event.getPlayer();
        Material type = event.getBlock().getType();
        if ((type == Material.DEEPSLATE || type == Material.STONE) && p.getLocation().getY() < 30) {
            int paranoia = psychManager.getParanoia(p.getUniqueId());
            if (paranoia >= 50 && random.nextInt(100) < 4) {
                p.playSound(event.getBlock().getLocation().add(0, 0, 3), Sound.BLOCK_DEEPSLATE_STEP, 0.55f, 0.65f);
            }
        }
    }

    @EventHandler
    public void onBedEnter(PlayerBedEnterEvent event) {
        if (!plugin.isBedNightmaresAllowed()) return;
        if (event.getBedEnterResult() != PlayerBedEnterEvent.BedEnterResult.OK) return;

        Player p = event.getPlayer();
        int paranoia = psychManager.getParanoia(p.getUniqueId());
        int chance = plugin.isCursedMode() ? 45 : (paranoia >= 55 ? 25 : 8);

        if (random.nextInt(100) < chance) {
            event.setCancelled(true);
            engine.triggerBedNightmare(p);
        }
    }
}
