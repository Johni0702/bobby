package de.johni0702.minecraft.bobby.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import de.johni0702.minecraft.bobby.FakeChunkManager;
import de.johni0702.minecraft.bobby.ext.ClientChunkCacheExt;
import de.johni0702.minecraft.bobby.ext.GameRendererExt;
import de.johni0702.minecraft.bobby.util.FlawlessFrames;
import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.fog.FogData;
import net.minecraft.client.renderer.fog.FogRenderer;
import net.minecraft.util.profiling.Profiler;
import net.minecraft.util.profiling.ProfilerFiller;
import org.joml.Vector4f;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GameRenderer.class)
public abstract class GameRendererMixin implements GameRendererExt {

    @Shadow
    @Final
    private Minecraft minecraft;

    @Inject(method = "renderLevel", at = @At("HEAD"))
    private void blockingBobbyUpdate(CallbackInfo ci) {
        if (!FlawlessFrames.isActive()) {
            return;
        }

        ClientLevel world = this.minecraft.level;
        if (world == null) {
            return;
        }

        FakeChunkManager bobbyChunkManager = ((ClientChunkCacheExt) world.getChunkSource()).bobby_getFakeChunkManager();
        if (bobbyChunkManager == null) {
            return;
        }

        ProfilerFiller profiler = Profiler.get();
        profiler.push("bobbyUpdate");

        bobbyChunkManager.update(true, () -> true);

        profiler.pop();
    }

    @Unique
    private final FogRenderer skyFogRenderer = new FogRenderer();

    @Override
    public FogRenderer bobby_getSkyFogRenderer() {
        return skyFogRenderer;
    }

    @WrapOperation(method = "extractCamera", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/fog/FogRenderer;setupFog(Lnet/minecraft/client/Camera;ILnet/minecraft/client/DeltaTracker;FLnet/minecraft/client/multiplayer/ClientLevel;Z)Lnet/minecraft/client/renderer/fog/FogData;"))
    private FogData updateSkyFogRenderer(FogRenderer instance, Camera camera, int viewDistance, DeltaTracker tickCounter, float skyDarkness, ClientLevel world, boolean shouldCreateBossFog, Operation<FogData> operation) {
        if (viewDistance >= 32) {
            // FIXME should be passed via CameraRenderState
            skyFogRenderer.updateBuffer(skyFogRenderer.setupFog(camera, 32, tickCounter, skyDarkness, world, shouldCreateBossFog));
        }
        return operation.call(instance, camera, viewDistance, tickCounter, skyDarkness, world, shouldCreateBossFog);
    }

    @Inject(method = "render", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/fog/FogRenderer;endFrame()V"))
    private void rotateSkyFogRenderer(CallbackInfo ci) {
        skyFogRenderer.endFrame();
    }

    @Inject(method = "close", at = @At("RETURN"))
    private void closeSkyFogRenderer(CallbackInfo ci) {
        skyFogRenderer.close();
    }
}
