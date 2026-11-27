package net.cmdalias.mixin;

import com.mojang.brigadier.CommandDispatcher;
import net.cmdalias.CommandTreeAccess;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.ParseBox;
import net.minecraft.commands.SuggestionBox;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(Commands.class)
abstract class CommandsMixin implements CommandTreeAccess {
	@Shadow @Final @Mutable private SuggestionBox suggestionBox;
	@Shadow @Final @Mutable private ParseBox parseBox;
	@Unique private CommandDispatcher<CommandSourceStack> cmdalias$fullTree;

	@ModifyArg(method = "<init>", at = @At(value = "INVOKE", target = "Lnet/minecraft/commands/SuggestionBox;fromFullTree(Lcom/mojang/brigadier/CommandDispatcher;)Lnet/minecraft/commands/SuggestionBox;"))
	private CommandDispatcher<CommandSourceStack> cmdalias$captureFullTree(CommandDispatcher<CommandSourceStack> dispatcher) {
		cmdalias$fullTree = dispatcher;
		return dispatcher;
	}

	@Override
	public CommandDispatcher<CommandSourceStack> cmdalias$dispatcher() {
		return cmdalias$fullTree;
	}

	@Override
	public void cmdalias$refresh() {
		SuggestionBox updatedSuggestions = SuggestionBox.fromFullTree(cmdalias$fullTree);
		ParseBox updatedParser = ParseBox.fromFullTree(cmdalias$fullTree);
		suggestionBox = updatedSuggestions;
		parseBox = updatedParser;
	}
}
