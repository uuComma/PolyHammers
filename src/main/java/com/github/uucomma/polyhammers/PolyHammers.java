package com.github.uucomma.polyhammers;

import com.github.uucomma.neohammers.NeoHammers;
import com.github.uucomma.neohammers.common.enchantment.ModEnchantmentEffectComponents;
import com.github.uucomma.neohammers.common.item.HammerItem;
import eu.pb4.polymer.resourcepack.api.PolymerResourcePackUtils;
import net.fabricmc.api.ModInitializer;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.PlayerLookup;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.resources.Identifier;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class PolyHammers implements ModInitializer {
	public static final String MOD_ID = "polyhammers";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	private static final DustParticleOptions OUTLINE_PARTICLE_OPTIONS = new DustParticleOptions(0xFFFFFF, 1.5f);
	private static final int OUTLINE_PARTICLE_COUNT = 1;
	private static final double OUTLINE_PARTICLE_DIST = 0.1;
	private static final double OUTLINE_PARTICLE_SPEED = 0.25;

	private static int particleTick = 0;

	@Override
	public void onInitialize() {
		LOGGER.info("Patching NeoHammers...");
		PolymerResourcePackUtils.addModAssets(NeoHammers.MOD_ID);
		ServerTickEvents.END_LEVEL_TICK.register(PolyHammers::onServerLevelTick);
		LOGGER.info("Patched NeoHammers.");
	}

	private static void onServerLevelTick(ServerLevel level) {
		++particleTick;
		if (particleTick > 10) {
			particleTick = 0;
			PlayerLookup.level(level).forEach((player) -> handleEnchantmentOutline(player, level));
		}
	}

	private static void handleEnchantmentOutline(ServerPlayer player, ServerLevel level) {
		if (!HammerItem.canPlayerUseExtendedAreaMine(player)) {
			return;
		}

		ItemStack stack = player.getMainHandItem();
		if (!EnchantmentHelper.has(stack, ModEnchantmentEffectComponents.EXTENDED_AREA_MINE.get())) {
			return;
		}

		Vec3 eyePosition = player.getEyePosition();
		Vec3 rotation = player.getViewVector(1);

		double reach = player.getAttributeValue(Attributes.BLOCK_INTERACTION_RANGE);

		Vec3 combined = eyePosition.add(rotation.x * reach, rotation.y * reach, rotation.z * reach);
		BlockHitResult result = level.clip(new ClipContext(player.getEyePosition(), combined, ClipContext.Block.OUTLINE, ClipContext.Fluid.NONE, player));
		if (result.getType() == HitResult.Type.BLOCK) {
			BlockPos pos = result.getBlockPos();
			BlockState state = level.getBlockState(pos);
			HammerItem.getBlocksInRadiusBasedOnEnchantment(player, pos, level).forEach((blockPos) -> {
				BlockState blockState = level.getBlockState(blockPos);
				if (!HammerItem.canMineOther(stack, state, blockState)) {
					return;
				}

				handleOutline(blockPos, level);
			});
		}
	}

	// This is beautiful
	private static void handleOutline(BlockPos pos, ServerLevel level) {
		level.sendParticles(OUTLINE_PARTICLE_OPTIONS, pos.getX(), pos.getY(), pos.getZ(), OUTLINE_PARTICLE_COUNT, OUTLINE_PARTICLE_DIST, OUTLINE_PARTICLE_DIST, OUTLINE_PARTICLE_DIST, OUTLINE_PARTICLE_SPEED);
		level.sendParticles(OUTLINE_PARTICLE_OPTIONS, pos.getX() + 1, pos.getY(), pos.getZ(), OUTLINE_PARTICLE_COUNT, OUTLINE_PARTICLE_DIST, OUTLINE_PARTICLE_DIST, OUTLINE_PARTICLE_DIST, OUTLINE_PARTICLE_SPEED);
		level.sendParticles(OUTLINE_PARTICLE_OPTIONS, pos.getX(), pos.getY(), pos.getZ() + 1, OUTLINE_PARTICLE_COUNT, OUTLINE_PARTICLE_DIST, OUTLINE_PARTICLE_DIST, OUTLINE_PARTICLE_DIST, OUTLINE_PARTICLE_SPEED);
		level.sendParticles(OUTLINE_PARTICLE_OPTIONS, pos.getX() + 1, pos.getY(), pos.getZ() + 1, OUTLINE_PARTICLE_COUNT, OUTLINE_PARTICLE_DIST, OUTLINE_PARTICLE_DIST, OUTLINE_PARTICLE_DIST, OUTLINE_PARTICLE_SPEED);

		level.sendParticles(OUTLINE_PARTICLE_OPTIONS, pos.getX(), pos.getY() + 1, pos.getZ(), OUTLINE_PARTICLE_COUNT, OUTLINE_PARTICLE_DIST, OUTLINE_PARTICLE_DIST, OUTLINE_PARTICLE_DIST, OUTLINE_PARTICLE_SPEED);
		level.sendParticles(OUTLINE_PARTICLE_OPTIONS, pos.getX() + 1, pos.getY() + 1, pos.getZ(), OUTLINE_PARTICLE_COUNT, OUTLINE_PARTICLE_DIST, OUTLINE_PARTICLE_DIST, OUTLINE_PARTICLE_DIST, OUTLINE_PARTICLE_SPEED);
		level.sendParticles(OUTLINE_PARTICLE_OPTIONS, pos.getX(), pos.getY() + 1, pos.getZ() + 1, OUTLINE_PARTICLE_COUNT, OUTLINE_PARTICLE_DIST, OUTLINE_PARTICLE_DIST, OUTLINE_PARTICLE_DIST, OUTLINE_PARTICLE_SPEED);
		level.sendParticles(OUTLINE_PARTICLE_OPTIONS, pos.getX() + 1, pos.getY() + 1, pos.getZ() + 1, OUTLINE_PARTICLE_COUNT, OUTLINE_PARTICLE_DIST, OUTLINE_PARTICLE_DIST, OUTLINE_PARTICLE_DIST, OUTLINE_PARTICLE_SPEED);
	}

	public static Identifier identifier(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}
}
