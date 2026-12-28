package com.novz1221.hiddenblock.client.mixin;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import com.novz1221.hiddenblock.client.HiddenBlockConfig;
import com.novz1221.hiddenblock.client.VisibilityCuller;

import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.chunk.SectionRenderDispatcher;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.state.level.LevelRenderState;
import net.minecraft.world.phys.Vec3;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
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

	private final List<SectionRenderDispatcher.RenderSection> hiddenBlock$removed = new ArrayList<>();

	@Inject(method = "extractSectionDrawGroups", at = @At("HEAD"))
	private void hiddenBlock$hideUnseenSections(boolean bl, List<?> draws, Map<?, ?> groups,
			CallbackInfoReturnable<Integer> cir) {
		this.hiddenBlock$removed.clear();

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
		Iterator<SectionRenderDispatcher.RenderSection> iterator = this.visibleSections.iterator();

		while (iterator.hasNext()) {
			SectionRenderDispatcher.RenderSection section = iterator.next();
			if (VisibilityCuller.shouldHide(section, level, camera.pos, forward, camera.cullFrustum, config)) {
				this.hiddenBlock$removed.add(section);
				iterator.remove();
			}
		}

		VisibilityCuller.lastCulledSections = this.hiddenBlock$removed.size();
	}

	@Inject(method = "extractSectionDrawGroups", at = @At("RETURN"))
	private void hiddenBlock$restoreSections(boolean bl, List<?> draws, Map<?, ?> groups,
			CallbackInfoReturnable<Integer> cir) {
		if (!this.hiddenBlock$removed.isEmpty()) {
			this.visibleSections.addAll(this.hiddenBlock$removed);
			this.hiddenBlock$removed.clear();
		}
	}
}
