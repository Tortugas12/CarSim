package com.tortugas12.carsim.render.engine

import com.tortugas12.carsim.game.engine.Puff
import com.tortugas12.carsim.sim.reference.flag
import com.tortugas12.carsim.sim.reference.number
import com.tortugas12.carsim.sim.reference.obj
import com.tortugas12.carsim.sim.reference.text
import com.tortugas12.carsim.sim.reference.toBuild
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.float

/** The scenes that tools/reference/export-pictures.js drew with the original game. */
private val recorded: List<JsonObject> by lazy {
    val text = checkNotNull(Scene::class.java.getResource("/pictures/scenes.json")).readText()
    Json.parseToJsonElement(text).jsonArray.map { it.jsonObject }
}

private object Scene

fun sceneNames() = recorded.map { it.text("name") }

fun sceneNamed(name: String): EngineScene {
    val scene = recorded.first { it.text("name") == name }
    val live = scene.obj("live")
    fun value(key: String) = live.number(key).toFloat()
    fun each(key: String) = live.getValue(key).jsonArray.map { it.jsonPrimitive.float }
    return EngineScene(
        build = scene.obj("build").toBuild(),
        crankAngle = value("angle"), load = value("load"), throttle = value("thr"), airFlow = value("flow"),
        turboAngle = value("turbine"), clock = value("clock"),
        shakeX = value("jx") * value("shake"), shakeY = value("jy") * value("shake"),
        flicker = value("fr"), coolant = value("T"), exhaustHeat = value("egt"), wear = value("harm"),
        isFiring = !live.flag("nofire"), misfire = value("miss"),
        trouble = Trouble(
            value("knock"), value("flo"), live.flag("lean"), live.flag("lifted"), live.flag("hot"),
            live.flag("slipping"), live.flag("blown"),
        ),
        fire = each("lamps"), missed = each("dead"),
        puffs = live.getValue("smoke").jsonArray.map { it.jsonObject }.map(::puff),
    )
}

private fun puff(from: JsonObject) =
    Puff(from.number("r"), isOily = "oil" in from, isFlame = "fire" in from).apply {
        x = from.number("x")
        y = from.number("y")
        life = from.number("life")
    }
