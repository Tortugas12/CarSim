package com.tortugas12.carsim.game.save

import com.tortugas12.carsim.game.roundHalfUp
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.doubleOrNull

/** Reading values that might be missing or of the wrong kind. Those come back as null. */
internal fun JsonObject.child(name: String) = this[name] as? JsonObject
internal fun JsonObject.text(name: String) = this[name].asText()
internal fun JsonObject.number(name: String) = this[name].asNumber()
internal fun JsonObject.whole(name: String) = this[name].asWhole()

internal fun JsonElement?.asText() = (this as? JsonPrimitive)?.takeIf { it.isString }?.content
internal fun JsonElement?.asNumber() =
    (this as? JsonPrimitive)?.takeIf { !it.isString }?.doubleOrNull?.takeIf { it.isFinite() }

internal fun JsonElement?.asWhole() = asNumber()?.let(::roundHalfUp)
