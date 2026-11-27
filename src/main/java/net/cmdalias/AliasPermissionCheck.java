package net.cmdalias;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.ParseResults;
import net.cmdalias.mixin.CommandBoxInvoker;
import net.fabricmc.fabric.api.permission.v1.PermissionContext;
import net.fabricmc.fabric.api.permission.v1.PermissionContextOwner;
import net.minecraft.commands.CommandSource;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.ParseContext;
import net.minecraft.commands.arguments.ValidationWrapper;
import net.minecraft.commands.suggestions.SuggestionContext;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.permissions.PermissionSetSupplier;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;

import java.util.function.Predicate;

public record AliasPermissionCheck(Predicate<CommandSourceStack> requirement) implements Predicate<PermissionSetSupplier> {
	private static final ScopedValue<ParseContext> ALIAS_PARSE_CONTEXT = ScopedValue.newInstance();

	@SuppressWarnings("unchecked")
	static Predicate<CommandSourceStack> wrap(Predicate<CommandSourceStack> requirement) {
		return (Predicate<CommandSourceStack>) (Predicate<?>) new AliasPermissionCheck(requirement);
	}

	@Override
	public boolean test(PermissionSetSupplier input) {
		if (input instanceof CommandSourceStack source) {
			return requirement.test(source);
		}
		ParseContext parseContext = input instanceof ParseContext context ? context
			: new ParseContext.Simple(input.permissions(), RegistryAccess.EMPTY, FeatureFlags.DEFAULT_FLAGS, ValidationWrapper.Provider.LAZY);
		CommandSourceStack source = sourceFor(parseContext);
		if (source != null) {
			return ScopedValue.where(ALIAS_PARSE_CONTEXT, parseContext).call(() -> requirement.test(source));
		}
		// Function validation and packet restriction flags can be computed without a live actor.
		var anonymous = new CommandSourceStack(CommandSource.NULL, Vec3.ZERO, Vec2.ZERO, null, input.permissions(), Component.empty(), null);
		try {
			return ScopedValue.where(ALIAS_PARSE_CONTEXT, parseContext).call(() -> requirement.test(anonymous));
		} catch (RuntimeException unavailableContext) {
			// An actor-dependent requirement cannot grant access without an actor.
			return false;
		}
	}

	private static CommandSourceStack sourceFor(ParseContext input) {
		if (input instanceof SuggestionContext suggestions && suggestions.entity() instanceof ServerPlayer player) {
			return player.createCommandSourceStack().withPermission(input.permissions());
		}
		if (input instanceof PermissionContextOwner owner) {
			PermissionContext context = owner.getPermissionContext();
			Object value = context.get(PermissionContext.COMMAND_SOURCE_STACK);
			if (value instanceof CommandSourceStack source) {
				return source.withPermission(input.permissions());
			}
			Object entity = context.get(PermissionContext.ENTITY);
			if (entity instanceof ServerPlayer player) {
				return player.createCommandSourceStack().withPermission(input.permissions());
			}
		}
		return null;
	}

	static ParseResults<CommandSourceStack> parse(CommandDispatcher<CommandSourceStack> dispatcher, String command, CommandSourceStack source) {
		ParseContext context = ALIAS_PARSE_CONTEXT.isBound() ? ALIAS_PARSE_CONTEXT.get() : ParseContext.of(source);
		return CommandBoxInvoker.cmdalias$withParseContext(() -> dispatcher.parse(command, source), context);
	}
}
