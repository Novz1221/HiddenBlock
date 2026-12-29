package com.novz1221.hiddenblock.client;

import net.minecraft.client.renderer.ViewArea;
import net.minecraft.client.renderer.chunk.CompiledSectionMesh;
import net.minecraft.client.renderer.chunk.SectionMesh;
import net.minecraft.client.renderer.chunk.SectionRenderDispatcher;
import net.minecraft.core.Direction;
import net.minecraft.core.SectionPos;

/** Uses committed terrain meshes, not live block states or a handful of rays. */
public final class EnclosedSectionCuller {
	private static final Direction[] DIRECTIONS = Direction.values();

	private EnclosedSectionCuller() {
	}

	public static boolean shouldHide(SectionRenderDispatcher.RenderSection section,
			ViewArea viewArea, EnclosureCheckBudget budget) {
		if (viewArea == null) {
			return false;
		}
		long node = section.getSectionNode();
		return budget.isEnclosed(face -> {
			Direction direction = DIRECTIONS[face];
			long neighborNode = SectionPos.offset(node, direction);
			SectionRenderDispatcher.RenderSection neighbor = viewArea.getRenderSectionAt(
					section.getRenderOrigin().relative(direction, 16));
			// Rotating storage may be absent or contain a different world position.
			if (neighbor == null || neighbor.getSectionNode() != neighborNode) {
				return false;
			}
			SectionMesh mesh = neighbor.getSectionMesh();
			if (!(mesh instanceof CompiledSectionMesh)) {
				// In particular, UNCOMPILED is not evidence of a solid boundary.
				return false;
			}
			Direction inward = direction.getOpposite();
			// Vanilla VisGraph sets even (face, face) when any non-opaque
			// boundary cell reaches that face. False therefore certifies that
			// the entire inward boundary is opaque in the uploaded mesh.
			return !mesh.facesCanSeeEachother(inward, inward);
		});
	}
}
