/*
 * This class is distributed as part of the Psi Mod.
 * Get the Source Code in GitHub:
 * https://github.com/Vazkii/Psi
 *
 * Psi is Open Source and distributed under the
 * Psi License: https://psi.vazkii.net/license.php
 */
package vazkii.psi.api.exosuit;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

import vazkii.psi.api.event.PsiEvent;
import vazkii.psi.api.event.PsiEvents;

import java.util.HashSet;
import java.util.Set;

public class PsiArmorEvent extends PsiEvent {

	// DO NOT FIRE AN EVENT WITH THIS
	public static final String NONE = "psi.event.none";

	public static final String DAMAGE = "psi.event.damage";
	public static final String TICK = "psi.event.tick";
	public static final String JUMP = "psi.event.jump";

	public static final String LOW_LIGHT = "psi.event.low_light";
	public static final String UNDERWATER = "psi.event.underwater";
	public static final String ON_FIRE = "psi.event.on_fire";
	public static final String LOW_HP = "psi.event.low_hp";
	public static final String DETONATE = "psi.event.spell_detonate";

	private static final ThreadLocal<Set<String>> POSTING = ThreadLocal.withInitial(HashSet::new);

	private final Player player;
	public final String type;
	public final double damage;
	public final LivingEntity attacker;
	public final long predictionId;

	public PsiArmorEvent(Player player, String type) {
		this(player, type, 0, null);
	}

	public PsiArmorEvent(Player player, String type, long predictionId) {
		this(player, type, 0, null, predictionId);
	}

	public PsiArmorEvent(Player player, String type, double damage, LivingEntity attacker) {
		this(player, type, damage, attacker, 0);
	}

	private PsiArmorEvent(Player player, String type, double damage, LivingEntity attacker, long predictionId) {
		this.player = player;
		this.type = type;
		this.damage = damage;
		this.attacker = attacker;
		this.predictionId = predictionId;

		if(type.equals(NONE)) {
			throw new IllegalArgumentException("Can't you read?");
		}
	}

	public Player getEntity() {
		return player;
	}

	public Player getPlayer() {
		return player;
	}

	public static void post(PsiArmorEvent event) {
		Set<String> posting = POSTING.get();
		if(!posting.add(event.type)) {
			return;
		}

		try {
			PsiEvents.post(event);
		} finally {
			posting.remove(event.type);
		}
	}

}
