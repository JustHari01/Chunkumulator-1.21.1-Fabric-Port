package me.duncanruns.chunkumulator.mixin;
import me.duncanruns.chunkumulator.Pacer;

import net.minecraft.server.network.ChunkDataSender;
import net.minecraft.server.network.ServerPlayerEntity;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ChunkDataSender.class)
abstract class SenderMixin {
    @Shadow @Final private boolean local;
    @Shadow @Final private it.unimi.dsi.fastutil.longs.LongSet chunks;
    @Shadow private int unacknowledgedBatches;
    @Shadow private float desiredBatchSize;
    @Unique private final Pacer chunkumulator$pacer = new Pacer();
    @Unique private int chunkumulator$before, chunkumulator$queued;

    @Inject(method="sendChunkBatches", at=@At("HEAD"), cancellable=true)
    private void chunkumulator$pace(ServerPlayerEntity player, CallbackInfo ci) {
        if (local) return;
        chunkumulator$before = unacknowledgedBatches;
        chunkumulator$queued = chunks.size();
        if (!chunkumulator$pacer.ready(System.nanoTime())) ci.cancel();
    }

    @Inject(method="sendChunkBatches", at=@At("RETURN"))
    private void chunkumulator$track(ServerPlayerEntity player, CallbackInfo ci) {
        if (!local && unacknowledgedBatches > chunkumulator$before)
            chunkumulator$pacer.sent(System.nanoTime(), chunkumulator$queued - chunks.size() >= chunkumulator$pacer.limit());
    }

    @Inject(method="onAcknowledgeChunks", at=@At("TAIL"))
    private void chunkumulator$ack(float requested, CallbackInfo ci) {
        if (local) return;
        chunkumulator$pacer.ack(System.nanoTime());
        desiredBatchSize = Math.min(desiredBatchSize, chunkumulator$pacer.limit());
    }
}


