package me.cutzuu.anvilFalls;

import io.papermc.paper.event.block.BlockLockCheckEvent;
import org.bukkit.*;
import org.bukkit.block.Block;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.FallingBlock;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.*;
import org.bukkit.event.entity.EntityChangeBlockEvent;
import org.bukkit.event.entity.ItemSpawnEvent;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitRunnable;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public final class AnvilFalls extends JavaPlugin implements Listener
{
    @Override
    public void onEnable()
    {
        getServer().getPluginManager().registerEvents(this, this);
        getLogger().info("AnvilFalls enabled.");
        saveDefaultConfig();
        loadConfiguration();
        Global.quantity = this.getConfig().getInt("quantity");

        (new BukkitRunnable()
        {
            public void run()
            {
                for(World world : Bukkit.getWorlds())
                {
                    for(Entity entity : world.getEntities())
                    {
                        if (entity.getType() == EntityType.PLAYER)
                        {
                            int cycle = 0;
                            while (cycle<Global.quantity)
                            {
                                Location loc = entity.getLocation();

                                Random random = new Random();
                                int height;
                                if (world.getEnvironment() == World.Environment.NETHER)
                                {
                                    height = random.nextInt(70, 122);
                                    Chunk chunk = entity.getChunk();
                                    // Collect all blocks of this type in deterministic order
                                    List<Block> matches = new ArrayList<>();
                                    for (int yLevel = 69; yLevel < 123; yLevel++)
                                    {
                                        for (int xLevel = 0; xLevel < 16; xLevel++)
                                        {
                                            for (int zLevel = 0; zLevel < 16; zLevel++)
                                            {
                                                Block b = chunk.getBlock(xLevel, yLevel, zLevel);
                                                if (Tag.ANVIL.isTagged(b.getType())) b.setType(Material.AIR);
                                            }
                                        }
                                    }
                                }
                                else height = random.nextInt(170, 220);
                                int a = random.nextInt(-50,50);
                                int c = random.nextInt(-50,50);
                                loc.setX(loc.x()+a);
                                loc.setZ(loc.z()+c);
                                loc.setY(height);

                                if (loc.getBlock().getType() == Material.AIR)
                                {
                                    world.setType(loc, Material.ANVIL);
                                    cycle++;
                                }
                            }
                        }
                    }
                }
            }
        }).runTaskTimer(this, 0L, 10);
        // 36000 = 30 min
        // 2400 = 2 min
        // 600 = 30 sec
        // 100 = 5 sec
        // 20 = 1 sec
    }

    public static class Global
    {
        public static int quantity;
    }
    @EventHandler
    public void one(ItemSpawnEvent e)
    {
        if (Tag.ANVIL.isTagged(e.getEntity().getItemStack().getType())) e.getEntity().remove();
    }

    @EventHandler
    public void two(EntityChangeBlockEvent e)
    {
        if (!(e.getEntity() instanceof FallingBlock fb)) return;

        Material type = fb.getBlockData().getMaterial();
        if (!Tag.ANVIL.isTagged(type)) return;
        if (e.getTo() != type) return;

        Location loc = e.getBlock().getLocation();

        Bukkit.getScheduler().runTask(this, () -> loc.getWorld().setType(loc, Material.AIR));
    }

    private void loadConfiguration()
    {
        Global.quantity = this.getConfig().getInt("quantity");
    }

    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, String[] args)
    {
        if (args.length == 0)
        {
            sender.sendMessage("§eUsage: /anvilfalls reload");
            return true;
        }

        if (args[0].equalsIgnoreCase("reload"))
        {
            if (sender.hasPermission("anvilfalls.reload"))
            {
                reloadConfig();
                loadConfiguration();
                sender.sendMessage("§7[§6AnvilFalls§7] §aConfig reloaded.");
            }
            else sender.sendMessage("§cYou don't have permission to do that.");
            return true;
        }

        sender.sendMessage("§cUnknown subcommand.");
        return true;
    }
}
