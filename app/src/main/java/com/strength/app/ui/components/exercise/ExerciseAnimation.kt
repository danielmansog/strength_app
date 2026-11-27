package com.strength.app.ui.components.exercise

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import com.strength.app.data.local.model.MuscleGroup
import com.strength.app.ui.theme.AccentSuccess
import com.strength.app.ui.theme.AccentWarning
import com.strength.app.ui.theme.TextPrimary
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.sin
import kotlin.math.sqrt

private const val GROUND_Y = 0.92f
private const val PI_F = Math.PI.toFloat()

// Grosores relativos al lado del cuadrado.
private const val W_TORSO = 0.075f
private const val W_NECK = 0.03f
private const val W_UPPER_ARM = 0.042f
private const val W_FOREARM = 0.036f
private const val W_THIGH = 0.05f
private const val W_SHIN = 0.04f
private const val W_FOOT = 0.03f
private const val HEAD_RADIUS = 0.056f
private const val HIGHLIGHT_EXTRA = 0.008f

/**
 * Muñeco animado que muestra el movimiento de un ejercicio.
 * Va de la pose A a la B y vuelve, con una breve pausa en cada extremo. Las articulaciones se
 * recalculan en cada fotograma (cinemática inversa), así que los huesos no se encogen a mitad
 * del recorrido y las manos o los pies apoyados no se despegan. La zona muscular de
 * [ExerciseMotion.muscle] se pinta con [highlightColor]. Cuadrado: el ancho decide el tamaño.
 */
@Composable
internal fun ExerciseAnimation(
    motion: ExerciseMotion,
    modifier: Modifier = Modifier,
    bodyColor: Color = TextPrimary,
    accentColor: Color = AccentSuccess,
    highlightColor: Color = AccentWarning
) {
    val def = remember(motion.pattern) { motionDef(motion.pattern) }
    val cycle = def.durationMillis * 2
    val hold = (cycle * 0.12f).toInt()
    val half = cycle / 2
    val transition = rememberInfiniteTransition(label = "exercise-motion")
    val progress by transition.animateFloat(
        initialValue = 0f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = keyframes {
                durationMillis = cycle
                0f at 0
                0f at hold using FastOutSlowInEasing
                1f at half
                1f at half + hold using FastOutSlowInEasing
            },
            repeatMode = RepeatMode.Restart
        ),
        label = "exercise-motion-progress"
    )

    Canvas(modifier = modifier.aspectRatio(1f)) {
        val pose = interpolatePose(def.poseA, def.poseB, progress)
        drawMotion(def, pose, motion, bodyColor, accentColor, highlightColor)
    }
}

// ---------------------------------------------------------------------------
// Interpolación
// ---------------------------------------------------------------------------

private fun lerp(a: Float, b: Float, t: Float) = a + (b - a) * t

private fun lerp(a: Offset, b: Offset, t: Float) = Offset(lerp(a.x, b.x, t), lerp(a.y, b.y, t))

private fun angleOf(from: Offset, to: Offset) = atan2(to.y - from.y, to.x - from.x)

private fun lerpAngle(a: Float, b: Float, t: Float): Float {
    var d = (b - a) % (2 * PI_F)
    if (d > PI_F) d -= 2 * PI_F
    if (d < -PI_F) d += 2 * PI_F
    return a + d * t
}

/** Segmento rígido: interpola su ángulo y su longitud y lo coloca a partir de [origin]. */
private fun segment(origin: Offset, a0: Offset, a1: Offset, b0: Offset, b1: Offset, t: Float): Offset {
    val angle = lerpAngle(angleOf(a0, a1), angleOf(b0, b1), t)
    val length = lerp((a1 - a0).getDistance(), (b1 - b0).getDistance(), t)
    return Offset(origin.x + cos(angle) * length, origin.y + sin(angle) * length)
}

/**
 * Cadena de dos huesos. Si la articulación intermedia está fija respecto al origen (aislamiento
 * monoarticular como curl, extensión/curl de pierna o tríceps), rota el segmento distal en arco
 * circular puro para evitar que el codo/rodilla salte o se invierta a mitad de recorrido.
 */
