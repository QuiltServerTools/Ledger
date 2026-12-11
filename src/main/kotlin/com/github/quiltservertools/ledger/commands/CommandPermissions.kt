package com.github.quiltservertools.ledger.commands

import me.lucko.fabric.api.permissions.v0.Permissions
import net.fabricmc.fabric.api.permission.v1.PermissionContext
import net.fabricmc.fabric.api.permission.v1.PermissionPredicates
import net.minecraft.commands.CommandSourceStack
import net.minecraft.server.permissions.PermissionLevel
import java.util.function.Predicate

/**
 * Command requirement for [permission], falling back to [defaultLevel].
 *
 * Since 26.4 Brigadier only accepts vanilla's PermissionProviderCheck or Fabric's PermissionPredicates
 * in `requires`, so `Permissions.require` from fabric-permissions-api is rejected at registration.
 * Wrapping the check in [PermissionPredicates.custom] keeps the existing permission strings and still
 * goes through fabric-permissions-api, which permission mods like LuckPerms hook into.
 */
fun requirePermission(permission: String, defaultLevel: Int): Predicate<CommandSourceStack> =
    PermissionPredicates.custom(
        { context ->
            val source = context.get(PermissionContext.COMMAND_SOURCE_STACK)
            if (source != null) {
                Permissions.check(source, permission, defaultLevel)
            } else {
                context.permissionLevel().isEqualOrHigherThan(PermissionLevel.byId(defaultLevel))
            }
        },
        false,
    )
