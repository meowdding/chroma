package me.owdding.chroma.gradient.util

import org.joml.Vector2f

public enum class GradientDirection(public val vec: Vector2f) {
    LEFT(Vector2f(1f, 0f)),
    RIGHT(Vector2f(-1f, 0f)),
    UP(Vector2f(0f, -1f)),
    DOWN(Vector2f(0f, 1f)),
    DOWN_LEFT(Vector2f(1f, 1f)),
    DOWN_RIGHT(Vector2f(-1f, 1f)),
    UP_LEFT(Vector2f(1f, -1f)),
    UP_RIGHT(Vector2f(-1f, -1f)),
    ;

    private val formattedName = name.lowercase().split("_").joinToString(" ") { it.replaceFirstChar { it.uppercase() } }
    public override fun toString(): String = formattedName
}
