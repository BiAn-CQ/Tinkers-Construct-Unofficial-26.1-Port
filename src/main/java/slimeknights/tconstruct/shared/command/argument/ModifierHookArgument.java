package slimeknights.tconstruct.shared.command.argument;

import com.mojang.brigadier.StringReader;
import net.minecraft.commands.arguments.SerializableArgument;
import net.minecraft.commands.suggestions.SuggestionContext;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.resources.Identifier;
import slimeknights.tconstruct.TConstruct;
import slimeknights.tconstruct.library.modifiers.ModifierHooks;
import slimeknights.tconstruct.library.module.ModuleHook;
import slimeknights.tconstruct.library.utils.IdParser;

import java.util.Arrays;
import java.util.Collection;
import java.util.concurrent.CompletableFuture;

/** Argument type for a modifier */
public class ModifierHookArgument implements SerializableArgument.ContextFree<ModuleHook<?>> {
  private static final ModifierHookArgument INSTANCE = new ModifierHookArgument();
  public static final SerializableArgument.Type<ModifierHookArgument> TYPE = SerializableArgument.singletonType(INSTANCE);

  private ModifierHookArgument() {}

  public static ModifierHookArgument modifierHook() {
    return INSTANCE;
  }

  @Override
  public SerializableArgument.Type<ModifierHookArgument> type() {
    return TYPE;
  }

  private static final Collection<String> EXAMPLES = Arrays.asList("tconstruct:tool_stats", "tconstruct:tooltip");
  private static final DynamicCommandExceptionType HOOK_NOT_FOUND = new DynamicCommandExceptionType(name -> TConstruct.makeTranslation("command", "modifier_hook.not_found", name));

  @Override
  public ModuleHook<?> parse(StringReader reader) throws CommandSyntaxException {
    Identifier loc = IdParser.read(TConstruct.MOD_ID, reader);
    ModuleHook<?> hook = ModifierHooks.LOADER.getValue(loc);
    if (hook == null) {
      throw HOOK_NOT_FOUND.create(loc);
    }
    return hook;
  }

  /** Gets a modifier from the command context */
  public static ModuleHook<?> getModifier(CommandContext<CommandSourceStack> context, String name) {
    return context.getArgument(name, ModuleHook.class);
  }

  @Override
  public CompletableFuture<Suggestions> listSuggestions(CommandContext<? extends SuggestionContext> context, SuggestionsBuilder builder) {
    return TinkerSuggestionProvider.suggestResource(TConstruct.MOD_ID, ModifierHooks.LOADER.getKeys(), builder);
  }

  @Override
  public Collection<String> getExamples() {
    return EXAMPLES;
  }
}
