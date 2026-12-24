/*
 * This class is distributed as part of the Psi Mod.
 * Get the Source Code in GitHub:
 * https://github.com/Vazkii/Psi
 *
 * Psi is Open Source and distributed under the
 * Psi License: https://psi.vazkii.net/license.php
 */
package vazkii.psi.client.core.handler;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.phys.Vec3;

import vazkii.psi.common.core.handler.SpellPredictionIds;

import java.lang.ref.WeakReference;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class ClientSpellPredictionHandler {

	private static final Map<Long, Vec3> predictedMotion = new HashMap<>();
	private static final Map<Long, Vec3> predictedBlinks = new HashMap<>();
	private static WeakReference<LocalPlayer> owner = new WeakReference<>(null);
	private static int lastId;

	private ClientSpellPredictionHandler() {}

	public static long nextId() {
		return (long) ++lastId << Integer.SIZE;
	}

	public static void recordMotion(long id, Vec3 motion) {
		clearIfPlayerChanged();
		predictedMotion.merge(id, motion, Vec3::add);
	}

	public static Vec3 reconcileMotion(long id, Vec3 authoritativeMotion) {
		undoBlink(id);
		return authoritativeMotion.subtract(takePrediction(predictedMotion, id));
	}

	public static void recordBlink(long id, Vec3 offset) {
		clearIfPlayerChanged();
		predictedBlinks.merge(id, offset, Vec3::add);
	}

	public static Vec3 reconcileBlink(long id, Vec3 authoritativeOffset) {
		return authoritativeOffset.subtract(takePrediction(predictedBlinks, id));
	}

	public static void onTeleported() {
		predictedBlinks.clear();
	}

	public static void undoLoopcasts() {
		for(long id : List.copyOf(predictedMotion.keySet())) {
			if(SpellPredictionIds.isLoopcast(id)) {
				Vec3 motion = takePrediction(predictedMotion, id);
				Minecraft.getInstance().player.push(motion.reverse());
			}
		}
		List.copyOf(predictedBlinks.keySet()).stream().filter(SpellPredictionIds::isLoopcast).forEach(ClientSpellPredictionHandler::undoBlink);
	}

	private static void undoBlink(long id) {
		LocalPlayer player = Minecraft.getInstance().player;
		player.setPos(player.position().subtract(takePrediction(predictedBlinks, id)));
	}

	private static Vec3 takePrediction(Map<Long, Vec3> predictions, long id) {
		clearIfPlayerChanged();
		Vec3 prediction = predictions.remove(id);
		return prediction == null ? Vec3.ZERO : prediction;
	}

	private static void clearIfPlayerChanged() {
		LocalPlayer player = Minecraft.getInstance().player;
		if(player != owner.get()) {
			owner = new WeakReference<>(player);
			predictedMotion.clear();
			predictedBlinks.clear();
		}
	}

}
