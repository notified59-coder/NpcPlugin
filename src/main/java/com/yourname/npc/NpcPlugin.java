package com.yourname.npc;

import com.github.retrooper.packetevents.PacketEvents;
import com.github.retrooper.packetevents.protocol.entity.type.EntityTypes;
import com.github.retrooper.packetevents.protocol.player.GameMode;
import com.github.retrooper.packetevents.protocol.player.UserProfile;
import com.github.retrooper.packetevents.protocol.world.Location;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerPlayerInfoUpdate;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerSpawnEntity;
import net.kyori.adventure.text.Component;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.Optional;
import java.util.UUID;

public class NpcPlugin extends JavaPlugin {

    private int nextEntityId = 1_000_000; // fake IDs, kept high to avoid clashing with real entities

    @Override
    public void onEnable() {
        getLogger().info("NpcPlugin enabled! PacketEvents version: "
                + PacketEvents.getAPI().getVersion());

        getCommand("hello").setExecutor((sender, command, label, args) -> {
            sender.sendMessage(Component.text("Hello from my plugin!"));
            return true;
        });

        getCommand("npcspawn").setExecutor((sender, command, label, args) -> {
            if (!(sender instanceof Player player)) {
                sender.sendMessage(Component.text("Only players can use this."));
                return true;
            }
            if (args.length < 1 || args[0].length() > 16) {
                player.sendMessage(Component.text("Usage: /npcspawn <name> (max 16 characters)"));
                return true;
            }
            spawnNpc(player, args[0]);
            player.sendMessage(Component.text("NPC spawned!"));
            return true;
        });
    }

    private void spawnNpc(Player viewer, String name) {
        UUID uuid = UUID.randomUUID();
        int entityId = nextEntityId++;
        UserProfile profile = new UserProfile(uuid, name);
        var packets = PacketEvents.getAPI().getPlayerManager();

        // Packet 1: tell the client "a player named <name> exists" (not shown in tab list)
        var info = new WrapperPlayServerPlayerInfoUpdate.PlayerInfo(
                profile, false, 0, GameMode.SURVIVAL, Component.text(name), null);
        packets.sendPacket(viewer, new WrapperPlayServerPlayerInfoUpdate(
                WrapperPlayServerPlayerInfoUpdate.Action.ADD_PLAYER, info));

        // Packet 2: spawn that player's body at your position
        org.bukkit.Location here = viewer.getLocation();
        Location loc = new Location(here.getX(), here.getY(), here.getZ(), here.getYaw(), here.getPitch());
        packets.sendPacket(viewer, new WrapperPlayServerSpawnEntity(
                entityId, Optional.of(uuid), EntityTypes.PLAYER, loc, loc.getYaw(), 0, Optional.empty()));
    }
}
