package br.mush.doom;

import net.minecraft.client.KeyMapping;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.lwjgl.glfw.GLFW;

@Mod.EventBusSubscriber(modid=DoomMaskMod.MOD_ID, value=Dist.CLIENT, bus=Mod.EventBusSubscriber.Bus.MOD)
class DoomClient {
    private static final KeyMapping[] KEYS = new KeyMapping[5];
    @SubscribeEvent static void register(RegisterKeyMappingsEvent e) {
        KEYS[0]=new KeyMapping("key.doom_mask.repulse",GLFW.GLFW_KEY_Q,"key.categories.doom_mask");
        KEYS[1]=new KeyMapping("key.doom_mask.raise_dead",GLFW.GLFW_KEY_R,"key.categories.doom_mask");
        KEYS[2]=new KeyMapping("key.doom_mask.arcane_bolt",GLFW.GLFW_KEY_F,"key.categories.doom_mask");
        KEYS[3]=new KeyMapping("key.doom_mask.flight_burst",GLFW.GLFW_KEY_G,"key.categories.doom_mask");
        KEYS[4]=new KeyMapping("key.doom_mask.doomstorm",GLFW.GLFW_KEY_V,"key.categories.doom_mask");
        for(KeyMapping key:KEYS)e.register(key);
    }
    @Mod.EventBusSubscriber(modid=DoomMaskMod.MOD_ID,value=Dist.CLIENT)
    static class Input {
        @SubscribeEvent static void tick(TickEvent.ClientTickEvent e) {
            if(e.phase!=TickEvent.Phase.END)return;
            for(int i=0;i<KEYS.length;i++)if(KEYS[i]!=null&&KEYS[i].consumeClick())DoomNetwork.sendAbility(i);
        }
    }
}
