package com.libra.kagune.client;

import com.libra.kagune.KaguneState;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.option.KeyBinding.Category;
import net.minecraft.client.util.InputUtil;
import net.minecraft.particle.DustParticleEffect;
import net.minecraft.util.math.Vec3d;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

public class KaguneClient implements ClientModInitializer {
    private static KeyBinding toggleKey;
    private static boolean localActive = false;

    // Màu đỏ thẫm đặc trưng của Rinkaku (RGB 0xAA0018)
    private static final DustParticleEffect RINKAKU_RED = new DustParticleEffect(0xAA0018, 1.1f);

    @Override
    public void onInitializeClient() {
        toggleKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
            "key.kaneki_kagune.toggle",
            InputUtil.Type.KEYSYM,
            GLFW.GLFW_KEY_R,
           Category.MISC
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.player == null || client.world == null) return;

            while (toggleKey.wasPressed()) {
                localActive = !localActive;client.player.sendMessage(Text.literal("[Kagune] " + (localActive ? "ON" : "OFF")), false);
                // ClientPlayNetworking.send(new KaguneState.TogglePayload());
            }

            if (localActive) {
                spawnFourRinkakuTails(client);
            }
        });
    }

    private void spawnFourRinkakuTails(MinecraftClient client) {
        var player = client.player;
        double yawRad = Math.toRadians(player.bodyYaw);
        Vec3d back = new Vec3d(Math.sin(yawRad), 0, -Math.cos(yawRad));
        Vec3d side = new Vec3d(-back.z, 0, back.x);
        double time = player.age * 0.15;

        // 4 góc tỏa ra của 4 đuôi Kaneki (2 trên, 2 dưới)
        double[] sideOffsets = {-0.75, -0.35, 0.35, 0.75};
        double[] heightOffsets = {1.3, 0.85, 0.85, 1.3};

        for (int tail = 0; tail < 4; tail++) {
            for (int seg = 1; seg <= 6; seg++) {
                double t = seg / 6.0;
                double sway = Math.sin(time + tail * 1.4 + t * 2.5) * 0.18;
                Vec3d pos = new Vec3d(player.getX(), player.getY(), player.getZ())
                    .add(0, heightOffsets[tail] + Math.sin(t * Math.PI) * 0.35, 0)
                    .add(back.multiply(0.35 + t * 1.65))
                    .add(side.multiply(sideOffsets[tail] * (0.4 + t * 1.35) + sway));

                // client.world.addParticle(RINKAKU_RED, true, true, pos.x, pos.y, pos.z, 0.0, 0.0, 0.0);
            }
        }
    }
}
