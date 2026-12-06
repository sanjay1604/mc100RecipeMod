package com.sriks.hundredrecipes;

import com.mojang.logging.LogUtils;
import com.mojang.serialization.Codec;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraftforge.common.loot.IGlobalLootModifier;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import org.slf4j.Logger;

// The value here must match the mod_id in gradle.properties / mods.toml
@Mod(HundredRecipesMod.MODID)
public class HundredRecipesMod
{
    public static final String MODID = "hundredrecipes";
    public static final Logger LOGGER = LogUtils.getLogger();

    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, MODID);
    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, MODID);

    public static final RegistryObject<Item> BONITO_FLAKES = ITEMS.register("bonito_flakes",
            BonitoFlakesItem::new);

    public static final RegistryObject<Item> MATCHA = ITEMS.register("matcha",
            () -> new Item(new Item.Properties()));

    public static final RegistryObject<Item> ANIMAL_RENNET = ITEMS.register("animal_rennet",
            () -> new Item(new Item.Properties()));

    public static final RegistryObject<Item> CHEESE = ITEMS.register("cheese",
            // Same food values as raw cod: 2 hunger, 0.1 saturation modifier
            () -> new Item(new Item.Properties().food(new FoodProperties.Builder().nutrition(2).saturationMod(0.1f).build())));

    public static final RegistryObject<Item> BOILING_WATER_BUCKET = ITEMS.register("boiling_water_bucket",
            // The empty bucket comes back when this is used up in a crafting recipe
            () -> new Item(new Item.Properties().stacksTo(1).craftRemainder(Items.BUCKET)));

    public static final RegistryObject<Item> MATCHA_LATTE = ITEMS.register("matcha_latte",
            MatchaLatteItem::new);

    // 6 drumsticks = 12 hunger points. Saturation modifier 0.6 matches vanilla cooked chicken.
    public static final RegistryObject<Item> CHICKEN_KEBAB = ITEMS.register("chicken_kebab",
            () -> new Item(new Item.Properties().food(new FoodProperties.Builder().nutrition(12).saturationMod(0.6f).build())));

    public static final DeferredRegister<RecipeSerializer<?>> RECIPE_SERIALIZERS =
            DeferredRegister.create(ForgeRegistries.RECIPE_SERIALIZERS, MODID);
    public static final RegistryObject<RecipeSerializer<ExactGridRecipe>> EXACT_GRID_SERIALIZER =
            RECIPE_SERIALIZERS.register("exact_grid", ExactGridRecipe.Serializer::new);

    public static final DeferredRegister<Codec<? extends IGlobalLootModifier>> LOOT_MODIFIERS =
            DeferredRegister.create(ForgeRegistries.Keys.GLOBAL_LOOT_MODIFIER_SERIALIZERS, MODID);
    public static final RegistryObject<Codec<? extends IGlobalLootModifier>> ADD_ITEM_LOOT_MODIFIER =
            LOOT_MODIFIERS.register("add_item", () -> AddItemLootModifier.CODEC);

    public static final RegistryObject<CreativeModeTab> MAIN_TAB = CREATIVE_MODE_TABS.register("main_tab",
            () -> CreativeModeTab.builder()
                    .withTabsBefore(CreativeModeTabs.COMBAT)
                    .title(net.minecraft.network.chat.Component.translatable("itemGroup." + MODID))
                    .icon(() -> BONITO_FLAKES.get().getDefaultInstance())
                    .displayItems((parameters, output) -> {
                        output.accept(BONITO_FLAKES.get());
                        output.accept(MATCHA.get());
                        output.accept(ANIMAL_RENNET.get());
                        output.accept(CHEESE.get());
                        output.accept(BOILING_WATER_BUCKET.get());
                        output.accept(MATCHA_LATTE.get());
                        output.accept(CHICKEN_KEBAB.get());
                    })
                    .build());

    public HundredRecipesMod(FMLJavaModLoadingContext context)
    {
        IEventBus modEventBus = context.getModEventBus();
        modEventBus.addListener(this::commonSetup);
        ITEMS.register(modEventBus);
        LOOT_MODIFIERS.register(modEventBus);
        RECIPE_SERIALIZERS.register(modEventBus);
        CREATIVE_MODE_TABS.register(modEventBus);
    }

    private void commonSetup(final FMLCommonSetupEvent event)
    {
        LOGGER.info("Hundred Recipes: common setup");
    }
}
