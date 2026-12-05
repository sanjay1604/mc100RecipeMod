package com.sriks.hundredrecipes;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.entity.living.LivingDropsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** A baby cow, goat or sheep always drops 1 Animal Rennet when it dies (any cause of death). */
@Mod.EventBusSubscriber(modid = HundredRecipesMod.MODID)
public class RennetDropHandler
{
    @SubscribeEvent
    public static void onLivingDrops(LivingDropsEvent event)
    {
        LivingEntity entity = event.getEntity();
        if (entity.level().isClientSide || !entity.isBaby())
            return;

        EntityType<?> type = entity.getType();
        if (type == EntityType.COW || type == EntityType.GOAT || type == EntityType.SHEEP)
        {
            event.getDrops().add(new ItemEntity(entity.level(), entity.getX(), entity.getY(), entity.getZ(),
                    new ItemStack(HundredRecipesMod.ANIMAL_RENNET.get())));
            HundredRecipesMod.LOGGER.debug("Dropped animal rennet for baby {}", type);
        }
    }
}
