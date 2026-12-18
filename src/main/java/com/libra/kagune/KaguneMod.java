package com.libra.kagune;

import com.libra.kagune.item.KanekiKaguneItem;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.item.Item;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

public class KaguneMod implements ModInitializer {
    public static final String MOD_ID = "kaneki_kagune";

    public static final RegistryKey<Item> KANEKI_KAGUNE_KEY =
        RegistryKey.of(RegistryKeys.ITEM, Identifier.of(MOD_ID, "kaneki_kagune"));

    public static final Item KANEKI_KAGUNE = Registry.register(
        Registries.ITEM,
        KANEKI_KAGUNE_KEY,
        new KanekiKaguneItem(new Item.Settings().registryKey(KANEKI_KAGUNE_KEY).maxCount(1))
    );

    @Override
    public void onInitialize() {
        // Đăng ký gói tin phím R
        PayloadTypeRegistry.playC2S().register(KaguneState.TogglePayload.ID, KaguneState.TogglePayload.CODEC);

        ServerPlayNetworking.registerGlobalReceiver(KaguneState.TogglePayload.ID, (payload, context) -> {
            ServerPlayerEntity player = context.player();
            context.server().execute(() -> {
                boolean active = KaguneState.toggle(player.getUuid());
                if (active) {
                    player.sendMessage(Text.literal("§c§lKagune đã kích hoạt!"), true);
                   player.getEntityWorld().playSound(null, player.getBlockPos(), SoundEvents.ENTITY_ENDER_DRAGON_GROWL, SoundCategory.PLAYERS, 0.5f, 1.8f);
                } else {
                    player.sendMessage(Text.literal("§7Kagune đã thu hồi."), true);
                    player.getEntityWorld().playSound(null, player.getBlockPos(), SoundEvents.ENTITY_ITEM_PICKUP, SoundCategory.PLAYERS, 0.6f, 0.5f);
                }
            });
        });

        // Buff thụ động mỗi giây khi đang bật Kagune
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            if (server.getTicks() % 20 != 0) return;
            for (ServerPlayerEntity player : server.getPlayerManager().getPlayerList()) {
                if (KaguneState.isActive(player.getUuid())) {
                    player.addStatusEffect(new StatusEffectInstance(StatusEffects.SPEED, 40, 1, false, false, false));
                    player.addStatusEffect(new StatusEffectInstance(StatusEffects.JUMP_BOOST, 40, 0, false, false, false));
                    player.addStatusEffect(new StatusEffectInstance(StatusEffects.REGENERATION, 40, 0, false, false, false));
                }
            }
        });
    }
}
