package net.cmdalias;

import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.commands.CommandSourceStack;

public interface CommandTreeAccess {
	CommandDispatcher<CommandSourceStack> cmdalias$dispatcher();

	void cmdalias$refresh();
}
