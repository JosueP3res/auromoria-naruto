package com.auromoria.naruto.command;

import com.auromoria.naruto.AuromoriaNarutoMod;
import com.auromoria.naruto.config.NarutoConfig;
import com.auromoria.naruto.core.BuildSimulator;
import com.auromoria.naruto.core.ClanType;
import com.auromoria.naruto.core.NinjaDataCapability;
import com.auromoria.naruto.core.NinjaElement;
import com.auromoria.naruto.core.NinjaStat;
import com.auromoria.naruto.core.NinjaStatApplier;
import com.auromoria.naruto.core.passive.PassiveNode;
import com.auromoria.naruto.core.passive.PassiveRegistry;
import com.auromoria.naruto.core.skill.SkillNode;
import com.auromoria.naruto.core.skill.SkillRegistry;
import com.auromoria.naruto.network.ModNetwork;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.FloatArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import net.minecraft.command.CommandSource;
import net.minecraft.command.Commands;
import net.minecraft.command.ISuggestionProvider;
import net.minecraft.command.arguments.EntityArgument;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.text.TextFormatting;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.Set;

@Mod.EventBusSubscriber(modid = AuromoriaNarutoMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class NarutoCommands {
    private static final SuggestionProvider<CommandSource> CLAN_SUGGESTIONS = (ctx, builder) ->
        ISuggestionProvider.suggest(Arrays.stream(ClanType.values()).map(ClanType::getId), builder);

    private static final SuggestionProvider<CommandSource> STAT_SUGGESTIONS = (ctx, builder) ->
        ISuggestionProvider.suggest(Arrays.stream(NinjaStat.values()).map(NinjaStat::getId), builder);

    private static final SuggestionProvider<CommandSource> PASSIVE_SUGGESTIONS = (ctx, builder) ->
        ISuggestionProvider.suggest(PassiveRegistry.all().stream().map(PassiveNode::getId), builder);

    private static final SuggestionProvider<CommandSource> SKILL_SUGGESTIONS = (ctx, builder) ->
        ISuggestionProvider.suggest(SkillRegistry.all().stream().map(SkillNode::getId), builder);

    private static final SuggestionProvider<CommandSource> ELEMENT_SUGGESTIONS = (ctx, builder) ->
        ISuggestionProvider.suggest(NinjaElement.elementalValues().stream().map(NinjaElement::getId), builder);

    private static final SuggestionProvider<CommandSource> ELEMENT_MODE_SUGGESTIONS = (ctx, builder) ->
        ISuggestionProvider.suggest(Arrays.asList("resistencia", "bonus"), builder);

    private NarutoCommands() {
    }

    @SubscribeEvent
    public static void onRegisterCommands(RegisterCommandsEvent event) {
        register(event.getDispatcher());
    }

    public static void register(CommandDispatcher<CommandSource> dispatcher) {
        dispatcher.register(
            Commands.literal("naruto")
                // === Comandos acessíveis a qualquer Player ===
                .then(Commands.literal("help")
                    .executes(ctx -> showHelp(ctx.getSource()))
                )
                .then(Commands.literal("status")
                    .executes(ctx -> showStatus(ctx.getSource(), ctx.getSource().getPlayerOrException()))
                    .then(Commands.argument("player", EntityArgument.player())
                        .requires(src -> src.hasPermission(2))
                        .executes(ctx -> showStatus(ctx.getSource(), EntityArgument.getPlayer(ctx, "player")))
                    )
                )

                // === Comandos exclusivos de Admin (OP / Console / Custom NPCs) ===
                .then(Commands.literal("reset")
                    .requires(src -> src.hasPermission(2))
                    .then(Commands.argument("player", EntityArgument.player())
                        .executes(ctx -> resetAll(ctx.getSource(), EntityArgument.getPlayer(ctx, "player")))
                    )
                )
                .then(Commands.literal("refundall")
                    .requires(src -> src.hasPermission(2))
                    .then(Commands.argument("player", EntityArgument.player())
                        .executes(ctx -> refundAll(ctx.getSource(), EntityArgument.getPlayer(ctx, "player")))
                    )
                )
                .then(Commands.literal("tp")
                    .requires(src -> src.hasPermission(2))
                    .then(Commands.literal("add")
                        .then(Commands.argument("player", EntityArgument.player())
                            .then(Commands.argument("amount", IntegerArgumentType.integer(1, 1_000_000))
                                .executes(ctx -> modifyTp(
                                    ctx.getSource(),
                                    EntityArgument.getPlayer(ctx, "player"),
                                    IntegerArgumentType.getInteger(ctx, "amount"),
                                    TpMode.ADD
                                ))
                            )
                        )
                    )
                    .then(Commands.literal("reward")
                        .then(Commands.argument("player", EntityArgument.player())
                            .then(Commands.argument("amount", IntegerArgumentType.integer(1, 1_000_000))
                                .executes(ctx -> modifyTp(
                                    ctx.getSource(),
                                    EntityArgument.getPlayer(ctx, "player"),
                                    IntegerArgumentType.getInteger(ctx, "amount"),
                                    TpMode.REWARD
                                ))
                            )
                        )
                    )
                    .then(Commands.literal("remove")
                        .then(Commands.argument("player", EntityArgument.player())
                            .then(Commands.argument("amount", IntegerArgumentType.integer(1, 1_000_000))
                                .executes(ctx -> modifyTp(
                                    ctx.getSource(),
                                    EntityArgument.getPlayer(ctx, "player"),
                                    IntegerArgumentType.getInteger(ctx, "amount"),
                                    TpMode.REMOVE
                                ))
                            )
                        )
                    )
                    .then(Commands.literal("set")
                        .then(Commands.argument("player", EntityArgument.player())
                            .then(Commands.argument("amount", IntegerArgumentType.integer(0, 1_000_000))
                                .executes(ctx -> modifyTp(
                                    ctx.getSource(),
                                    EntityArgument.getPlayer(ctx, "player"),
                                    IntegerArgumentType.getInteger(ctx, "amount"),
                                    TpMode.SET
                                ))
                            )
                        )
                    )
                )
                .then(Commands.literal("clan")
                    .requires(src -> src.hasPermission(2))
                    .then(Commands.literal("set")
                        .then(Commands.argument("player", EntityArgument.player())
                            .then(Commands.argument("clan", StringArgumentType.word())
                                .suggests(CLAN_SUGGESTIONS)
                                .executes(ctx -> setClan(
                                    ctx.getSource(),
                                    EntityArgument.getPlayer(ctx, "player"),
                                    StringArgumentType.getString(ctx, "clan")
                                ))
                            )
                        )
                    )
                    .then(Commands.literal("reset")
                        .then(Commands.argument("player", EntityArgument.player())
                            .executes(ctx -> resetClan(ctx.getSource(), EntityArgument.getPlayer(ctx, "player")))
                        )
                    )
                )
                .then(Commands.literal("stats")
                    .requires(src -> src.hasPermission(2))
                    .then(Commands.literal("reset")
                        .then(Commands.argument("player", EntityArgument.player())
                            .executes(ctx -> resetStats(ctx.getSource(), EntityArgument.getPlayer(ctx, "player"), false))
                        )
                    )
                    .then(Commands.literal("refund")
                        .then(Commands.argument("player", EntityArgument.player())
                            .executes(ctx -> resetStats(ctx.getSource(), EntityArgument.getPlayer(ctx, "player"), true))
                        )
                    )
                    .then(Commands.literal("set")
                        .then(Commands.argument("player", EntityArgument.player())
                            .then(Commands.argument("stat", StringArgumentType.word())
                                .suggests(STAT_SUGGESTIONS)
                                .then(Commands.argument("value", IntegerArgumentType.integer(0, 1000))
                                    .executes(ctx -> setStat(
                                        ctx.getSource(),
                                        EntityArgument.getPlayer(ctx, "player"),
                                        StringArgumentType.getString(ctx, "stat"),
                                        IntegerArgumentType.getInteger(ctx, "value")
                                    ))
                                )
                            )
                        )
                    )
                )
                .then(Commands.literal("skill")
                    .requires(src -> src.hasPermission(2))
                    .then(Commands.literal("unlock")
                        .then(Commands.argument("player", EntityArgument.player())
                            .then(Commands.argument("id", StringArgumentType.word())
                                .suggests(SKILL_SUGGESTIONS)
                                .executes(ctx -> unlockTreeNode(
                                    ctx.getSource(),
                                    EntityArgument.getPlayer(ctx, "player"),
                                    StringArgumentType.getString(ctx, "id"),
                                    true
                                ))
                            )
                        )
                    )
                    .then(Commands.literal("reset")
                        .then(Commands.argument("player", EntityArgument.player())
                            .executes(ctx -> resetSkills(ctx.getSource(), EntityArgument.getPlayer(ctx, "player"), false))
                        )
                    )
                    .then(Commands.literal("refund")
                        .then(Commands.argument("player", EntityArgument.player())
                            .executes(ctx -> resetSkills(ctx.getSource(), EntityArgument.getPlayer(ctx, "player"), true))
                        )
                    )
                )
                .then(Commands.literal("passive")
                    .requires(src -> src.hasPermission(2))
                    .then(Commands.literal("unlock")
                        .then(Commands.argument("player", EntityArgument.player())
                            .then(Commands.argument("id", StringArgumentType.word())
                                .suggests(PASSIVE_SUGGESTIONS)
                                .executes(ctx -> unlockTreeNode(
                                    ctx.getSource(),
                                    EntityArgument.getPlayer(ctx, "player"),
                                    StringArgumentType.getString(ctx, "id"),
                                    false
                                ))
                            )
                        )
                    )
                    .then(Commands.literal("reset")
                        .then(Commands.argument("player", EntityArgument.player())
                            .executes(ctx -> resetPassives(ctx.getSource(), EntityArgument.getPlayer(ctx, "player"), false))
                        )
                    )
                    .then(Commands.literal("refund")
                        .then(Commands.argument("player", EntityArgument.player())
                            .executes(ctx -> resetPassives(ctx.getSource(), EntityArgument.getPlayer(ctx, "player"), true))
                        )
                    )
                )
                .then(Commands.literal("chakra")
                    .requires(src -> src.hasPermission(2))
                    .then(Commands.literal("fill")
                        .then(Commands.argument("player", EntityArgument.player())
                            .executes(ctx -> fillChakra(ctx.getSource(), EntityArgument.getPlayer(ctx, "player")))
                        )
                    )
                )
                .then(Commands.literal("element")
                    .requires(src -> src.hasPermission(2))
                    .then(Commands.literal("set")
                        .then(Commands.argument("player", EntityArgument.player())
                            .then(Commands.argument("elemento", StringArgumentType.word())
                                .suggests(ELEMENT_SUGGESTIONS)
                                .then(Commands.argument("tipo", StringArgumentType.word())
                                    .suggests(ELEMENT_MODE_SUGGESTIONS)
                                    .then(Commands.argument("valor", FloatArgumentType.floatArg(-100.0F, 1000.0F))
                                        .executes(ctx -> setElementStat(
                                            ctx.getSource(),
                                            EntityArgument.getPlayer(ctx, "player"),
                                            StringArgumentType.getString(ctx, "elemento"),
                                            StringArgumentType.getString(ctx, "tipo"),
                                            FloatArgumentType.getFloat(ctx, "valor")
                                        ))
                                    )
                                )
                            )
                        )
                    )
                    .then(Commands.literal("get")
                        .then(Commands.argument("player", EntityArgument.player())
                            .executes(ctx -> getElementStats(ctx.getSource(), EntityArgument.getPlayer(ctx, "player")))
                        )
                    )
                )
                .then(Commands.literal("debug")
                    .requires(src -> src.hasPermission(2))
                    .then(Commands.literal("build")
                        .then(Commands.argument("vit", IntegerArgumentType.integer(0, 1000))
                            .then(Commands.argument("tai", IntegerArgumentType.integer(0, 1000))
                                .then(Commands.argument("agi", IntegerArgumentType.integer(0, 1000))
                                    .then(Commands.argument("esp", IntegerArgumentType.integer(0, 1000))
                                        .then(Commands.argument("nin", IntegerArgumentType.integer(0, 1000))
                                            .executes(ctx -> debugBuild(
                                                ctx.getSource(),
                                                IntegerArgumentType.getInteger(ctx, "vit"),
                                                IntegerArgumentType.getInteger(ctx, "tai"),
                                                IntegerArgumentType.getInteger(ctx, "agi"),
                                                IntegerArgumentType.getInteger(ctx, "esp"),
                                                IntegerArgumentType.getInteger(ctx, "nin"),
                                                "sem_cla",
                                                ""
                                            ))
                                            .then(Commands.argument("cla", StringArgumentType.word())
                                                .suggests(CLAN_SUGGESTIONS)
                                                .executes(ctx -> debugBuild(
                                                    ctx.getSource(),
                                                    IntegerArgumentType.getInteger(ctx, "vit"),
                                                    IntegerArgumentType.getInteger(ctx, "tai"),
                                                    IntegerArgumentType.getInteger(ctx, "agi"),
                                                    IntegerArgumentType.getInteger(ctx, "esp"),
                                                    IntegerArgumentType.getInteger(ctx, "nin"),
                                                    StringArgumentType.getString(ctx, "cla"),
                                                    ""
                                                ))
                                                .then(Commands.argument("passivas", StringArgumentType.greedyString())
                                                    .executes(ctx -> debugBuild(
                                                        ctx.getSource(),
                                                        Integer.valueOf(IntegerArgumentType.getInteger(ctx, "vit")),
                                                        IntegerArgumentType.getInteger(ctx, "tai"),
                                                        IntegerArgumentType.getInteger(ctx, "agi"),
                                                        IntegerArgumentType.getInteger(ctx, "esp"),
                                                        IntegerArgumentType.getInteger(ctx, "nin"),
                                                        StringArgumentType.getString(ctx, "cla"),
                                                        StringArgumentType.getString(ctx, "passivas")
                                                    ))
                                                )
                                            )
                                        )
                                    )
                                )
                            )
                        )
                    )
                )
        );
    }

    private static int showHelp(CommandSource source) {
        StringBuilder sb = new StringBuilder();
        sb.append("=== Comandos Auromoria Naruto ===\n");
        sb.append("- /naruto status (ver seus status, TP e clã)\n");
        sb.append("- /naruto help (esta ajuda)\n");
        if (source.hasPermission(2)) {
            sb.append("--- Comandos de Admin ---\n");
            sb.append("- /naruto reset <player> (zera TUDO sem devolver TP)\n");
            sb.append("- /naruto refundall <player> (reseta status/skills/passivas devolvendo TP)\n");
            sb.append("- /naruto tp <add|reward|remove|set> <player> <qtd>\n");
            sb.append("- /naruto clan <set|reset> <player> [cla]\n");
            sb.append("- /naruto stats <set|reset|refund> <player>\n");
            sb.append("- /naruto skill <unlock|reset|refund> <player> [id]\n");
            sb.append("- /naruto passive <unlock|reset|refund> <player> [id]\n");
            sb.append("- /naruto element <set|get> <player> [elemento] [resistencia|bonus] [valor]\n");
            sb.append("- /naruto debug build <vit> <tai> <agi> <esp> <nin> [cla] [passivas...]\n");
            sb.append("- /naruto chakra fill <player>");
        }
        source.sendSuccess(new StringTextComponent(sb.toString().trim()), false);
        return 1;
    }

    private static int showStatus(CommandSource source, ServerPlayerEntity target) {
        NinjaDataCapability.get(target).ifPresent(data -> {
            StringBuilder sb = new StringBuilder();
            sb.append("=== Status Ninja: ").append(target.getName().getString()).append(" ===\n");
            sb.append("Clã: ").append(data.getClan().getDisplayName()).append("\n");
            sb.append("TP Disponível: ").append(data.getTpPoints()).append("\n");
            sb.append("Total upado: ").append(data.getTotalAllocatedStats())
                .append(" | Próx. ponto: ").append(data.getNextStatUpgradeCost()).append(" TP\n");
            if (data.getClan() == ClanType.SEM_CLA) {
                sb.append("Bônus Livre (Sem Clã): ").append(data.getAllocatedFreeStatBonuses())
                    .append("/").append(data.getFreeStatBonusPool())
                    .append(" (disponíveis: ").append(data.getUnspentFreeStatBonuses()).append(")\n");
            }
            sb.append("Chakra: ").append(Math.round(data.getCurrentChakra())).append("/")
                .append(Math.round(data.getMaxChakra())).append("\n");
            for (NinjaStat stat : NinjaStat.values()) {
                int base = data.getBaseStat(stat);
                int bonus = data.getClanOrFreeStatBonus(stat);
                int itemBonus = data.getEffectiveItemStatBonus(stat);
                String bonusTag = data.getClan() == ClanType.SEM_CLA ? " + Livre " : " + Clã ";
                sb.append("- ").append(stat.getDisplayName()).append(": ")
                    .append(data.getEffectiveStat(stat))
                    .append(" (Base ").append(base)
                    .append(bonus > 0 ? bonusTag + bonus : "")
                    .append(")")
                    .append(itemBonus > 0 ? " [+" + itemBonus + " Item]" : "")
                    .append("\n");
            }
            source.sendSuccess(new StringTextComponent(sb.toString().trim()), false);
        });
        return 1;
    }

    private static int resetAll(CommandSource source, ServerPlayerEntity target) {
        NinjaDataCapability.get(target).ifPresent(data -> {
            data.resetAllProgress();
            NinjaStatApplier.apply(target, data);
            ModNetwork.syncToPlayer(target);
            target.displayClientMessage(
                new StringTextComponent("Todo o seu progresso ninja foi resetado.").withStyle(TextFormatting.RED),
                true
            );
            source.sendSuccess(
                new StringTextComponent("Progresso completo de " + target.getName().getString() + " zerado (TP, Status, Skills, Passivas e Clã)."),
                true
            );
        });
        return 1;
    }

    private static int refundAll(CommandSource source, ServerPlayerEntity target) {
        NinjaDataCapability.get(target).ifPresent(data -> {
            int refundedStats = data.resetStatsAndRefundTp();
            int refundedSkills = data.resetSkillsAndRefundTp();
            int refundedPassives = data.resetPassivesAndRefundTp();
            int totalRefunded = refundedStats + refundedSkills + refundedPassives;
            NinjaStatApplier.apply(target, data);
            ModNetwork.syncToPlayer(target);
            target.displayClientMessage(
                new StringTextComponent("Build resetada! +" + totalRefunded + " TP devolvidos.").withStyle(TextFormatting.GREEN),
                true
            );
            source.sendSuccess(
                new StringTextComponent("Build de " + target.getName().getString() + " resetada com reembolso (+" + totalRefunded + " TP devolvidos)."),
                true
            );
        });
        return 1;
    }

    private enum TpMode {
        ADD,
        REWARD,
        REMOVE,
        SET
    }

    private static int modifyTp(CommandSource source, ServerPlayerEntity target, int amount, TpMode mode) {
        NinjaDataCapability.get(target).ifPresent(data -> {
            switch (mode) {
                case ADD:
                    data.addTpPoints(amount);
                    target.displayClientMessage(
                        new StringTextComponent("+" + amount + " TP recebido!").withStyle(TextFormatting.GREEN),
                        true
                    );
                    break;
                case REWARD:
                    int finalAmount = Math.max(1, Math.round(amount * data.getClan().getTpMultiplier()));
                    data.addTpPoints(finalAmount);
                    target.displayClientMessage(
                        new StringTextComponent("+" + finalAmount + " TP (Missão/Treino)!").withStyle(TextFormatting.GREEN),
                        true
                    );
                    break;
                case REMOVE:
                    data.addTpPoints(-amount);
                    break;
                case SET:
                    data.setTpPoints(amount);
                    break;
            }
            ModNetwork.syncToPlayer(target);
            source.sendSuccess(
                new StringTextComponent("TP de " + target.getName().getString() + " atualizado para " + data.getTpPoints() + "."),
                true
            );
        });
        return 1;
    }

    private static int setClan(CommandSource source, ServerPlayerEntity target, String clanId) {
        ClanType matched = null;
        for (ClanType clan : ClanType.values()) {
            if (clan.getId().equalsIgnoreCase(clanId)) {
                matched = clan;
                break;
            }
        }
        if (matched == null) {
            source.sendFailure(new StringTextComponent("Clã inválido: " + clanId));
            return 0;
        }
        final ClanType chosen = matched;
        NinjaDataCapability.get(target).ifPresent(data -> {
            int refunded = data.switchClanAndRefundIncompatible(chosen);
            data.setHasChosenClan(true);
            NinjaStatApplier.apply(target, data);
            ModNetwork.syncToPlayer(target);
            String extra = refunded > 0 ? " (+" + refunded + " TP devolvidos de nós incompatíveis)" : "";
            source.sendSuccess(
                new StringTextComponent("Clã de " + target.getName().getString() + " definido para " + chosen.getDisplayName() + "." + extra),
                true
            );
        });
        return 1;
    }

    private static int resetClan(CommandSource source, ServerPlayerEntity target) {
        NinjaDataCapability.get(target).ifPresent(data -> {
            int refunded = data.switchClanAndRefundIncompatible(ClanType.SEM_CLA);
            data.setHasChosenClan(false);
            NinjaStatApplier.apply(target, data);
            ModNetwork.syncToPlayer(target);
            String extra = refunded > 0 ? " (+" + refunded + " TP devolvidos de nós de clã)" : "";
            source.sendSuccess(
                new StringTextComponent("Clã de " + target.getName().getString() + " resetado. O jogador já pode escolher novamente no menu." + extra),
                true
            );
        });
        return 1;
    }

    private static int resetStats(CommandSource source, ServerPlayerEntity target, boolean refund) {
        NinjaDataCapability.get(target).ifPresent(data -> {
            int refunded = 0;
            if (refund) {
                refunded = data.resetStatsAndRefundTp();
            } else {
                data.wipeStatsNoRefund();
            }
            NinjaStatApplier.apply(target, data);
            ModNetwork.syncToPlayer(target);
            String msg = refund
                ? "Status de " + target.getName().getString() + " resetados (+" + refunded + " TP devolvidos)."
                : "Status de " + target.getName().getString() + " zerados sem reembolso de TP.";
            source.sendSuccess(new StringTextComponent(msg), true);
        });
        return 1;
    }

    private static int setStat(CommandSource source, ServerPlayerEntity target, String statId, int value) {
        NinjaStat stat = NinjaStat.byId(statId);
        if (stat == null) {
            source.sendFailure(new StringTextComponent("Status inválido: " + statId));
            return 0;
        }
        NinjaDataCapability.get(target).ifPresent(data -> {
            data.setBaseStat(stat, value);
            NinjaStatApplier.apply(target, data);
            ModNetwork.syncToPlayer(target);
            source.sendSuccess(
                new StringTextComponent(stat.getDisplayName() + " de " + target.getName().getString() + " definido para " + data.getBaseStat(stat) + "."),
                true
            );
        });
        return 1;
    }

    private static int unlockTreeNode(CommandSource source, ServerPlayerEntity target, String nodeId, boolean isSkill) {
        if (isSkill && SkillRegistry.get(nodeId) == null) {
            source.sendFailure(new StringTextComponent("Skill inválida: '" + nodeId + "' não existe no SkillRegistry."));
            return 0;
        }
        if (!isSkill && PassiveRegistry.get(nodeId) == null) {
            source.sendFailure(new StringTextComponent("Passiva inválida: '" + nodeId + "' não existe no PassiveRegistry."));
            return 0;
        }
        NinjaDataCapability.get(target).ifPresent(data -> {
            boolean unlocked = isSkill ? data.unlockSkill(nodeId) : data.unlockPassive(nodeId);
            if (!isSkill) {
                NinjaStatApplier.apply(target, data);
            }
            ModNetwork.syncToPlayer(target);
            String kind = isSkill ? "Skill" : "Passiva";
            source.sendSuccess(
                new StringTextComponent(kind + " '" + nodeId + "' " + (unlocked ? "desbloqueada" : "já estava desbloqueada") + " para " + target.getName().getString() + "."),
                true
            );
        });
        return 1;
    }

    private static int resetPassives(CommandSource source, ServerPlayerEntity target, boolean refund) {
        NinjaDataCapability.get(target).ifPresent(data -> {
            int refunded = 0;
            if (refund) {
                refunded = data.resetPassivesAndRefundTp();
            } else {
                data.wipePassivesNoRefund();
            }
            NinjaStatApplier.apply(target, data);
            ModNetwork.syncToPlayer(target);
            String msg = refund
                ? "Passivas de " + target.getName().getString() + " resetadas (+" + refunded + " TP devolvidos)."
                : "Passivas de " + target.getName().getString() + " removidas sem reembolso.";
            source.sendSuccess(new StringTextComponent(msg), true);
        });
        return 1;
    }

    private static int resetSkills(CommandSource source, ServerPlayerEntity target, boolean refund) {
        NinjaDataCapability.get(target).ifPresent(data -> {
            int refunded = 0;
            if (refund) {
                refunded = data.resetSkillsAndRefundTp();
            } else {
                data.wipeSkillsNoRefund();
            }
            NinjaStatApplier.apply(target, data);
            ModNetwork.syncToPlayer(target);
            String msg = refund
                ? "Skills de " + target.getName().getString() + " resetadas (+" + refunded + " TP devolvidos)."
                : "Skills de " + target.getName().getString() + " removidas sem reembolso.";
            source.sendSuccess(new StringTextComponent(msg), true);
        });
        return 1;
    }

    private static int fillChakra(CommandSource source, ServerPlayerEntity target) {
        NinjaDataCapability.get(target).ifPresent(data -> {
            data.setCurrentChakra(data.getMaxChakra());
            ModNetwork.syncChakra(target, data);
            source.sendSuccess(
                new StringTextComponent("Chakra de " + target.getName().getString() + " restaurado ao máximo."),
                true
            );
        });
        return 1;
    }

    private static int setElementStat(
        CommandSource source,
        ServerPlayerEntity target,
        String elementId,
        String mode,
        float value
    ) {
        NinjaElement element = NinjaElement.byCombatId(elementId);
        if (element == null) {
            source.sendFailure(new StringTextComponent("Elemento inválido: '" + elementId + "'. Use: fisico, katon, suiton, futon, doton, raiton."));
            return 0;
        }
        boolean isRes = "resistencia".equalsIgnoreCase(mode);
        boolean isBonus = "bonus".equalsIgnoreCase(mode);
        if (!isRes && !isBonus) {
            source.sendFailure(new StringTextComponent("Tipo inválido: '" + mode + "'. Use 'resistencia' ou 'bonus'."));
            return 0;
        }
        if (isRes && (value < -100.0F || value > 100.0F)) {
            source.sendFailure(new StringTextComponent("Resistência base deve ficar entre -100 e 100 (o teto efetivo segue o config)."));
            return 0;
        }

        NinjaDataCapability.get(target).ifPresent(data -> {
            if (isRes) {
                data.setBaseElementalResistancePercent(element, value);
            } else {
                data.setBaseElementalDamageBonusPercent(element, value);
            }
            ModNetwork.syncToPlayer(target);
            float effective = isRes
                ? data.getElementalResistancePercent(element)
                : data.getElementalDamageBonusPercent(element);
            String label = isRes ? "Resistência" : "Bônus de dano";
            source.sendSuccess(
                new StringTextComponent(
                    label + " " + element.getDisplayName() + " de " + target.getName().getString()
                        + " definido para " + String.format("%.1f%%", value)
                        + " (efetivo: " + String.format("%.1f%%", effective) + ")."
                ),
                true
            );
        });
        return 1;
    }

    private static int getElementStats(CommandSource source, ServerPlayerEntity target) {
        NinjaDataCapability.get(target).ifPresent(data -> {
            StringBuilder sb = new StringBuilder();
            sb.append("=== Atributos Elementais: ").append(target.getName().getString()).append(" ===\n");
            for (NinjaElement element : NinjaElement.elementalValues()) {
                float res = data.getElementalResistancePercent(element);
                float baseRes = data.getBaseElementalResistancePercent(element);
                float dmg = data.getElementalDamageBonusPercent(element);
                sb.append("- ").append(element.getDisplayName())
                    .append(": Res ").append(String.format("%.1f%%", res))
                    .append(Math.abs(res - baseRes) > 0.05F ? String.format(" (Base %.1f%%)", baseRes) : "")
                    .append(" | Bônus Dano ").append(String.format("%.1f%%", dmg))
                    .append("\n");
            }
            source.sendSuccess(new StringTextComponent(sb.toString().trim()), false);
        });
        return 1;
    }

    private static int debugBuild(
        CommandSource source,
        int vit, int tai, int agi, int esp, int nin,
        String clanId,
        String passivesRaw
    ) {
        ClanType matchedClan = null;
        for (ClanType c : ClanType.values()) {
            if (c.getId().equalsIgnoreCase(clanId)) {
                matchedClan = c;
                break;
            }
        }
        if (matchedClan == null) {
            source.sendFailure(new StringTextComponent("Clã inválido: '" + clanId + "'."));
            return 0;
        }

        Set<String> passives = new LinkedHashSet<>();
        boolean includeSemClaFreePoints = false;
        if (passivesRaw != null && !passivesRaw.trim().isEmpty()) {
            String trimmed = passivesRaw.trim();
            for (String token : trimmed.split("\\s+")) {
                if ("livres".equalsIgnoreCase(token)
                    || "+livres".equalsIgnoreCase(token)
                    || "com_livres".equalsIgnoreCase(token)
                    || "incluir_livres".equalsIgnoreCase(token)) {
                    includeSemClaFreePoints = true;
                } else if ("all".equalsIgnoreCase(token)) {
                    passives.addAll(BuildSimulator.collectAllPassivesForClan(matchedClan));
                } else if (!"none".equalsIgnoreCase(token)) {
                    if (PassiveRegistry.get(token) == null) {
                        source.sendFailure(new StringTextComponent("Passiva inválida na simulação: '" + token + "'."));
                        return 0;
                    }
                    passives.add(token);
                }
            }
        }

        BuildSimulator.BuildReport r = BuildSimulator.simulate(
            vit, tai, agi, esp, nin,
            matchedClan,
            passives,
            true,
            NarutoConfig.STAT_COST_BASE.get(),
            NarutoConfig.STAT_COST_STEP_INTERVAL.get(),
            NarutoConfig.STAT_COST_STEP_INCREASE.get(),
            includeSemClaFreePoints
        );

        StringBuilder sb = new StringBuilder();
        String freeTag = (matchedClan == ClanType.SEM_CLA && includeSemClaFreePoints) ? " (c/ pontos livres)" : "";
        sb.append("=== Debug Build: ").append(r.clan.getDisplayName()).append(freeTag).append(" ===\n");
        sb.append(String.format("Stats Efetivos -> VIT:%d TAI:%d AGI:%d ESP:%d NIN:%d (Base: %d pts | TP Gasto: %d)\n",
            r.effVit, r.effTai, r.effAgi, r.effEsp, r.effNin, r.totalBasePoints, r.totalTpCost));
        sb.append(String.format("Vida Máx: %.1f HP | Defesa X: %.1f (mult %.2fx) | Esquiva: %.0f%% | -CD: %.0f%% | +Vel: %.0f%%\n",
            r.maxHealth, r.defenseFactorX, r.damageReductionMultiplier,
            r.dodgeChance * 100.0D, r.cooldownReduction * 100.0D, r.moveSpeedBonus * 100.0D));
        sb.append(String.format("Melee Punho: %.1f/golpe | %.2f atk/s teor. (%.2f ef.) -> DPS: %.1f teor. | %.1f ef.\n",
            r.meleeHitFist, r.fistApsTheoretical, r.fistApsEffective, r.meleeDpsFistTheoretical, r.meleeDpsFistEffective));
        sb.append(String.format("Melee Espada(+7): %.1f/golpe | %.2f atk/s teor. (%.2f ef.) -> DPS: %.1f teor. | %.1f ef.\n",
            r.meleeHitSword, r.swordApsTheoretical, r.swordApsEffective, r.meleeDpsSwordTheoretical, r.meleeDpsSwordEffective));
        sb.append(String.format("Chakra: %.0f máx | Regen: %.2f/s (combate %.2f/s) | Carga[C]: %.2f/s | Custo: %.0f%%\n",
            r.maxChakra, r.chakraRegenPerSec, r.combatChakraRegenPerSec, r.chakraChargePerSec, r.chakraCostMultiplier * 100.0F));
        sb.append(String.format("Ninjutsu Mult: %.3fx\n", r.ninjutsuMultiplier));
        sb.append("--- Jutsus (Rajada = dano/cd | Sust. = com regen/carga) ---\n");
        for (BuildSimulator.JutsuSimulation j : r.jutsus) {
            String fireNote = j.residualFireDamage > 0 ? String.format(" + %.0f fogo", j.residualFireDamage) : "";
            String kind = "Cura".equals(j.elementLabel) ? "Cura" : "Dano";
            sb.append(String.format("- %s [%s]: %s %.1f%s | CK %.1f (%dx res., regen CD %.2f) | CD %.1fs | Rajada %.1f/s | Sust %.1f/s\n",
                j.name, j.elementLabel, kind, j.damagePerCast, fireNote,
                j.effectiveChakraCost, j.maxCastsFromPool, j.combatRegenDuringCd, j.cooldownSeconds, j.burstDps, j.sustainedDps));
        }

        source.sendSuccess(new StringTextComponent(sb.toString().trim()), false);
        return 1;
    }
}
