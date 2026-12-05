package com.thehollow;

import com.thehollow.ai.NightmareAnomalyEngine;
import com.thehollow.commands.HollowCommand;
import com.thehollow.events.HollowEventListener;
import com.thehollow.managers.LoreBookManager;
import com.thehollow.managers.PlayerPsychManager;
import com.thehollow.managers.RitualAndWorldManager;
import org.bukkit.Bukkit;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitRunnable;

public class TheHollowPlugin extends JavaPlugin {

    private int hollowLevel = 1;
    private boolean cursedMode = false;
    private boolean subtleBlockEditAllowed = true;
    private boolean bedNightmaresAllowed = true;

    private PlayerPsychManager psychManager;
    private LoreBookManager bookManager;
    private RitualAndWorldManager worldManager;
    private NightmareAnomalyEngine anomalyEngine;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        this.hollowLevel = getConfig().getInt("nivel-inicial", 1);
        this.cursedMode = getConfig().getBoolean("modo-maldito-inicial", false);
        this.subtleBlockEditAllowed = getConfig().getBoolean("permitir-alteracao-blocos-sutil", true);
        this.bedNightmaresAllowed = getConfig().getBoolean("permitir-pesadelos-cama", true);

        int autoEscalateMinutes = Math.max(5, getConfig().getInt("escalada-automatica-minutos", 15));
        int cycleSeconds = Math.max(8, getConfig().getInt("intervalo-anomalias-segundos", 16));

        this.psychManager = new PlayerPsychManager();
        this.bookManager = new LoreBookManager();
        this.worldManager = new RitualAndWorldManager(this, bookManager, psychManager);
        this.anomalyEngine = new NightmareAnomalyEngine(this, psychManager, worldManager, bookManager);

        Bukkit.getPluginManager().registerEvents(
                new HollowEventListener(this, psychManager, worldManager, anomalyEngine),
                this
        );

        HollowCommand hollowCommand = new HollowCommand(this, psychManager, worldManager, bookManager, anomalyEngine);
        if (getCommand("hollow") != null) {
            getCommand("hollow").setExecutor(hollowCommand);
            getCommand("hollow").setTabCompleter(hollowCommand);
        }

        // Loop 1: Atualizacao de paranoia e isolamento a cada 10s
        new BukkitRunnable() {
            @Override
            public void run() {
                psychManager.updateAllPlayers(cursedMode);
            }
        }.runTaskTimer(this, 20L * 10, 20L * 10);

        // Loop 2: Motor principal das 50 anomalias
        new BukkitRunnable() {
            @Override
            public void run() {
                anomalyEngine.runCycle();
            }
        }.runTaskTimer(this, 20L * 15, 20L * cycleSeconds);

        // Loop 3: Escalada progressiva de nivel com o tempo de sessao
        new BukkitRunnable() {
            @Override
            public void run() {
                if (!Bukkit.getOnlinePlayers().isEmpty() && hollowLevel > 0 && hollowLevel < 5) {
                    hollowLevel++;
                }
            }
        }.runTaskTimer(this, 20L * 60 * autoEscalateMinutes, 20L * 60 * autoEscalateMinutes);

        getLogger().info("TheHollow Nightmare Ultimato ativado silenciosamente.");
    }

    public int getHollowLevel() {
        return hollowLevel;
    }

    public void setHollowLevel(int hollowLevel) {
        this.hollowLevel = hollowLevel;
    }

    public boolean isCursedMode() {
        return cursedMode;
    }

    public void setCursedMode(boolean cursedMode) {
        this.cursedMode = cursedMode;
    }

    public boolean isSubtleBlockEditAllowed() {
        return subtleBlockEditAllowed;
    }

    public boolean isBedNightmaresAllowed() {
        return bedNightmaresAllowed;
    }
}
