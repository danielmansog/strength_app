package com.strength.app.ui.components.exercise

import androidx.compose.ui.geometry.Offset

/**
 * Modelo de la animación de ejercicios (muñeco de palos).
 * Coordenadas normalizadas 0..1 dentro de un cuadrado; el suelo está en y = 0.92.
 * Las poses concretas viven en MotionPatterns.kt (generado).
 */

/** Vista: SIDE = perfil (extremidades lejanas atenuadas); FRONT = frontal (izq/der simétricas). */
internal enum class MotionView { SIDE, FRONT }

/** Qué se dibuja en las manos o en el anclaje del cable. */
internal enum class MotionEquipment { NONE, BARBELL, DUMBBELL, CABLE, MACHINE, BODYWEIGHT, WHEEL }

/** Elementos fijos de la escena (banco, barra, jaula). */
internal sealed interface MotionProp {
    /** Banco: tablero con dos patas hasta el suelo. */
    data class Bench(val x1: Float, val y1: Float, val x2: Float, val y2: Float) : MotionProp

    /** Barra o soporte sin patas. */
    data class Rail(val x1: Float, val y1: Float, val x2: Float, val y2: Float) : MotionProp
}

/**
 * Posición de todas las articulaciones en un instante.
 * "N" = extremidad cercana a la cámara, "F" = lejana (en vista FRONT, la lejana es el espejo).
 */
internal data class MotionPose(
    val head: Offset,
    val neck: Offset,
    val hip: Offset,
    val elbowN: Offset,
    val handN: Offset,
    val kneeN: Offset,
    val footN: Offset,
    val toeN: Offset,
    val elbowF: Offset,
    val handF: Offset,
    val kneeF: Offset,
    val footF: Offset,
    val toeF: Offset
)

/** Definición completa de un patrón: dos poses que se interpolan en bucle (ida y vuelta). */
internal data class MotionDef(
    val view: MotionView,
    val durationMillis: Int,
    val anchor: Offset?,
    val props: List<MotionProp>,
    val poseA: MotionPose,
    val poseB: MotionPose
)
