package com.novz1221.hiddenblock.client;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.tree.LiteralCommandNode;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.ClientCommands;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;

import net.minecraft.client.KeyMapping;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.network.chat.Component;

import com.mojang.blaze3d.platform.InputConstants;

public final class HiddenBlockClient implements ClientModInitializer {
	public static final KeyMapping TOGGLE_KEY = new KeyMapping(
			"key.hiddenblock.toggle", InputConstants.KEY_H, KeyMapping.Category.MISC);

	@Override
	public void onInitializeClient() {
		HiddenBlockConfig.load();
		KeyMappingHelper.registerKeyMapping(TOGGLE_KEY);

		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			while (TOGGLE_KEY.consumeClick()) {
				setEnabled(!HiddenBlockConfig.get().enabled);
				if (client.player != null) {
					client.player.sendSystemMessage(statusMessage());
				}
			}
		});

		ClientCommandRegistrationCallback.EVENT.register(HiddenBlockClient::registerCommands);
	}

	private static void registerCommands(CommandDispatcher<FabricClientCommandSource> dispatcher,
			CommandBuildContext context) {
		LiteralCommandNode<FabricClientCommandSource> root = dispatcher.register(
				ClientCommands.literal("hiddenblock")
						.executes(cmd -> {
							cmd.getSource().sendFeedback(statusMessage());
							return 1;
						})
						.then(ClientCommands.literal("on").executes(cmd -> {
							setEnabled(true);
							cmd.getSource().sendFeedback(statusMessage());
							return 1;
						}))
						.then(ClientCommands.literal("off").executes(cmd -> {
							setEnabled(false);
							cmd.getSource().sendFeedback(statusMessage());
							return 1;
						}))
						.then(ClientCommands.literal("toggle").executes(cmd -> {
							setEnabled(!HiddenBlockConfig.get().enabled);
							cmd.getSource().sendFeedback(statusMessage());
							return 1;
						}))
						.then(ClientCommands.literal("reload").executes(cmd -> {
							HiddenBlockConfig.load();
							cmd.getSource().sendFeedback(Component.translatable("hiddenblock.message.reloaded"));
							return 1;
						})));

		dispatcher.register(ClientCommands.literal("hb")
				.executes(cmd -> {
					cmd.getSource().sendFeedback(statusMessage());
					return 1;
				})
				.redirect(root));
	}

	static void setEnabled(boolean enabled) {
		HiddenBlockConfig config = HiddenBlockConfig.get();
		config.enabled = enabled;
		HiddenBlockConfig.save();
	}

	static Component statusMessage() {
		return Component.translatable(HiddenBlockConfig.get().enabled
				? "hiddenblock.message.status.enabled"
				: "hiddenblock.message.status.disabled");
	}
}
