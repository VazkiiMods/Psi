/*
 * This class is distributed as part of the Psi Mod.
 * Get the Source Code in GitHub:
 * https://github.com/VazkiiMods/Psi
 *
 * Psi is Open Source and distributed under the
 * Psi License: https://psi.vazkii.net/license.php
 */
package vazkii.psi.common.core.handler;

import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import vazkii.psi.common.client.PsiClientRuntime;
import vazkii.psi.common.network.PsiNetwork;
import vazkii.psi.common.network.message.MessageAdditiveMotion;
import vazkii.psi.mixin.AccessorServerGamePacketListenerImpl;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.function.LongFunction;

public class AdditiveMotionHandler {
	private static final Map<Entity, MotionUpdate> toUpdate = new WeakHashMap<>();

	public static void addMotion(Entity entity, double x, double y, double z) {
		addMotion(entity, x, y, z, SpellPredictionIds.NONE);
	}

	public static void addMotion(Entity entity, double x, double y, double z, long predictionId) {
		if(x == 0 && y == 0 && z == 0) {
			return;
		}
		Vec3 motion = new Vec3(x, y, z);
		if(entity.level().isClientSide) {
			if(predictionId != SpellPredictionIds.NONE) {
				entity.push(x, y, z);
				PsiClientRuntime.recordPredictedMotion(predictionId, motion);
			}
		} else {
			toUpdate.computeIfAbsent(entity, key -> new MotionUpdate()).add(motion, predictionId);
		}
	}

	public static void acknowledgePrediction(Player player, long predictionId) {
		if(!player.level().isClientSide && predictionId != SpellPredictionIds.NONE) {
			toUpdate.computeIfAbsent(player, key -> new MotionUpdate()).add(Vec3.ZERO, predictionId);
		}
	}

	public static void answerPrediction(ServerPlayer player, long predictionId, LongFunction<CustomPacketPayload> answer) {
		if(!SpellPredictionIds.isProvisional(predictionId)) {
			PsiNetwork.sendToPlayer(player, answer.apply(predictionId));
		} else if(!PsiPlayerData.get(player).holdSensorAnswer(predictionId, answer)) {
			PsiNetwork.sendToPlayer(player, answer.apply(SpellPredictionIds.NONE));
		}
	}

	public static void onLevelTick(Level level) {
		if(!level.isClientSide()) {
			for(Entity entity : toUpdate.keySet()) {
				MotionUpdate update = toUpdate.get(entity);
				if(update == null) { // Edge case where the entity expired in the ms between calls
					continue;
				}

				if(entity instanceof ServerPlayer player) {
					update.predicted.forEach((predictionId, motion) -> answerPrediction(player, predictionId,
							id -> new MessageAdditiveMotion(entity.getId(), motion.x, motion.y, motion.z, id)));
				}

				Vec3 total = update.total();
				if(!entity.hurtMarked && !total.equals(Vec3.ZERO)) { // Allow velocity change packets to take priority.
					//We want a player's motion to be handled client-side to ensure movement consistency
					//Otherwise it feels jerky.
					if(entity instanceof ServerPlayer player) {
						reduceAboveGroundTicks(player, entity);
						if(!update.unpredicted.equals(Vec3.ZERO)) {
							PsiNetwork.sendToPlayer(player, new MessageAdditiveMotion(entity.getId(), update.unpredicted.x, update.unpredicted.y, update.unpredicted.z, SpellPredictionIds.NONE));
						}
						reduceAboveGroundTicks(player, entity);
					} else {
						entity.push(total.x, total.y, total.z);
					}
					if(entity.level() instanceof ServerLevel) {
						PsiNetwork.sendToPlayersTracking(entity, new MessageAdditiveMotion(entity.getId(), total.x, total.y, total.z, SpellPredictionIds.NONE));
					}
				}
			}

			toUpdate.clear();
		}
	}

	private static void reduceAboveGroundTicks(ServerPlayer player, Entity entity) {
		AccessorServerGamePacketListenerImpl connection = (AccessorServerGamePacketListenerImpl) player.connection;
		connection.psi$setAboveGroundTickCount(
				connection.psi$getAboveGroundTickCount() - 2 * getMaximumFlyingTicks(entity));
	}

	/**
	 * [VanillaCopy] of {@see net.minecraft.server.network.ServerGamePacketListenerImpl#getMaximumFlyingTicks}
	 * but without the extra processing and endpoint bumping
	 */

	private static int getMaximumFlyingTicks(Entity entity) {
		double d0 = entity.getGravity();
		if(d0 < 1.0E-5F) {
			return Integer.MAX_VALUE;
		} else {
			double d1 = 0.08 / d0;
			return Mth.ceil(80.0 * Math.max(d1, 1.0));
		}
	}

	private static final class MotionUpdate {
		private final Map<Long, Vec3> predicted = new LinkedHashMap<>();
		private Vec3 unpredicted = Vec3.ZERO;

		private void add(Vec3 motion, long predictionId) {
			if(predictionId == SpellPredictionIds.NONE) {
				unpredicted = unpredicted.add(motion);
			} else {
				predicted.merge(predictionId, motion, Vec3::add);
			}
		}

		private Vec3 total() {
			return predicted.values().stream().reduce(unpredicted, Vec3::add);
		}
	}

}