private fun limb(
    origin: Offset,
    originA: Offset, jointA: Offset, endA: Offset,
    originB: Offset, jointB: Offset, endB: Offset,
    t: Float
): Pair<Offset, Offset> {
    if ((originA - originB).getDistanceSquared() < 1e-5f && (jointA - jointB).getDistanceSquared() < 1e-5f) {
        val joint = origin + (jointA - originA)
        val end = segment(joint, jointA, endA, jointB, endB, t)
        return Pair(joint, end)
    }
    val l1 = lerp((jointA - originA).getDistance(), (jointB - originB).getDistance(), t)
    val l2 = lerp((endA - jointA).getDistance(), (endB - jointB).getDistance(), t)
    return twoBone(origin, lerp(endA, endB, t), max(l1, 1e-3f), max(l2, 1e-3f), lerp(jointA, jointB, t))
}

private fun twoBone(origin: Offset, target: Offset, l1: Float, l2: Float, hint: Offset): Pair<Offset, Offset> {
    var delta = target - origin
    var dist = delta.getDistance()
    var end = target
    val maxReach = l1 + l2 - 1e-3f
    if (dist > maxReach) {
        end = origin + delta * (maxReach / dist)
        delta = end - origin
        dist = maxReach
    }
    if (dist < 1e-5f) return Pair(origin + Offset(0f, l1), end)
    val d = max(dist, abs(l1 - l2) + 1e-3f)
    val a = (l1 * l1 - l2 * l2 + d * d) / (2 * d)
    val h = sqrt(max(l1 * l1 - a * a, 0f))
    val u = delta / dist
    val p = origin + u * a
    val c1 = Offset(p.x - u.y * h, p.y + u.x * h)
    val c2 = Offset(p.x + u.y * h, p.y - u.x * h)
    val joint = if ((c1 - hint).getDistanceSquared() < (c2 - hint).getDistanceSquared()) c1 else c2
    return Pair(joint, end)
}

private fun interpolatePose(a: MotionPose, b: MotionPose, t: Float): MotionPose {
    if (t <= 0f) return a
    if (t >= 1f) return b
    val hip = lerp(a.hip, b.hip, t)
    val neck = segment(hip, a.hip, a.neck, b.hip, b.neck, t)
    val head = segment(neck, a.neck, a.head, b.neck, b.head, t)
    val (elbowN, handN) = limb(neck, a.neck, a.elbowN, a.handN, b.neck, b.elbowN, b.handN, t)
    val (elbowF, handF) = limb(neck, a.neck, a.elbowF, a.handF, b.neck, b.elbowF, b.handF, t)
    val (kneeN, footN) = limb(hip, a.hip, a.kneeN, a.footN, b.hip, b.kneeN, b.footN, t)
    val (kneeF, footF) = limb(hip, a.hip, a.kneeF, a.footF, b.hip, b.kneeF, b.footF, t)
    return MotionPose(
        head = head,
        neck = neck,
        hip = hip,
        elbowN = elbowN,
        handN = handN,
        kneeN = kneeN,
        footN = footN,
        toeN = segment(footN, a.footN, a.toeN, b.footN, b.toeN, t),
        elbowF = elbowF,
        handF = handF,
        kneeF = kneeF,
        footF = footF,
        toeF = segment(footF, a.footF, a.toeF, b.footF, b.toeF, t)
    )
}

// ---------------------------------------------------------------------------
// Dibujo
// ---------------------------------------------------------------------------

/** Qué partes del cuerpo se resaltan para cada grupo muscular. */
private class Highlight(
    val torsoFrom: Float = 0f,
    val torsoTo: Float = 0f,
    val upperArm: Float = 0f,
    val thigh: Float = 0f,
    val shin: Boolean = false,
    val shoulderDot: Boolean = false,
    val hipDot: Boolean = false
) {
    val torso get() = torsoTo > torsoFrom
}

