package net.cmdalias.mixin;

import com.mojang.brigadier.tree.CommandNode;
import net.cmdalias.AliasPermissionCheck;
import net.minecraft.commands.CommandBox;
import net.minecraft.server.permissions.PermissionSetSupplier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.function.Predicate;

@Mixin(CommandBox.class)
abstract class CommandBoxMixin {
	@Inject(method = "convertNodePermissionCheck", at = @At("HEAD"), cancellable = true)
	private static void cmdalias$convertRequirement(Predicate<?> requirement, CallbackInfoReturnable<Predicate<?>> callback) {
		if (requirement instanceof AliasPermissionCheck check) {
			callback.setReturnValue(check);
		}
	}

	@Inject(method = "canNodeRun", at = @At("HEAD"), cancellable = true)
	private static void cmdalias$checkRequirement(CommandNode<?> node, PermissionSetSupplier source, CallbackInfoReturnable<Boolean> callback) {
		if (node.getRequirement() instanceof AliasPermissionCheck check) {
			callback.setReturnValue(check.test(source));
		}
	}
}
