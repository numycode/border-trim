package com.bordertrim.mixin;

import com.bordertrim.BorderTrim;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.protocol.game.ClientboundLevelChunkWithLightPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientPacketListener.class)
abstract class ClientPacketListenerMixin {
    @Shadow private ClientLevel level;

    // After the switch to the main thread, before the chunk and its light are stored
    @Inject(method = "handleLevelChunkWithLight", cancellable = true, at = @At(value = "INVOKE", shift = At.Shift.AFTER,
        target = "Lnet/minecraft/network/protocol/PacketUtils;ensureRunningOnSameThread(Lnet/minecraft/network/protocol/Packet;Lnet/minecraft/network/PacketListener;Lnet/minecraft/network/PacketProcessor;)V"))
    private void borderTrim$skipChunk(ClientboundLevelChunkWithLightPacket packet, CallbackInfo ci) {
        if (BorderTrim.skip(level, packet.x(), packet.z(), BorderTrim.MARGIN)) ci.cancel();
    }
}
