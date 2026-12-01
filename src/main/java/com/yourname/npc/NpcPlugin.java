package com.yourname.npc;

import com.github.retrooper.packetevents.PacketEvents;
import net.kyori.adventure.text.Component;
import org.bukkit.plugin.java.JavaPlugin;

public class NpcPlugin extends JavaPlugin {
    @Override
    public void onEnable() {
        getLogger().info("NpcPlugin enabled! PacketEvents version: "
                + PacketEvents.getAPI().getVersion());
        getCommand("hello").setExecutor((sender, command, label, args) -> {
            sender.sendMessage(Component.text("Hello from my plugin!"));
            return true;
        });
    }
}
