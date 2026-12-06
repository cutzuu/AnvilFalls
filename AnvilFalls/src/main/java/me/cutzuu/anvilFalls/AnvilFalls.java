package me.cutzuu.anvilFalls;

import org.bukkit.*;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.FallingBlock;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityChangeBlockEvent;
import org.bukkit.event.entity.ItemSpawnEvent;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.Random;

public final class AnvilFalls extends JavaPlugin implements Listener
{
    @Override
    public void onEnable()
    {
        getServer().getPluginManager().registerEvents(this, this);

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
                            while (cycle<200)
                            {
                                Location loc = entity.getLocation();

                                Random random = new Random();
                                int height;
                                if (world.getEnvironment() == World.Environment.NETHER) height = random.nextInt(70, 122);
                                else height = random.nextInt(170, 220);
                                loc.setY(height);

                                if (loc.getBlock().getType() == Material.AIR)
                                {
                                    int a = random.nextInt(-50,50);
                                    int c = random.nextInt(-50,50);
                                    loc.setX(loc.x()+a);
                                    loc.setZ(loc.z()+c);
                                    world.setType(loc, Material.ANVIL);
                                    cycle++;
                                }
                                else if (loc.getBlock().getType() == Material.ANVIL) world.setType(loc, Material.AIR);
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
}
