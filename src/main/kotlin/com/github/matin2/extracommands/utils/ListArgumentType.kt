@file:Suppress("unused", "UnusedReceiverParameter")

package com.github.matin2.extracommands.utils

import com.mojang.brigadier.StringReader
import com.mojang.brigadier.arguments.StringArgumentType
import com.mojang.brigadier.context.CommandContext
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType
import com.mojang.brigadier.suggestion.Suggestions
import com.mojang.brigadier.suggestion.SuggestionsBuilder
import io.papermc.paper.command.brigadier.argument.ArgumentTypes
import io.papermc.paper.command.brigadier.argument.CustomArgumentType
import java.util.concurrent.CompletableFuture

companion fun <T> ArgumentTypes.list(
	list: List<T>,
	mapper: (T) -> String,
	delimiter: String = " ",
	greedy: Boolean = true,
	allowDuplicate: Boolean = false,
) = object : CustomArgumentType<List<T>, String> {
	
	private val mapped = list.associateBy(mapper)
	
	override fun getNativeType() = if (greedy) StringArgumentType.greedyString() else StringArgumentType.string()
	
	override fun parse(reader: StringReader): List<T> {
		val values = nativeType.parse(reader).lowercase().split(delimiter)
		val undefined = values.withIndex().find { it.value !in mapped.keys }
		if (undefined != null) throw SimpleCommandExceptionType { "" }.create()
		return if (allowDuplicate) values.map { mapped.getValue(it) }
		else values.toSet().map { mapped.getValue(it) }
	}
	
	override fun <S : Any> listSuggestions(
		context: CommandContext<S>,
		builder: SuggestionsBuilder
	): CompletableFuture<Suggestions> {
		val remaining = builder.remainingLowerCase
		val lastPart = remaining.substringAfterLast(delimiter).trimEnd()
		val rest = if (delimiter in remaining) remaining.substringBeforeLast(delimiter) + " " else ""
		mapped.keys.filter { it.startsWith(lastPart) }.forEach { builder.suggest(rest + it) }
		return builder.buildFuture()
	}
}