private fun highlightFor(muscle: MuscleGroup?): Highlight? = when (muscle) {
    MuscleGroup.CHEST -> Highlight(torsoFrom = 0f, torsoTo = 0.45f)
    MuscleGroup.BACK -> Highlight(torsoFrom = 0f, torsoTo = 0.8f)
    MuscleGroup.CORE -> Highlight(torsoFrom = 0.4f, torsoTo = 1f)
    MuscleGroup.SHOULDERS -> Highlight(upperArm = 0.45f, shoulderDot = true)
    MuscleGroup.BICEPS, MuscleGroup.TRICEPS -> Highlight(upperArm = 1f)
    MuscleGroup.QUADS, MuscleGroup.HAMSTRINGS -> Highlight(thigh = 1f)
    MuscleGroup.GLUTES -> Highlight(thigh = 0.35f, hipDot = true)
    MuscleGroup.CALVES -> Highlight(shin = true)
    MuscleGroup.FULL_BODY -> Highlight(torsoFrom = 0f, torsoTo = 1f, thigh = 1f)
    MuscleGroup.OTHER, null -> null
}

private fun DrawScope.drawMotion(
    def: MotionDef,
    pose: MotionPose,
    motion: ExerciseMotion,
    body: Color,
    accent: Color,
    highlightColor: Color
) {
    val w = size.width
    val h = size.height
    val unit = minOf(w, h)
    fun p(o: Offset) = Offset(o.x * w, o.y * h)
    fun seg(color: Color, a: Offset, b: Offset, width: Float) =
        drawLine(color, p(a), p(b), strokeWidth = unit * width, cap = StrokeCap.Round)

    val side = def.view == MotionView.SIDE
    val farAlpha = if (side) 0.32f else 1f
    val propColor = body.copy(alpha = 0.42f)
    val hl = highlightFor(motion.muscle)

    // Suelo
    drawLine(
        body.copy(alpha = 0.25f),
        Offset(0.03f * w, GROUND_Y * h),
        Offset(0.97f * w, GROUND_Y * h),
        strokeWidth = unit * 0.006f
    )

    // Escenario: bancos y barras
    for (prop in def.props) {
        when (prop) {
            is MotionProp.Bench -> {
                for (f in floatArrayOf(0.12f, 0.88f)) {
                    val leg = Offset(lerp(prop.x1, prop.x2, f), lerp(prop.y1, prop.y2, f))
                    seg(propColor, leg, Offset(leg.x, GROUND_Y), 0.018f)
                    seg(propColor, Offset(leg.x - 0.03f, GROUND_Y), Offset(leg.x + 0.03f, GROUND_Y), 0.014f)
                }
                seg(body.copy(alpha = 0.5f), Offset(prop.x1, prop.y1), Offset(prop.x2, prop.y2), 0.05f)
            }
            is MotionProp.Rail -> seg(propColor, Offset(prop.x1, prop.y1), Offset(prop.x2, prop.y2), 0.028f)
        }
    }

    // Columna de la polea cuando el anclaje está en un lateral
    val anchor = def.anchor
    val anchors = when {
        anchor == null || motion.equipment != MotionEquipment.CABLE -> emptyList()
        side -> listOf(anchor)
        else -> listOf(anchor, Offset(1f - anchor.x, anchor.y))
    }
    for (a in anchors) {
        if (a.x < 0.15f || a.x > 0.85f) {
            seg(propColor, Offset(a.x, minOf(a.y, 0.06f)), Offset(a.x, GROUND_Y), 0.03f)
        }
    }

    fun drawLimbs(far: Boolean, color: Color) {
        val elbow = if (far) pose.elbowF else pose.elbowN
        val hand = if (far) pose.handF else pose.handN
        val knee = if (far) pose.kneeF else pose.kneeN
        val foot = if (far) pose.footF else pose.footN
        val toe = if (far) pose.toeF else pose.toeN
        val hlColor = highlightColor.copy(alpha = color.alpha)

        seg(color, pose.neck, elbow, W_UPPER_ARM)
        seg(color, elbow, hand, W_FOREARM)
        seg(color, pose.hip, knee, W_THIGH)
        seg(color, knee, foot, W_SHIN)
        seg(color, foot, toe, W_FOOT)

        if (hl != null) {
            if (hl.upperArm > 0f) {
                seg(hlColor, pose.neck, lerp(pose.neck, elbow, hl.upperArm), W_UPPER_ARM + HIGHLIGHT_EXTRA)
            }
            if (hl.thigh > 0f) {
                seg(hlColor, pose.hip, lerp(pose.hip, knee, hl.thigh), W_THIGH + HIGHLIGHT_EXTRA)
            }
            if (hl.shin) seg(hlColor, knee, foot, W_SHIN + HIGHLIGHT_EXTRA)
        }
    }

    fun drawTorso() {
        seg(body, pose.hip, pose.neck, W_TORSO)
        seg(body, pose.neck, pose.head, W_NECK)
        drawCircle(body, radius = unit * HEAD_RADIUS, center = p(pose.head))
        if (hl != null) {
            if (hl.torso) {
                seg(
                    highlightColor,
                    lerp(pose.neck, pose.hip, hl.torsoFrom),
                    lerp(pose.neck, pose.hip, hl.torsoTo),
                    W_TORSO + HIGHLIGHT_EXTRA
                )
            }
            if (hl.hipDot) drawCircle(highlightColor, radius = unit * 0.05f, center = p(pose.hip))
            if (hl.shoulderDot) drawCircle(highlightColor, radius = unit * 0.042f, center = p(pose.neck))
        }
    }

    if (side) {
        // Perfil: lado lejano atenuado, luego el tronco, luego el lado cercano.
        drawLimbs(far = true, color = body.copy(alpha = farAlpha))
        drawTorso()
        drawLimbs(far = false, color = body)
    } else {
        drawLimbs(far = true, color = body)
        drawLimbs(far = false, color = body)
        drawTorso()
    }

    drawEquipment(def, pose, motion.equipment, accent, side, unit, ::p)
}

