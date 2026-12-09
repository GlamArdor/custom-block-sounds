package com.reign.customblocksounds.mixin;

import com.reign.customblocksounds.SoundMapManager.SoundKind;
import com.reign.customblocksounds.TypedSoundType;
import java.util.Optional;
import net.minecraft.core.Holder;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.level.block.sounds.BlockSoundSet;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Per-type volume and pitch for this mod's sets; see {@link TypedSoundType}. */
@Mixin(BlockSoundSet.class)
public abstract class BlockSoundSetMixin {
	@Inject(method = "breakSound", at = @At("HEAD"))
	private void customblocksounds$break(CallbackInfoReturnable<Optional<Holder<SoundEvent>>> cir) {
		TypedSoundType.requested((BlockSoundSet) (Object) this, SoundKind.BREAK);
	}

	@Inject(method = "stepSound", at = @At("HEAD"))
	private void customblocksounds$step(CallbackInfoReturnable<Optional<Holder<SoundEvent>>> cir) {
		TypedSoundType.requested((BlockSoundSet) (Object) this, SoundKind.STEP);
	}

	@Inject(method = "placeSound", at = @At("HEAD"))
	private void customblocksounds$place(CallbackInfoReturnable<Optional<Holder<SoundEvent>>> cir) {
		TypedSoundType.requested((BlockSoundSet) (Object) this, SoundKind.PLACE);
	}

	@Inject(method = "hitSound", at = @At("HEAD"))
	private void customblocksounds$hit(CallbackInfoReturnable<Optional<Holder<SoundEvent>>> cir) {
		TypedSoundType.requested((BlockSoundSet) (Object) this, SoundKind.HIT);
	}

	@Inject(method = "fallSound", at = @At("HEAD"))
	private void customblocksounds$fall(CallbackInfoReturnable<Optional<Holder<SoundEvent>>> cir) {
		TypedSoundType.requested((BlockSoundSet) (Object) this, SoundKind.FALL);
	}

	@Inject(method = "volume", at = @At("HEAD"), cancellable = true)
	private void customblocksounds$volume(CallbackInfoReturnable<Float> cir) {
		Float volume = TypedSoundType.volume((BlockSoundSet) (Object) this);
		if (volume != null) {
			cir.setReturnValue(volume);
		}
	}

	@Inject(method = "pitch", at = @At("HEAD"), cancellable = true)
	private void customblocksounds$pitch(CallbackInfoReturnable<Float> cir) {
		Float pitch = TypedSoundType.pitch((BlockSoundSet) (Object) this);
		if (pitch != null) {
			cir.setReturnValue(pitch);
		}
	}
}
