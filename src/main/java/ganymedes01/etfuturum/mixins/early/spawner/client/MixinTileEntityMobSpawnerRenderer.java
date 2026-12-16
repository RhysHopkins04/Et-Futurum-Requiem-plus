package ganymedes01.etfuturum.mixins.early.spawner.client;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import ganymedes01.etfuturum.core.utils.SpawnerFailure;
import net.minecraft.client.renderer.tileentity.TileEntityMobSpawnerRenderer;
import net.minecraft.tileentity.MobSpawnerBaseLogic;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

import java.util.WeakHashMap;

@Mixin(TileEntityMobSpawnerRenderer.class)
public abstract class MixinTileEntityMobSpawnerRenderer {
    @Unique private final WeakHashMap<MobSpawnerBaseLogic, SpawnerFailure> etfu$previewFailures = new WeakHashMap<>();

    // Stay inside vanilla's push/pop pair. A failed preview must still reach glPopMatrix.
    @WrapOperation(method = "renderTileEntityAt(Lnet/minecraft/tileentity/TileEntityMobSpawner;DDDF)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/tileentity/TileEntityMobSpawnerRenderer;func_147517_a(Lnet/minecraft/tileentity/MobSpawnerBaseLogic;DDDF)V"))
    private void etfu$preview(MobSpawnerBaseLogic logic, double x, double y, double z, float partialTicks,
                              Operation<Void> original) {
        SpawnerFailure previous = etfu$previewFailures.get(logic);
        if (previous != null && previous.waiting()) return;
        try {
            original.call(logic, x, y, z, partialTicks);
            if (previous != null) etfu$previewFailures.remove(logic);
        } catch (RuntimeException failure) {
            etfu$previewFailures.put(logic, new SpawnerFailure(logic, "preview", failure));
        }
    }
}
