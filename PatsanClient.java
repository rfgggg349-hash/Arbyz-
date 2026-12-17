package ua.patsan;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.Minecraft;

public class PatsanClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        var phoneKey = net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper.registerKeyBinding(
            new net.minecraft.client.KeyMapping("key.patsan.phone", org.lwjgl.glfw.GLFW.GLFW_KEY_M, net.minecraft.client.KeyMapping.Category.MISC));
        net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            while (phoneKey.consumeClick())
                if (mc.player != null && mc.screen == null) net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking.send(new PhonePacket());
        });
        net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback.EVENT.register((stack, context, type, lines) -> {
            for (int i = 0; i < Menus.LOOT.length; i++)
                if (stack.is(Menus.LOOT[i])) lines.add(net.minecraft.network.chat.Component.literal("Ломбард: " + Menus.PRICES[i] + "$"));
            var extra = new net.minecraft.world.item.Item[]{PatsanMod.WIRE, PatsanMod.MASK, PatsanMod.MASK_GP, PatsanMod.MASK_PMK, PatsanMod.MASK_RARE};
            int[] cost = {25, 150, 200, 350, 900};
            for (int i = 0; i < extra.length; i++)
                if (stack.is(extra[i])) lines.add(net.minecraft.network.chat.Component.literal("Ломбард: " + cost[i] + "$"));
        });
        HudElementRegistry.addLast(PatsanMod.id("money"), (g, delta) -> {
            var mc = Minecraft.getInstance();
            if (mc.player == null || mc.options.hideGui) return;
            String text = "Деньги: " + mc.player.getAttachedOrElse(PatsanMod.MONEY, 200);
            int x = g.guiWidth() - mc.font.width(text) - 6, y = g.guiHeight() - 14;
            g.drawString(mc.font, text, x, y, 0xFFFFD54F);
        });
    }
}
