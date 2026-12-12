package com.github.quiltservertools.ledger.commands

import me.lucko.fabric.api.permissions.v0.Permissions
import net.fabricmc.fabric.api.permission.v1.PermissionContext
import net.fabricmc.fabric.api.permission.v1.PermissionPredicates
import net.minecraft.commands.CommandSourceStack
import net.minecraft.server.level.ServerPlayer
import net.minecraft.server.permissions.PermissionLevel

object CommandConsts {
    const val PARAMS = "params"
    const val PERMISSION_LEVEL = 3

    fun requirePermission(permission: String, defaultLevel: Int = PERMISSION_LEVEL) =
        PermissionPredicates.custom<CommandSourceStack>({ context ->
            // Fabric's player permission context can return a CommandSource for this key.
            val source: Any? = context.get(PermissionContext.COMMAND_SOURCE_STACK)
            val player = context.get(PermissionContext.ENTITY) as? ServerPlayer
            when {
                source is CommandSourceStack -> Permissions.check(source, permission, defaultLevel)
                player != null -> Permissions.check(player, permission, defaultLevel)
                else -> context.permissionLevel().id() >= defaultLevel.coerceIn(0, PermissionLevel.OWNERS.id())
            }
        }, defaultLevel <= 0)
}
