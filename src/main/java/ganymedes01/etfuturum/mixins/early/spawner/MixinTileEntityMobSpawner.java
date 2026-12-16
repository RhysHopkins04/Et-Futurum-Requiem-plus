package ganymedes01.etfuturum.mixins.early.spawner;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import ganymedes01.etfuturum.core.utils.SpawnerFailure;
import net.minecraft.tileentity.MobSpawnerBaseLogic;
import net.minecraft.tileentity.TileEntityMobSpawner;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(TileEntityMobSpawner.class)
public abstract class MixinTileEntityMobSpawner {
    @Unique private SpawnerFailure etfu$tickFailure;

    @WrapOperation(method = "updateEntity", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/tileentity/MobSpawnerBaseLogic;updateSpawner()V"))
    private void etfu$tickSpawner(MobSpawnerBaseLogic logic, Operation<Void> original) {
        if (etfu$tickFailure != null && etfu$tickFailure.waiting()) return;
        try {
            original.call(logic);
            etfu$tickFailure = null;
        } catch (RuntimeException failure) {
            etfu$tickFailure = new SpawnerFailure(logic, "update", failure);
        }
    }
}
