package com.example.shareddeath;

import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.plugin.java.JavaPlugin;

public class SharedDeath extends JavaPlugin implements Listener {

    private boolean enabledShare = true;
    // 다른 사람을 죽일 때 이벤트가 또 발생해서 무한 반복되는 것을 막는 플래그
    private boolean killing = false;

    @Override
    public void onEnable() {
        getServer().getPluginManager().registerEvents(this, this);
        getLogger().info("SharedDeath 활성화");
    }

    @EventHandler
    public void onDeath(PlayerDeathEvent e) {
        if (!enabledShare || killing) return;
        killing = true;
        try {
            Player dead = e.getEntity();
            Bukkit.broadcastMessage("§c" + dead.getName() + " 님이 사망해서 모두 함께 죽습니다!");
            for (Player p : Bukkit.getOnlinePlayers()) {
                if (p.equals(dead) || p.isDead()) continue;
                GameMode gm = p.getGameMode();
                if (gm != GameMode.SURVIVAL && gm != GameMode.ADVENTURE) continue;
                p.setHealth(0);
            }
        } finally {
            killing = false;
        }
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!command.getName().equalsIgnoreCase("shareddeath")) return false;
        if (args.length != 1) {
            sender.sendMessage("§e사용법: /shareddeath <on|off>");
            return true;
        }
        if (args[0].equalsIgnoreCase("on")) {
            enabledShare = true;
            sender.sendMessage("§a연대 사망 ON");
        } else if (args[0].equalsIgnoreCase("off")) {
            enabledShare = false;
            sender.sendMessage("§c연대 사망 OFF");
        } else {
            sender.sendMessage("§e사용법: /shareddeath <on|off>");
        }
        return true;
    }
}
