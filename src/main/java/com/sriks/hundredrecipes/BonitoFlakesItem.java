package com.sriks.hundredrecipes;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodData;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** Edible item that restores 0 hunger and exactly 0.1 saturation. */
public class BonitoFlakesItem extends Item
{
    private static final float SATURATION = 0.1f;

    public BonitoFlakesItem()
    {
        // Nutrition 0 so no hunger is restored; alwaysEat so it can be eaten when full.
        super(new Item.Properties().food(new FoodProperties.Builder().nutrition(0).saturationMod(0f).alwaysEat().build()));
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity)
    {
        ItemStack result = super.finishUsingItem(stack, level, entity);
        if (!level.isClientSide && entity instanceof ServerPlayer player)
        {
            FoodData food = player.getFoodData();
            // Saturation can never exceed the current food level.
            food.setSaturation(Math.min(food.getSaturationLevel() + SATURATION, (float) food.getFoodLevel()));
        }
        return result;
    }
}
