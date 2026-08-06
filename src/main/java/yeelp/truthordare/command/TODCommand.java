package yeelp.truthordare.command;

import com.google.common.base.Predicates;
import com.google.common.collect.Iterators;
import com.mojang.brigadier.Command;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.command.permission.Permission.Level;
import net.minecraft.command.permission.PermissionLevel;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.text.Text;
import org.jetbrains.annotations.Nullable;
import yeelp.truthordare.ModConsts.TODInitialization;
import yeelp.truthordare.api.TODAPI;
import yeelp.truthordare.event.handler.TODEffectTracker;
import yeelp.truthordare.meta.NeedsInitialization;
import yeelp.truthordare.meta.NeedsInitialization.Initializer;
import yeelp.truthordare.model.ITruthOrDare;
import yeelp.truthordare.model.PlayerTruthOrDareEffectState;
import yeelp.truthordare.model.TruthOrDareRegistry;
import yeelp.truthordare.model.TruthOrDareRegistryEntry;

import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.ToIntFunction;

@NeedsInitialization(name = TODInitialization.TOD_COMMAND)
public final class TODCommand {

    private static final String TRUTH_ARG_NAME = "truth", DARE_ARG_NAME = "dare";

    @Initializer
    public static void register() {
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, env) -> dispatcher.register(CommandManager.literal("tod").requires((ctx) -> ctx.getPermissions().hasPermission(new Level(PermissionLevel.ADMINS)))
                .then(TODSubCommand("apply", TruthOrDareOption::applyCommand, TODCommand::applyTruthOrDare))
                .then(TODSubCommand("isActive", TruthOrDareOption::isActiveCommand, null))
                .then(TODSubCommand("clear", TruthOrDareOption::clearCommand, TODCommand::clearAllTruthsAndDares))
                .then(TODSubCommand("applicable", TruthOrDareOption::applicableCommand, (src) -> applicableTruthsAndDaresSatisfyingFilter(src, Predicates.alwaysTrue())))
                .then(CommandManager.literal("promptTruthOrDare").executes((ctx) -> {
                    PlayerEntity player = ctx.getSource().getPlayer();
                    TODAPI.mutator.modifyEffectState(player, PlayerTruthOrDareEffectState::endGracePeriod);
                    TODEffectTracker.prompt(player);
                    return Command.SINGLE_SUCCESS;
                }))
                .then(CommandManager.literal("gracePeriod").then(CommandManager.argument("time", IntegerArgumentType.integer(0))).executes((ctx) -> {
                    TODAPI.mutator.modifyEffectState(ctx.getSource().getPlayer(), (ptodes) -> ptodes.grantGracePeriod(IntegerArgumentType.getInteger(ctx, "time")));
                    return Command.SINGLE_SUCCESS;
                }))
        ));
    }

    private static LiteralArgumentBuilder<ServerCommandSource> TODSubCommand(String name, Function<TruthOrDareOption, LiteralArgumentBuilder<ServerCommandSource>> subcommand, @Nullable ToIntFunction<ServerCommandSource> noArgsOption) {
        LiteralArgumentBuilder<ServerCommandSource> builder = CommandManager.literal(name)
                .then(subcommand.apply(TruthOrDareOption.TRUTH))
                .then(subcommand.apply(TruthOrDareOption.DARE));
        if(noArgsOption != null) {
            return builder.executes((ctx) -> noArgsOption.applyAsInt(ctx.getSource()));
        }
        return builder;
    }

    @SuppressWarnings("SameReturnValue")
    private static int applyTruthOrDare(ServerCommandSource src) {
        ITruthOrDare tod = TruthOrDareRegistry.getRandomTruthOrDare();
        TODAPI.mutator.addNewTruthOrDare(src.getPlayer(), tod);
        sendFeedbackAndDescription(src, tod);
        return Command.SINGLE_SUCCESS;
    }

    private static int clearAllTruthsAndDares(ServerCommandSource src) {
        int count = Iterators.size(TODAPI.accessor.getPlayerTruthOrDareEffectState(src.getPlayer()).iterator());
        TODAPI.mutator.clear(src.getPlayer());
        src.sendFeedback(() -> Text.literal("Success!"), false);
        return count;
    }

    private static void sendFeedbackAndDescription(ServerCommandSource src, ITruthOrDare tod) {
        src.sendFeedback(() -> Text.literal("Success!"), false);
        src.sendFeedback(() -> Text.literal(tod.getDescription()), false);
    }

    @SuppressWarnings("SameReturnValue")
    private static int applicableTruthsAndDaresSatisfyingFilter(ServerCommandSource src, Predicate<TruthOrDareRegistryEntry> filter) {
        StringBuilder result = TruthOrDareRegistry.getAllTruthsAndDares().filter(filter.and((entry) -> entry.applicable(src.getPlayer()))).map(TruthOrDareRegistryEntry::getName).reduce(new StringBuilder(), (sb1, sb2) -> sb1.append(", ").append(sb2), StringBuilder::append);
        result.delete(0, 2);
        src.sendFeedback(() -> Text.literal(result.toString()), false);
        return Command.SINGLE_SUCCESS;
    }

    private record GetEntryExceptionSupplier(String type) implements Function<String, CommandSyntaxException> {
        private static final String GET_ENTRY_EXCEPTION_MSG_TEMPLATE = "The %s %s doesn't exist!";

        @Override
        public CommandSyntaxException apply(String t) {
            return new DynamicCommandExceptionType((name) -> Text.literal(String.format(GET_ENTRY_EXCEPTION_MSG_TEMPLATE, this.type(), t))).create(t);
        }
    }

    // @formatter:off
    private record TruthOrDareSuggestionProvider(Predicate<TruthOrDareRegistryEntry> filter) implements SuggestionProvider<ServerCommandSource> {
        // @formatter:on
        @Override
        public CompletableFuture<Suggestions> getSuggestions(CommandContext<ServerCommandSource> commandContext, SuggestionsBuilder builder) {
            TruthOrDareRegistry.getAllTruthsAndDares().filter(this.filter).map(TruthOrDareRegistryEntry::getName).forEach(builder::suggest);
            return builder.buildFuture();
        }
    }

    private enum TruthOrDareOption implements Predicate<TruthOrDareRegistryEntry> {
        TRUTH(TRUTH_ARG_NAME) {
            @Override
            public boolean test(TruthOrDareRegistryEntry truthOrDareRegistryEntry) {
                return truthOrDareRegistryEntry.isTruth();
            }

            @Override
            protected ITruthOrDare getRandom() {
                return TruthOrDareRegistry.getRandomTruth();
            }
        },
        DARE(DARE_ARG_NAME) {
            @Override
            public boolean test(TruthOrDareRegistryEntry truthOrDareRegistryEntry) {
                return truthOrDareRegistryEntry.isDare();
            }

            @Override
            protected ITruthOrDare getRandom() {
                return TruthOrDareRegistry.getRandomDare();
            }
        };

        private final GetEntryExceptionSupplier exceptionSup;
        private final RequiredArgumentBuilder<ServerCommandSource, String> argumentBuilder;
        private final String argName;
        private final SubCommand applyCommand, isActiveCommand, clearCommand, applicableCommand;

        TruthOrDareOption(String argName) {
            this.argName = argName;
            this.exceptionSup = new GetEntryExceptionSupplier(this.argName);
            this.argumentBuilder = CommandManager.argument(this.argName, StringArgumentType.word()).suggests(new TruthOrDareSuggestionProvider(this));
            this.applyCommand = new SubCommand(this::apply);
            this.isActiveCommand = new SubCommand(this::checkEffect);
            this.clearCommand = new SubCommand(this::remove);
            this.applicableCommand = new SubCommand(this::applicable);
        }

        TruthOrDareRegistryEntry getEntryOrThrow(String effect) throws CommandSyntaxException {
            return getTODRegistryEntry(effect, this).orElseThrow(() -> this.getGetEntryCommandExceptionCreator().apply(effect));
        }

        Function<String, CommandSyntaxException> getGetEntryCommandExceptionCreator() {
            return this.exceptionSup;
        }

        RequiredArgumentBuilder<ServerCommandSource, String> getArgumentNode() {
            return this.argumentBuilder;
        }

        String getEffectArg(CommandContext<ServerCommandSource> ctx) {
            return StringArgumentType.getString(ctx, this.argName);
        }

        int remove(ServerCommandSource src, String effect) throws CommandSyntaxException {
            PlayerEntity player = src.getPlayer();
            int result;
            String msg = "Success!";
            if(TODAPI.mutator.removeTruthOrDare(player, this.getEntryOrThrow(effect))) {
                result = Command.SINGLE_SUCCESS;
            }
            else {
                msg = "Effect not present...";
                result = 0;
            }
            final Text text = Text.literal(msg);
            src.sendFeedback(() -> text, false);
            return result;
        }

        int checkEffect(ServerCommandSource src, String effect) throws CommandSyntaxException {
            boolean active = TODAPI.accessor.isTruthOrDareActive(src.getPlayer(), this.getEntryOrThrow(effect));
            src.sendFeedback(() -> Text.literal(active ? "Yes!" : "No."), false);
            return active ? Command.SINGLE_SUCCESS : 0;
        }

        int applicable(ServerCommandSource src, @Nullable String effect) throws CommandSyntaxException {
            if(effect == null) {
                return applicableTruthsAndDaresSatisfyingFilter(src, this);
            }
            boolean applicable = this.getEntryOrThrow(effect).applicable(src.getPlayer());
            src.sendFeedback(() -> Text.literal(applicable ? "Yes!" : "No."), false);
            return applicable ? Command.SINGLE_SUCCESS : 0;
        }

        @SuppressWarnings("SameReturnValue")
        int apply(ServerCommandSource src, String effect) throws CommandSyntaxException {
            ITruthOrDare tod = effect == null ? this.getRandom() : this.getEntryOrThrow(effect).createTruthOrDare();
            TODAPI.mutator.addNewTruthOrDare(src.getPlayer(), tod);
            sendFeedbackAndDescription(src, tod);
            return Command.SINGLE_SUCCESS;
        }

        LiteralArgumentBuilder<ServerCommandSource> applyCommand() {
            return this.command(this.applyCommand, true);
        }

        LiteralArgumentBuilder<ServerCommandSource> isActiveCommand() {
            return this.command(this.isActiveCommand, false);
        }

        LiteralArgumentBuilder<ServerCommandSource> clearCommand() {
            return this.command(this.clearCommand, false);
        }

        LiteralArgumentBuilder<ServerCommandSource> applicableCommand() {
            return this.command(this.applicableCommand, true);
        }

        private LiteralArgumentBuilder<ServerCommandSource> command(SubCommand subCommand, boolean noArgsOption) {
            LiteralArgumentBuilder<ServerCommandSource> builder = CommandManager.literal(this.argName)
                    .then(this.getArgumentNode()
                            .executes(subCommand.createCommand()));
            if(noArgsOption) {
                return builder.executes(subCommand.createNoArgsCommand());
            }
            return builder;
        }

        protected abstract ITruthOrDare getRandom();

        private static Optional<TruthOrDareRegistryEntry> getTODRegistryEntry(String effect, Predicate<TruthOrDareRegistryEntry> check) {
            return Optional.ofNullable(TruthOrDareRegistry.getEntry(effect)).filter(check);
        }

        private final class SubCommand {
            @FunctionalInterface
            private interface CommandAction {
                int perform(ServerCommandSource src, String arg) throws CommandSyntaxException;
            }

            private final CommandAction action;

            SubCommand(CommandAction action) {
                this.action = action;
            }

            Command<ServerCommandSource> createCommand() {
                return this.createCommand(TruthOrDareOption.this::getEffectArg);
            }

            Command<ServerCommandSource> createNoArgsCommand() {
                return this.createCommand((ctx) -> null);
            }

            private Command<ServerCommandSource> createCommand(Function<CommandContext<ServerCommandSource>, String> argGenerator) {
                return (ctx) -> this.action.perform(ctx.getSource(), argGenerator.apply(ctx));
            }
        }
    }
}
