package net.cmdalias.mixin;

import net.minecraft.commands.CommandBox;
import net.minecraft.commands.ParseContext;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(CommandBox.class)
public interface CommandBoxInvoker {
	@Invoker("runWithParseContext")
	static <T> T cmdalias$withParseContext(ScopedValue.CallableOp<T, RuntimeException> action, ParseContext context) {
		throw new AssertionError();
	}
}
