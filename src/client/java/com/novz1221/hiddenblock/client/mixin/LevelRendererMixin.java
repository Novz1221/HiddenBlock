package com.novz1221.hiddenblock.client.mixin;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import com.novz1221.hiddenblock.client.HiddenBlockConfig;
import com.novz1221.hiddenblock.client.EnclosureCheckBudget;
import com.novz1221.hiddenblock.client.VisibilityCuller;

import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.ViewArea;
import net.minecraft.core.BlockPos;
import net.minecraft.client.renderer.chunk.SectionRenderDispatcher;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.state.level.LevelRenderState;
import net.minecraft.world.phys.Vec3;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Removes unseen chunk sections right before terrain draw groups are built, then
 * restores the list afterwards so vanilla chunk-loading logic still sees all
 * visible sections.
 */
@Mixin(LevelRenderer.class)
public abstract class LevelRendererMixin {
	@Shadow
	@Final
	private ObjectArrayList<SectionRenderDispatcher.RenderSection> visibleSections;

	@Shadow
	@Final
	private LevelRenderState levelRenderState;

	@Shadow
	private ViewArea viewArea;

	@Unique
	private final List<SectionRenderDispatcher.RenderSection> hiddenBlock$original = new ArrayList<>();

	@Inject(method = "extractSectionDrawGroups", at = @At("HEAD"))
	private void hiddenBlock$hideUnseenSections(boolean bl, List<?> draws, Map<?, ?> groups,
			CallbackInfoReturnable<Integer> cir) {
		this.hiddenBlock$original.clear();
		VisibilityCuller.lastCulledSections = 0;

		HiddenBlockConfig config = HiddenBlockConfig.get();
		if (!config.enabled) {
			VisibilityCuller.lastCulledSections = 0;
			return;
		}

		Minecraft minecraft = Minecraft.getInstance();
		ClientLevel level = minecraft.level;
		CameraRenderState camera = this.levelRenderState.cameraRenderState;
		if (level == null || camera == null || camera.pos == null) {
			return;
		}

		Vec3 forward = VisibilityCuller.lookDirection(camera.yRot, camera.xRot);
		// Spectators and cameras embedded in opaque blocks may intentionally
		// look through terrain. Do not apply enclosure culling in those cases.
		boolean allowEnclosure = (minecraft.player == null || !minecraft.player.isSpectator())
				&& !level.getBlockState(BlockPos.containing(camera.pos)).isSolidRender();
		EnclosureCheckBudget enclosureBudget = new EnclosureCheckBudget(
				allowEnclosure ? config.maxEnclosureChecksPerFrame : 0);
		this.hiddenBlock$original.addAll(this.visibleSections);
		Iterator<SectionRenderDispatcher.RenderSection> iterator = this.visibleSections.iterator();

		while (iterator.hasNext()) {
			SectionRenderDispatcher.RenderSection section = iterator.next();
			if (VisibilityCuller.shouldHide(section, camera.pos, forward, camera.cullFrustum,
					config, this.viewArea, enclosureBudget)) {
				iterator.remove();
			}
		}

		VisibilityCuller.lastCulledSections = this.hiddenBlock$original.size() - this.visibleSections.size();
	}

	@Inject(method = "extractSectionDrawGroups", at = @At("RETURN"))
	private void hiddenBlock$restoreSections(boolean bl, List<?> draws, Map<?, ?> groups,
			CallbackInfoReturnable<Integer> cir) {
		if (!this.hiddenBlock$original.isEmpty()) {
			this.visibleSections.clear();
			this.visibleSections.addAll(this.hiddenBlock$original);
			this.hiddenBlock$original.clear();
		}
	}
}
