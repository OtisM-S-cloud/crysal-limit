package de.crystallimit.mixin;

import de.crystallimit.CrystalLimitData;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.EndCrystalItem;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(EndCrystalItem.class)
public abstract class EndCrystalItemMixin {

	// Vor dem Platzieren: Limit pruefen
	@Inject(method = "useOn", at = @At("HEAD"), cancellable = true)
	private void crystallimit$checkLimit(UseOnContext context, CallbackInfoReturnable<InteractionResult> cir) {
		Level level = context.getLevel();
		if (!(level instanceof ServerLevel)) return;

		BlockPos pos = context.getClickedPos();
		if (!level.getBlockState(pos).is(Blocks.OBSIDIAN)) return;

		if (CrystalLimitData.get(level, pos) >= CrystalLimitData.LIMIT) {
			Player player = context.getPlayer();
			if (player != null) {
				player.displayClientMessage(
						Component.literal("Auf diesem Obsidian wurden bereits "
								+ CrystalLimitData.LIMIT + " End-Kristalle platziert."),
						true);
			}
			cir.setReturnValue(InteractionResult.FAIL);
		}
	}

	// Nach erfolgreichem Platzieren: Zaehler erhoehen
	@Inject(method = "useOn", at = @At("RETURN"))
	private void crystallimit$count(UseOnContext context, CallbackInfoReturnable<InteractionResult> cir) {
		Level level = context.getLevel();
		if (!(level instanceof ServerLevel)) return;
		if (!cir.getReturnValue().consumesAction()) return;

		BlockPos pos = context.getClickedPos();
		if (level.getBlockState(pos).is(Blocks.OBSIDIAN)) {
			CrystalLimitData.increment(level, pos);
		}
	}
}
