package de.johni0702.minecraft.bobby.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import de.johni0702.minecraft.bobby.FakeChunkManager;
import de.johni0702.minecraft.bobby.ext.ClientChunkCacheExt;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.debug.DebugEntryChunkSectionStatus;
import net.minecraft.client.multiplayer.ClientLevel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(DebugEntryChunkSectionStatus.class)
public class DebugEntryChunkSectionStatusMixin {
    @ModifyExpressionValue(method = "extract", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/components/debug/DebugEntryChunkSectionStatus;getColorForSection(Lnet/minecraft/client/RotatingSectionStorage;II)I"))
    private int makeFakeChunksTranslucent(
            int color,
            @Local(name = "x") int x,
            @Local(name = "z") int z,
            @Local(name = "xo") int xo,
            @Local(name = "zo") int zo
    ) {
        ClientLevel level = Minecraft.getInstance().level;
        if (level == null) return color;
        FakeChunkManager bobbyChunkManager = ((ClientChunkCacheExt) level.getChunkSource()).bobby_getFakeChunkManager();
        if (bobbyChunkManager == null) return color;
        if (bobbyChunkManager.getChunk(xo + x, zo + z) == null) return color;

        int a = (color >> 24) & 0xff;
        int r = (color >> 16) & 0xff;
        int g = (color >> 8) & 0xff;
        int b = color & 0xff;
        r /= 2;
        g /= 2;
        b /= 2;
        return (a << 24) | (r << 16) | (g << 8) | b;
    }
}
