package br.mush.doom;

import net.minecraft.client.KeyMapping;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.client.event.RenderGuiOverlayEvent;
import net.minecraftforge.client.gui.overlay.VanillaGuiOverlay;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.lwjgl.glfw.GLFW;

@Mod.EventBusSubscriber(modid=DoomMaskMod.MOD_ID, value=Dist.CLIENT, bus=Mod.EventBusSubscriber.Bus.MOD)
class DoomClient {
    private static final KeyMapping[] KEYS = new KeyMapping[5];
    private static int distortionTicks;
    private static int distortionStyle;
    private static long distortionSeed;
    static void triggerDistortion(int style) { distortionStyle=style; distortionTicks=style==4?24:style==3?14:10; distortionSeed=System.nanoTime(); }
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
            if(distortionTicks>0)distortionTicks--;
            for(int i=0;i<KEYS.length;i++)if(KEYS[i]!=null&&KEYS[i].consumeClick()) { triggerDistortion(i); DoomNetwork.sendAbility(i); }
        }
    }

    @Mod.EventBusSubscriber(modid=DoomMaskMod.MOD_ID,value=Dist.CLIENT)
    static class ScreenEffects {
        @SubscribeEvent static void render(RenderGuiOverlayEvent.Post event) {
            if(distortionTicks<=0 || event.getOverlay()!=VanillaGuiOverlay.CROSSHAIR.type()) return;
            var gui=event.getGuiGraphics();
            int w=event.getWindow().getGuiScaledWidth(), h=event.getWindow().getGuiScaledHeight();
            float fade=Math.min(1f,distortionTicks/5f);
            int alpha=(int)(30*fade);
            gui.fill(0,0,w,h,(alpha<<24)|0x001008);
            int edge=(int)(74*fade);
            gui.fill(0,0,w,Math.max(1,h/12),(edge<<24)|0x000501);
            gui.fill(0,h-Math.max(1,h/12),w,h,(edge<<24)|0x000501);
            gui.fill(0,0,Math.max(1,w/36),h,(edge<<24)|0x000501);
            gui.fill(w-Math.max(1,w/36),0,w,h,(edge<<24)|0x000501);
            long frame=System.nanoTime()/12_000_000L+distortionSeed;
            int bands=distortionStyle==4?5:2;
            for(int i=0;i<bands;i++) {
                int y=(int)Math.floorMod(frame*7+i*53,h);
                int height=1+(i%2);
                int x=(int)Math.floorMod(frame*(i+3)+i*19,w/5+1);
                gui.fill(x,y,Math.min(w,x+w/3),Math.min(h,y+height),(int)(0x5500ff25L));
            }
            int pulse=(int)(Math.sin(frame*.7)*2);
            gui.fill(w/2-22+pulse,h/2-10,w/2-19+pulse,h/2+10,0x9900ff32);
            gui.fill(w/2+19-pulse,h/2-10,w/2+22-pulse,h/2+10,0x9900ff32);
        }
    }
}