private fun DrawScope.drawEquipment(
    def: MotionDef,
    pose: MotionPose,
    equipment: MotionEquipment,
    accent: Color,
    side: Boolean,
    unit: Float,
    p: (Offset) -> Offset
) {
    val handN = p(pose.handN)
    val handF = p(pose.handF)
    when (equipment) {
        MotionEquipment.BARBELL -> if (side) {
            // De perfil la barra se ve de punta: un disco con su centro.
            drawCircle(accent, radius = unit * 0.075f, center = handN, style = Stroke(width = unit * 0.022f))
            drawCircle(accent, radius = unit * 0.018f, center = handN)
        } else {
            val ext = unit * 0.08f
            drawLine(
                accent,
                Offset(handN.x - ext, handN.y),
                Offset(handF.x + ext, handF.y),
                strokeWidth = unit * 0.02f,
                cap = StrokeCap.Round
            )
        }
        MotionEquipment.DUMBBELL -> {
            drawCircle(accent, radius = unit * 0.034f, center = handN)
            if (pose.handF != pose.handN) {
                drawCircle(
                    accent.copy(alpha = if (side) 0.5f else 1f),
                    radius = unit * 0.034f,
                    center = handF
                )
            }
        }
        MotionEquipment.CABLE -> {
            val anchor = def.anchor ?: return
            if (!side && abs(anchor.x - 0.5f) < 0.02f) {
                // Polea central (ej. jalón al pecho): cable vertical hasta la barra móvil entre las manos.
                val barMid = Offset((pose.handN.x + pose.handF.x) * 0.5f, (pose.handN.y + pose.handF.y) * 0.5f)
                drawLine(accent, p(anchor), p(barMid), strokeWidth = unit * 0.012f)
                drawCircle(accent, radius = unit * 0.02f, center = p(anchor), style = Stroke(width = unit * 0.012f))
                val ext = unit * 0.05f
                drawLine(
                    accent,
                    Offset(handN.x - ext, handN.y),
                    Offset(handF.x + ext, handF.y),
                    strokeWidth = unit * 0.022f,
                    cap = StrokeCap.Round
                )
            } else {
                val pairs = buildList {
                    add(anchor to pose.handN)
                    if (!side) add(Offset(1f - anchor.x, anchor.y) to pose.handF)
                }
                for ((a, hand) in pairs) {
                    drawLine(accent, p(a), p(hand), strokeWidth = unit * 0.01f)
                    drawCircle(accent, radius = unit * 0.02f, center = p(a), style = Stroke(width = unit * 0.012f))
                }
            }
        }
        MotionEquipment.WHEEL -> {
            drawCircle(accent, radius = unit * 0.045f, center = handN, style = Stroke(width = unit * 0.02f))
            drawCircle(accent, radius = unit * 0.012f, center = handN)
        }
        MotionEquipment.NONE, MotionEquipment.MACHINE, MotionEquipment.BODYWEIGHT -> Unit
    }
}
