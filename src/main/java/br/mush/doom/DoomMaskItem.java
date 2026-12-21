package br.mush.doom;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import java.util.List;

public class DoomMaskItem extends Item {
    public DoomMaskItem(Properties properties) { super(properties); }
    @Override public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide) {
            player.getPersistentData().putBoolean("doom_mask_active", true);
            player.getAbilities().mayfly = true;
            player.onUpdateAbilities();
            player.displayClientMessage(Component.literal("A máscara reconhece seu novo soberano.").withStyle(ChatFormatting.DARK_GREEN, ChatFormatting.BOLD), true);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }
    @Override public void appendHoverText(ItemStack stack, Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.literal("Equipável: segure na mão e use para despertar.").withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.literal("Q / R / F / G / V: poderes • Espaço: voar").withStyle(ChatFormatting.DARK_GREEN));
        tooltip.add(Component.literal("Mortos próximos podem erguer-se como sentinelas.").withStyle(ChatFormatting.DARK_PURPLE));
    }
}
