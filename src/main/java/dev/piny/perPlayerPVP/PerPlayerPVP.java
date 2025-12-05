package dev.piny.perPlayerPVP;

import com.mojang.brigadier.arguments.BoolArgumentType;
import com.mojang.brigadier.tree.LiteralCommandNode;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import io.papermc.paper.command.brigadier.Commands;
import io.papermc.paper.command.brigadier.argument.ArgumentTypes;
import io.papermc.paper.command.brigadier.argument.resolvers.selector.PlayerSelectorArgumentResolver;
import io.papermc.paper.plugin.lifecycle.event.types.LifecycleEvents;
import net.kyori.adventure.text.Component;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.List;

public final class PerPlayerPVP extends JavaPlugin {
    public static final NamespacedKey OWNER_TAG = new NamespacedKey("p2pvp", "owner");
    public static final NamespacedKey SEEN_TAG = new NamespacedKey("p2pvp", "seen");
    private static PerPlayerPVP instance;

    @Override
    public void onEnable() {
        instance = this;

        getConfig().options().setHeader(List.of(
                "PerPlayerPVP Configuration",
                "",
                "mode: Determines how PVP interactions are calculated",
                "  - shared: Both players must have PVP enabled",
                "  - receiving: Only the receiving player's PVP state matters",
                "",
                "default: The default PVP state for new players (true = enabled, false = disabled)",
                "",
                "greeter.enabled: Whether to show a welcome message to new players (true/false)",
                "greeter.message: The message shown to new players",
                "  Available placeholders: {inout_state} (replaced with 'in' or 'out')",
                "  MiniMessage formatting is supported (https://webui.advntr.dev/)"
        ));

        getConfig().addDefault("mode", "shared");
        getConfig().addDefault("default", false);
        getConfig().addDefault("greeter.enabled", true);
        getConfig().addDefault("greeter.message", "<dark_gray>Welcome to the server! We use a plugin called PerPlayer PVP, by default you will be <u><hover:show_text:'This may change on it\\'s own unless you explicitly set it yourself'>opted-{inout_state}</hover></u> to PVP although you can change this with <click:suggest_command:'/pvpToggle'>/pvpToggle</click>.</dark_gray>");
        getConfig().options().copyDefaults(true);
        saveConfig();
        StateStore.getInstance(this).reloadConfig();

        LiteralCommandNode<CommandSourceStack> pvpToggleCommand = Commands.literal("pvpToggle")
                .executes(ctx -> {
                    // Show own state
                    Player executor = (Player) ctx.getSource().getSender();
                    boolean state = StateStore.getInstance(null).isPVPEnabled(executor.getUniqueId());
                    ctx.getSource().getSender().sendMessage(
                            Component.text(
                                    "Your PVP state is " + state
                            )
                    );
                    return 1;
                })
                .then(Commands.argument("state", BoolArgumentType.bool())
                        .requires(sender -> sender.getSender().hasPermission("p2pvp.set"))
                        .executes(ctx -> {
                            // Toggle own state
                            boolean state = BoolArgumentType.getBool(ctx, "state");
                            Player executor = (Player) ctx.getSource().getSender();
                            StateStore.getInstance(null).setPVPState(
                                    executor.getUniqueId(),
                                    state
                            );
                            ctx.getSource().getSender().sendMessage(
                                    Component.text(
                                            "Your PVP state set to " + state
                                    )
                            );
                            return 1;
                        })
                        .then(Commands.argument("target", ArgumentTypes.players())
                                .requires(sender -> sender.getSender().hasPermission("p2pvp.edit"))
                                .executes(ctx -> {
                                    // Toggle other player's state
                                    boolean state = BoolArgumentType.getBool(ctx, "state");
                                    Player executor = (Player) ctx.getSource().getSender();
                                    PlayerSelectorArgumentResolver resolver = ctx.getArgument("target", PlayerSelectorArgumentResolver.class);
                                    List<Player> targets = resolver.resolve(ctx.getSource());

                                    if (targets.isEmpty()) {
                                        ctx.getSource().getSender().sendMessage(
                                                Component.text("No players found matching that selector")
                                        );
                                        return 0;
                                    }

                                    boolean isInvisible = executor.hasPermission("p2pvp.edit.invisible");

                                    for (Player target : targets) {
                                        StateStore.getInstance(null).setPVPState(
                                                target.getUniqueId(),
                                                state
                                        );

                                        // Notify target unless executor is invisible
                                        if (!isInvisible && target.isOnline()) {
                                            target.sendMessage(
                                                    Component.text(
                                                            "Your PVP state has been set to " + state + " by " + executor.getName()
                                                    )
                                            );
                                        }
                                    }

                                    ctx.getSource().getSender().sendMessage(
                                            Component.text(
                                                    "PVP state set to " + state + " for " + targets.size() + " player(s)"
                                            )
                                    );
                                    return targets.size();
                                })
                        )
                )
                .build();

        LiteralCommandNode<CommandSourceStack> pvpManageCommand = Commands.literal("pvpManage")
                .requires(sender -> sender.getSender().hasPermission("p2pvp.manage"))
                .then(Commands.literal("reload")
                        .executes(ctx -> {
                            reloadConfig();
                            StateStore.getInstance(null).reloadConfig();
                            ctx.getSource().getSender().sendMessage(
                                    Component.text("PerPlayerPVP configuration reloaded.")
                            );
                            return 1;
                        })
                )
                .then(Commands.literal("mode")
                        .executes(ctx -> {
                            // Show current mode value
                            ctx.getSource().getSender().sendMessage(
                                    Component.text("Current mode: " + getConfig().getString("mode"))
                            );
                            return 1;
                        })
                        .then(Commands.literal("shared")
                                .executes(ctx -> {
                                    getConfig().set("mode", "shared");
                                    saveConfig();
                                    StateStore.getInstance(null).reloadConfig();
                                    ctx.getSource().getSender().sendMessage(
                                            Component.text("Set mode to shared")
                                    );
                                    return 1;
                                })
                        )
                        .then(Commands.literal("receiving")
                                .executes(ctx -> {
                                    getConfig().set("mode", "receiving");
                                    saveConfig();
                                    StateStore.getInstance(null).reloadConfig();
                                    ctx.getSource().getSender().sendMessage(
                                            Component.text("Set mode to receiving")
                                    );
                                    return 1;
                                })
                        )
                )
                .then(Commands.literal("default")
                        .executes(ctx -> {
                            // Show current default value
                            ctx.getSource().getSender().sendMessage(
                                    Component.text("Current default: " + getConfig().getBoolean("default"))
                            );
                            return 1;
                        })
                        .then(Commands.argument("value", BoolArgumentType.bool())
                                .executes(ctx -> {
                                    boolean value = BoolArgumentType.getBool(ctx, "value");
                                    getConfig().set("default", value);
                                    saveConfig();
                                    StateStore.getInstance(null).reloadConfig();
                                    ctx.getSource().getSender().sendMessage(
                                            Component.text("Set default to " + value)
                                    );
                                    return 1;
                                })
                        )
                )
                .then(Commands.literal("greeter")
                        .executes(ctx -> {
                            // Show current greeter value
                            ctx.getSource().getSender().sendMessage(
                                    Component.text("Current greeter: " + getConfig().getBoolean("greeter.enabled"))
                            );
                            return 1;
                        })
                        .then(Commands.argument("value", BoolArgumentType.bool())
                                .executes(ctx -> {
                                    boolean value = BoolArgumentType.getBool(ctx, "value");
                                    getConfig().set("greeter.enabled", value);
                                    saveConfig();
                                    StateStore.getInstance(null).reloadConfig();
                                    ctx.getSource().getSender().sendMessage(
                                            Component.text("Set greeter to " + value)
                                    );
                                    return 1;
                                })
                        )
                )
                .build();

        getLifecycleManager().registerEventHandler(LifecycleEvents.COMMANDS, commands -> {
            commands.registrar().register(
                    pvpToggleCommand,
                    "Toggle your PVP state or manage others' PVP status"
            );
            commands.registrar().register(
                    pvpManageCommand,
                    "Manage PerPlayerPVP plugin configuration"
            );
        });

        new DamageListener(this);
        new EntityTagger(this);
        new Greeter(this);
    }

    @Override
    public void onDisable() {
        // Save all player PVP states on shutdown
        StateStore.getInstance(null).saveAllPlayerStates();
    }

    public static PerPlayerPVP getInstance() {
        return instance;
    }
}
