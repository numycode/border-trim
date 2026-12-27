package com.bordertrim.mixin;

import com.bordertrim.BorderTrim;
import com.seibel.distanthorizons.core.api.internal.SharedApi;
import com.seibel.distanthorizons.core.wrapperInterfaces.chunk.IChunkWrapper;
import com.seibel.distanthorizons.core.wrapperInterfaces.world.ILevelWrapper;
import net.minecraft.client.multiplayer.ClientLevel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Keeps the margin chunks out of Distant Horizons: every chunk it saves on a server goes through this method. */
@Pseudo
@Mixin(value = SharedApi.class, remap = false)
abstract class SharedApiMixin {
    // require = 0: if a DH update renames this, the margin shows up in DH again but the game still starts
    @Inject(method = "applyChunkUpdate", at = @At("HEAD"), cancellable = true, require = 0)
    private void borderTrim$skipMargin(IChunkWrapper chunk, ILevelWrapper level, boolean waitForLoadedWorld, CallbackInfo ci) {
        if (chunk != null && level.getWrappedMcObject() instanceof ClientLevel client
            && BorderTrim.skip(client, chunk.getChunkPos().getX(), chunk.getChunkPos().getZ(), 0)) ci.cancel();
    }
}
