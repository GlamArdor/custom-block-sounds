package com.reign.customblocksounds.mixin;

import com.reign.customblocksounds.SoundMapManager;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.sounds.BlockSoundSet;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Since 26.4 every step, hit, place, break and fall sound of a block is looked up through
 * {@code BlockStateBase.getSounds(LevelReader)}: the block only names a set, the set itself lives
 * in the world's registries.
 */
@Mixin(BlockBehaviour.BlockStateBase.class)
public abstract class BlockStateBaseMixin {
	@Inject(method = "getSounds(Lnet/minecraft/world/level/LevelReader;)Lnet/minecraft/world/level/block/sounds/BlockSoundSet;",
			at = @At("RETURN"), cancellable = true)
	private void customblocksounds$overrideSounds(LevelReader level, CallbackInfoReturnable<BlockSoundSet> cir) {
		if (SoundMapManager.BYPASS.get()) {
			return;
		}
		Object self = this;
		if (!(self instanceof BlockState state)) {
			return;
		}
		BlockSoundSet vanilla = cir.getReturnValue();
		BlockSoundSet override = SoundMapManager.INSTANCE.getGroupOverride(state, level, () -> vanilla);
		if (override != null) {
			cir.setReturnValue(override);
		}
	}
}
