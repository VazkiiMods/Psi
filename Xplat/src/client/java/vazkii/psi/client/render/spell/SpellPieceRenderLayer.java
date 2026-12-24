/*
 * This class is distributed as part of the Psi Mod.
 * Get the Source Code in GitHub:
 * https://github.com/VazkiiMods/Psi
 *
 * Psi is Open Source and distributed under the
 * Psi License: https://psi.vazkii.net/license.php
 */
package vazkii.psi.client.render.spell;

import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.inventory.InventoryMenu;

import vazkii.psi.api.PsiAPI;

public final class SpellPieceRenderLayer {

	private static RenderType layer;
	private static RenderType programmer;

	private SpellPieceRenderLayer() {}

	public static RenderType get() {
		if(layer == null) {
			layer = new DoubleSidedRenderType("psi:spell_piece", RenderType.text(InventoryMenu.BLOCK_ATLAS));
		}
		return layer;
	}

	public static RenderType programmer() {
		if(programmer == null) {
			programmer = new DoubleSidedRenderType("psi:programmer", RenderType.text(PsiAPI.location("textures/gui/programmer.png")));
		}
		return programmer;
	}

	private static final class DoubleSidedRenderType extends RenderType {
		private DoubleSidedRenderType(String name, RenderType base) {
			super(name, base.format(), base.mode(), base.bufferSize(), base.affectsCrumbling(), base.sortOnUpload(), () -> {
				base.setupRenderState();
				NO_CULL.setupRenderState();
			}, () -> {
				NO_CULL.clearRenderState();
				base.clearRenderState();
			});
		}
	}

}
