package org.betterx.betternether.commands;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.ResourceOrTagArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.permissions.PermissionCheck;
import net.minecraft.server.permissions.Permissions;
import net.minecraft.world.level.levelgen.structure.Structure;

public class PlaceCommand {
    private static final DynamicCommandExceptionType ERROR_STRUCTURE_INVALID = new DynamicCommandExceptionType(
            id -> Component.translatable("commands.locate.structure.invalid", id)
    );

    public static LiteralArgumentBuilder<CommandSourceStack> register(LiteralArgumentBuilder<CommandSourceStack> root) {
        return root.then(Commands.literal("place")
                .requires(Commands.hasPermission(new PermissionCheck.Require(Permissions.COMMANDS_OWNER)))
                .then(Commands.literal("structure").then(Commands.argument("structure",
                        ResourceOrTagArgument.resourceOrTag(Registries.STRUCTURE))
                        .executes(context -> placeStructure(context.getSource(),
                                ResourceOrTagArgument.getResourceOrTag(context, "structure", Registries.STRUCTURE))))));
    }

    public static int placeStructure(
            CommandSourceStack source, ResourceOrTagArgument.Result<Structure> result
    ) throws CommandSyntaxException {
        Holder<Structure> holder = result.unwrap().map(
                reference -> reference,
                tag -> tag.size() == 0 ? null : tag.get(0)
        );
        if (!(holder instanceof Holder.Reference<Structure> structure)) {
            throw ERROR_STRUCTURE_INVALID.create(result.asPrintable());
        }
        return net.minecraft.server.commands.PlaceCommand.placeStructure(
                source, structure, BlockPos.containing(source.getPosition())
        );
    }
}
