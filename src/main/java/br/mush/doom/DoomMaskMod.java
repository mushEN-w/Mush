package br.mush.doom;

import net.minecraft.world.item.Item;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

@Mod(DoomMaskMod.MOD_ID)
public class DoomMaskMod {
    public static final String MOD_ID = "doom_mask";
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, MOD_ID);
    public static final RegistryObject<Item> MASK = ITEMS.register("mask_of_doom", () -> new DoomMaskItem(new Item.Properties().stacksTo(1).fireResistant()));
    public DoomMaskMod() {
        IEventBus bus = FMLJavaModLoadingContext.get().getModEventBus();
        ITEMS.register(bus);
        DoomNetwork.register();
    }
}
