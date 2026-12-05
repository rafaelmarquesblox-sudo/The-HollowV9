package com.thehollow.commands;

import com.thehollow.TheHollowPlugin;
import com.thehollow.ai.NightmareAnomalyEngine;
import com.thehollow.managers.LoreBookManager;
import com.thehollow.managers.PlayerPsychManager;
import com.thehollow.managers.RitualAndWorldManager;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class HollowCommand implements CommandExecutor, TabCompleter {

    private final TheHollowPlugin plugin;
    private final PlayerPsychManager psychManager;
    private final RitualAndWorldManager worldManager;
    private final LoreBookManager bookManager;
    private final NightmareAnomalyEngine engine;

    public HollowCommand(TheHollowPlugin plugin,
                         PlayerPsychManager psychManager,
                         RitualAndWorldManager worldManager,
                         LoreBookManager bookManager,
                         NightmareAnomalyEngine engine) {
        this.plugin = plugin;
        this.psychManager = psychManager;
        this.worldManager = worldManager;
        this.bookManager = bookManager;
        this.engine = engine;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!sender.hasPermission("hollow.admin")) {
            sender.sendMessage("§cComando desconhecido.");
            return true;
        }

        if (args.length == 0 || args[0].equalsIgnoreCase("status")) {
            sender.sendMessage("§8[§4TheHollow Ultimato§8] §7Nivel: §c" + plugin.getHollowLevel()
                    + "§7/6 §8| §7Modo Maldito: " + (plugin.isCursedMode() ? "§4ATIVO" : "§7Inativo"));
            if (sender instanceof Player p) {
                sender.sendMessage("§7Sua paranoia atual: §c" + psychManager.getParanoia(p.getUniqueId()) + "%");
            }
            return true;
        }

        String sub = args[0].toLowerCase(Locale.ROOT);
        switch (sub) {
            case "level" -> {
                if (args.length < 2) {
                    sender.sendMessage("§cUso: /hollow level <0-6>");
                    return true;
                }
                try {
                    int lvl = Integer.parseInt(args[1]);
                    lvl = Math.max(0, Math.min(6, lvl));
                    plugin.setHollowLevel(lvl);
                    plugin.setCursedMode(lvl >= 6);
                    sender.sendMessage("§8[§4TheHollow Ultimato§8] §7Nivel ajustado para §c" + lvl);
                } catch (NumberFormatException e) {
                    sender.sendMessage("§cUse um numero de 0 a 6.");
                }
            }
            case "cursed" -> {
                boolean next = !plugin.isCursedMode();
                plugin.setCursedMode(next);
                if (next) plugin.setHollowLevel(6);
                sender.sendMessage("§8[§4TheHollow Ultimato§8] §7Modo Maldito: " + (next ? "§4ATIVADO" : "§aDESATIVADO"));
            }
            case "paranoia" -> {
                if (args.length < 3) {
                    sender.sendMessage("§cUso: /hollow paranoia <jogador> <0-100>");
                    return true;
                }
                Player target = Bukkit.getPlayer(args[1]);
                if (target == null) {
                    sender.sendMessage("§cJogador nao encontrado.");
                    return true;
                }
                try {
                    int val = Integer.parseInt(args[2]);
                    psychManager.setParanoia(target.getUniqueId(), val);
                    sender.sendMessage("§8[§4TheHollow Ultimato§8] §7Paranoia de §f" + target.getName() + " §7definida para §c" + psychManager.getParanoia(target.getUniqueId()) + "%");
                } catch (NumberFormatException e) {
                    sender.sendMessage("§cUse um valor de 0 a 100.");
                }
            }
            case "pyramid" -> {
                if (!(sender instanceof Player p)) {
                    sender.sendMessage("§cApenas jogadores podem gerar piramides.");
                    return true;
                }
                boolean big = args.length >= 2 && args[1].equalsIgnoreCase("grande");
                worldManager.buildAnomalousPyramid(p, big || plugin.isCursedMode());
                sender.sendMessage("§8[§4TheHollow Ultimato§8] §7Piramide anomala gerada nos arredores.");
            }
            case "book" -> {
                if (!(sender instanceof Player p)) {
                    sender.sendMessage("§cApenas jogadores podem receber livros.");
                    return true;
                }
                p.getInventory().addItem(bookManager.createCrypticBook());
                sender.sendMessage("§8[§4TheHollow Ultimato§8] §7Registro perdido adicionado.");
            }
            case "list" -> {
                sender.sendMessage("§8[§4TheHollow Ultimato§8] §750 eventos disponiveis:");
                sender.sendMessage("§7" + String.join("§8, §7", NightmareAnomalyEngine.ALL_EVENTS));
            }
            case "event" -> {
                if (args.length < 2) {
                    sender.sendMessage("§cUso: /hollow event <nome|1-50> [jogador]");
                    return true;
                }
                Player target = (args.length >= 3) ? Bukkit.getPlayer(args[2]) : (sender instanceof Player pl ? pl : null);
                if (target == null) {
                    sender.sendMessage("§cJogador nao encontrado.");
                    return true;
                }

                String evName = args[1];
                try {
                    int idx = Integer.parseInt(evName) - 1;
                    if (idx >= 0 && idx < NightmareAnomalyEngine.ALL_EVENTS.size()) {
                        evName = NightmareAnomalyEngine.ALL_EVENTS.get(idx);
                    }
                } catch (NumberFormatException ignored) {
                }

                if (engine.triggerNamedEvent(target, evName)) {
                    sender.sendMessage("§8[§4TheHollow Ultimato§8] §7Evento §f" + evName + " §7disparado em §f" + target.getName());
                } else {
                    sender.sendMessage("§cEvento desconhecido. Use /hollow list para ver todos.");
                }
            }
            default -> sender.sendMessage("§cUso: /hollow <status|level|cursed|paranoia|event|pyramid|book|list>");
        }
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        List<String> out = new ArrayList<>();
        if (!sender.hasPermission("hollow.admin")) return out;

        if (args.length == 1) {
            for (String s : List.of("status", "level", "cursed", "paranoia", "event", "pyramid", "book", "list")) {
                if (s.startsWith(args[0].toLowerCase(Locale.ROOT))) out.add(s);
            }
        } else if (args.length == 2 && args[0].equalsIgnoreCase("event")) {
            for (String ev : NightmareAnomalyEngine.ALL_EVENTS) {
                if (ev.startsWith(args[1].toLowerCase(Locale.ROOT))) out.add(ev);
            }
        } else if (args.length == 2 && args[0].equalsIgnoreCase("pyramid")) {
            out.add("normal");
            out.add("grande");
        } else if (args.length == 3 && args[0].equalsIgnoreCase("event")) {
            for (Player p : Bukkit.getOnlinePlayers()) {
                out.add(p.getName());
            }
        }
        return out;
    }
}
