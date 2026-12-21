package br.mush.doom;

import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

public final class DoomNetwork {
    private static final String VERSION = "1";
    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(new ResourceLocation(DoomMaskMod.MOD_ID, "main"), () -> VERSION, VERSION::equals, VERSION::equals);
    private static int id;
    public static void register() { CHANNEL.messageBuilder(AbilityPacket.class, id++).encoder(AbilityPacket::encode).decoder(AbilityPacket::decode).consumerMainThread(AbilityPacket::handle).add(); }
    public static void sendAbility(int ability) { CHANNEL.sendToServer(new AbilityPacket(ability)); }
}
