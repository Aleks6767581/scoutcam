package dev.scoutcam;

import com.mojang.authlib.GameProfile;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.player.RemotePlayer;
import net.minecraft.world.entity.player.Input;
import net.minecraft.world.phys.Vec3;

import java.util.UUID;

/**
 * Spectator-style freecam. A detached client-side entity becomes the camera entity, so the
 * real player stays where it is (and is rendered in the world) while you fly around.
 */
public final class Freecam {
    private static boolean active;
    private static RemotePlayer cam;
    private static Vec3 pos = Vec3.ZERO;
    private static Vec3 prevPos = Vec3.ZERO;

    private Freecam() {}

    public static boolean isActive() {
        return active;
    }

    public static void toggle() {
        if (active) disable(); else enable();
    }

    public static void enable() {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        ClientLevel level = mc.level;
        if (player == null || level == null) return;

        cam = new RemotePlayer(level, new GameProfile(UUID.randomUUID(), "ScoutCam"));
        pos = player.getEyePosition();
        prevPos = pos;
        cam.setPos(pos.x, pos.y - cam.getEyeHeight(), pos.z);
        cam.setYRot(player.getYRot());
        cam.setXRot(player.getXRot());
        cam.yRotO = cam.getYRot();
        cam.xRotO = cam.getXRot();
        cam.setInvisible(true);
        cam.noPhysics = true;

        mc.setCameraEntity(cam);
        active = true;
        mc.gui.setOverlayMessage(net.minecraft.network.chat.Component.translatable("scoutcam.freecam.on"), false);
    }

    public static void disable() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player != null) mc.setCameraEntity(mc.player);
        cam = null;
        active = false;
        if (mc.gui != null) {
            mc.gui.setOverlayMessage(net.minecraft.network.chat.Component.translatable("scoutcam.freecam.off"), false);
        }
    }

    /** Called every client tick. */
    public static void tick(Minecraft mc) {
        if (!active) return;
        if (mc.player == null || mc.level == null || cam == null) {
            active = false;
            cam = null;
            return;
        }

        // Real mouse look rotates the real player; mirror that rotation onto the camera,
        // then keep the real player's body where it was (see KeyboardInputMixin for movement).
        float yaw = mc.player.getYRot();
        float pitch = mc.player.getXRot();

        // Read raw key state (the player's own input is zeroed by the mixin while active).
        var o = mc.options;
        double forward = (o.keyUp.isDown() ? 1 : 0) - (o.keyDown.isDown() ? 1 : 0);
        double strafe = (o.keyLeft.isDown() ? 1 : 0) - (o.keyRight.isDown() ? 1 : 0);
        double vertical = (o.keyJump.isDown() ? 1 : 0) - (o.keyShift.isDown() ? 1 : 0);

        double speed = Config.INSTANCE.freecamSpeed * (o.keySprint.isDown() ? 2.5 : 1.0);

        double yawRad = Math.toRadians(yaw);
        double pitchRad = Math.toRadians(pitch);
        // Forward follows where you look (including pitch), like spectator mode.
        Vec3 look = new Vec3(
                -Math.sin(yawRad) * Math.cos(pitchRad),
                -Math.sin(pitchRad),
                Math.cos(yawRad) * Math.cos(pitchRad));
        Vec3 right = new Vec3(-Math.cos(yawRad), 0, -Math.sin(yawRad));

        Vec3 move = look.scale(forward).add(right.scale(-strafe)).add(0, vertical, 0);
        if (move.lengthSqr() > 1.0E-6) move = move.normalize().scale(speed);

        prevPos = pos;
        pos = pos.add(move);

        cam.xo = prevPos.x;
        cam.yo = prevPos.y - cam.getEyeHeight();
        cam.zo = prevPos.z;
        cam.xOld = cam.xo;
        cam.yOld = cam.yo;
        cam.zOld = cam.zo;
        cam.setPos(pos.x, pos.y - cam.getEyeHeight(), pos.z);
        cam.yRotO = cam.getYRot();
        cam.xRotO = cam.getXRot();
        cam.setYRot(yaw);
        cam.setXRot(pitch);
        cam.yHeadRot = yaw;
        cam.yHeadRotO = yaw;
    }

    /** Position the ESP should measure from (camera when freecamming, else the player). */
    public static Vec3 origin(Minecraft mc) {
        if (active) return pos;
        return mc.player != null ? mc.player.getEyePosition() : Vec3.ZERO;
    }

    /** Unused helper kept for the mixin's benefit. */
    public static Input emptyInput() {
        return Input.EMPTY;
    }
}
