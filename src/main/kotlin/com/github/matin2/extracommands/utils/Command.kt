@file:Suppress("unused", "UnusedReceiverParameter")

package com.github.matin2.extracommands.utils

import dev.jorel.commandapi.CommandAPICommand
import dev.jorel.commandapi.IStringTooltip
import dev.jorel.commandapi.SuggestionInfo
import dev.jorel.commandapi.arguments.Argument
import dev.jorel.commandapi.arguments.ArgumentSuggestions
import dev.jorel.commandapi.arguments.ArgumentSuggestions.stringCollectionAsync
import dev.jorel.commandapi.arguments.ArgumentSuggestions.stringsAsync
import dev.jorel.commandapi.arguments.CustomArgument
import dev.jorel.commandapi.arguments.CustomArgument.CustomArgumentException
import dev.jorel.commandapi.arguments.StringArgument
import dev.jorel.commandapi.kotlindsl.argument
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.future.future
import org.bukkit.command.CommandSender
import java.util.concurrent.CompletableFuture
import kotlin.enums.enumEntries


inline fun <reified T : Enum<T>> CommandAPICommand.enumArgument(
	nodeName: String,
	optional: Boolean = false,
	block: Argument<*>.() -> Unit = {}
) = argument(CustomArgument<T, String>(StringArgument(nodeName)) { info ->
	runCatching { enumValueOf<T>(info.input().uppercase()) }.getOrElse { _ ->
		throw CustomArgumentException.fromString("Not a valid input. Valid inputs are: ${enumEntries<T>().map { it.name.lowercase() }}")
	}
}.setOptional(optional).replaceSuggestions(ArgumentSuggestions.stringCollection {
	enumEntries<T>().map { it.name.lowercase() }
}), block)

private typealias SuggestionProvider<CommandSender, ReturnType> = suspend (info: SuggestionInfo<CommandSender>) -> ReturnType

context(scope: CoroutineScope)
companion inline fun <Sender : CommandSender> ArgumentSuggestions.asyncStringCollection(
	crossinline suggestions: SuggestionProvider<CommandSender, Collection<String>>
): ArgumentSuggestions<Sender> {
	var future: CompletableFuture<Collection<String>>? = null
	return stringCollectionAsync {
		future?.cancel(true)
		future = scope.future(Dispatchers.Default) { suggestions(it) }
		future
	}
}

context(scope: CoroutineScope)
companion inline fun <Sender : CommandSender> ArgumentSuggestions.asyncStrings(
	crossinline suggestions: SuggestionProvider<CommandSender, Array<String>>
): ArgumentSuggestions<Sender> {
	var future: CompletableFuture<Array<String>>? = null
	return stringsAsync {
		future?.cancel(true)
		future = scope.future(Dispatchers.Default) { suggestions(it) }
		future
	}
}

context(scope: CoroutineScope)
companion inline fun <Sender : CommandSender> ArgumentSuggestions.asyncStringTooltipCollection(
	crossinline suggestions: SuggestionProvider<CommandSender, Collection<IStringTooltip>>
): ArgumentSuggestions<Sender> {
	var future: CompletableFuture<Collection<IStringTooltip>>? = null
	return stringsWithTooltipsCollectionAsync {
		future?.cancel(true)
		future = scope.future(Dispatchers.Default) { suggestions(it) }
		future
	}
}

context(scope: CoroutineScope)
companion inline fun <Sender : CommandSender> ArgumentSuggestions.asyncStringTooltips(
	crossinline suggestions: SuggestionProvider<CommandSender, Array<IStringTooltip>>
): ArgumentSuggestions<Sender> {
	var future: CompletableFuture<Array<IStringTooltip>>? = null
	return stringsWithTooltipsAsync {
		future?.cancel(true)
		future = scope.future(Dispatchers.Default) { suggestions(it) }
		future
	}
}
