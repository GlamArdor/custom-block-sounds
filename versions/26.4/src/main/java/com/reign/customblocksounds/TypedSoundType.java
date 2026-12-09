package com.reign.customblocksounds;

import com.reign.customblocksounds.SoundMapManager.SoundKind;
import java.util.Collections;
import java.util.EnumMap;
import java.util.IdentityHashMap;
import java.util.Map;
import net.minecraft.world.level.block.sounds.BlockSoundSet;

/**
 * Per-type volume/pitch for the sound sets this mod hands out.
 *
 * <p>Since 26.4 a block's sounds are a {@link BlockSoundSet} record with a single volume and pitch,
 * and a record cannot be subclassed. Vanilla call sites still fetch the sound first
 * ({@code stepSound()}, ...) and then query {@code volume()}/{@code pitch()} in the same
 * expression, so {@code BlockSoundSetMixin} remembers the last requested sound type (per thread)
 * for the sets registered here and answers with that type's values.
 *
 * <p>Sets are told apart by identity: two states with the same rules make equal records, and a
 * vanilla set equal to one of ours must keep vanilla's values.
 */
public final class TypedSoundType {
	private static final ThreadLocal<SoundKind> LAST_KIND = new ThreadLocal<>();
	private static final Map<BlockSoundSet, TypedSoundType> OURS = Collections.synchronizedMap(new IdentityHashMap<>());

	private final EnumMap<SoundKind, Float> volumes;
	private final EnumMap<SoundKind, Float> pitches;

	private TypedSoundType(EnumMap<SoundKind, Float> volumes, EnumMap<SoundKind, Float> pitches) {
		this.volumes = volumes;
		this.pitches = pitches;
	}

	/** Remembers a set made by this mod together with its per-type values. */
	public static BlockSoundSet register(BlockSoundSet set, EnumMap<SoundKind, Float> volumes,
			EnumMap<SoundKind, Float> pitches) {
		if (!volumes.isEmpty() || !pitches.isEmpty()) {
			OURS.put(set, new TypedSoundType(volumes, pitches));
		}
		return set;
	}

	/** Forgets every set: the rules were reloaded and the cache holding them was dropped. */
	public static void clear() {
		OURS.clear();
	}

	public static void requested(BlockSoundSet set, SoundKind kind) {
		if (!OURS.isEmpty() && OURS.containsKey(set)) {
			LAST_KIND.set(kind);
		}
	}

	/** The volume for the last requested type of this set, or null for the record's own. */
	public static Float volume(BlockSoundSet set) {
		TypedSoundType typed = OURS.isEmpty() ? null : OURS.get(set);
		SoundKind kind = LAST_KIND.get();
		return typed == null || kind == null ? null : typed.volumes.get(kind);
	}

	/** The pitch for the last requested type of this set, or null for the record's own. */
	public static Float pitch(BlockSoundSet set) {
		TypedSoundType typed = OURS.isEmpty() ? null : OURS.get(set);
		SoundKind kind = LAST_KIND.get();
		return typed == null || kind == null ? null : typed.pitches.get(kind);
	}
}
