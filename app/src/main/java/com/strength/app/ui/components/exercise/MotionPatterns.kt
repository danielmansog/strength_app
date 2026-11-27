// Poses de los patrones de movimiento. Las coordenadas se calcularon con un script auxiliar de Python
// (no incluido en el repositorio); para cambiar una pose, editar aquí directamente.
package com.strength.app.ui.components.exercise

import androidx.compose.ui.geometry.Offset

internal enum class MotionPattern {
    BENCH_PRESS,
    INCLINE_PRESS,
    DECLINE_PRESS,
    FLY,
    CABLE_FLY,
    DIP_BARS,
    DIP_BENCH,
    SQUAT,
    SQUAT_MACHINE,
    LEG_PRESS,
    LUNGE,
    BULGARIAN_SPLIT_SQUAT,
    LEG_EXTENSION,
    LEG_CURL_SEATED,
    LEG_CURL_LYING,
    HIP_THRUST,
    ABDUCTOR,
    RDL,
    DEADLIFT,
    PULLUP,
    PULLDOWN,
    ROW_BENT,
    REAR_DELT_FLY,
    ROW_SEATED_CABLE,
    ROW_ONE_ARM,
    STRAIGHT_ARM_PULLDOWN,
    OVERHEAD_PRESS,
    LATERAL_RAISE,
    LATERAL_RAISE_CABLE,
    FACE_PULL,
    CURL,
    INCLINE_CURL,
    PREACHER_CURL,
    TRICEP_PUSHDOWN,
    SKULL_CRUSHER,
    OVERHEAD_TRICEP,
    CALF_RAISE,
    CALF_RAISE_SEATED,
    CABLE_CRUNCH,
    HANGING_LEG_RAISE,
    AB_WHEEL,
    PLANK,
    ROW_CHEST_SUPPORTED,
    PUSHUP,
    CHEST_PRESS_MACHINE,
    PEC_DECK,
    DB_PULLOVER,
    SHRUG,
    BACK_EXTENSION,
    GLUTE_KICKBACK,
    FRONT_RAISE,
    UPRIGHT_ROW,
    TRICEP_KICKBACK,
    FLOOR_CRUNCH,
    IDLE
}

private fun v(x: Float, y: Float) = Offset(x, y)

internal fun motionDef(pattern: MotionPattern): MotionDef = when (pattern) {
        MotionPattern.BENCH_PRESS -> MotionDef(
            view = MotionView.SIDE,
            durationMillis = 1800,
            anchor = null,
            props = listOf(MotionProp.Bench(0.100f, 0.615f, 0.920f, 0.615f)),
            poseA = MotionPose(
                head = v(0.750f, 0.560f), neck = v(0.620f, 0.560f), hip = v(0.360f, 0.560f), elbowN = v(0.567f, 0.431f),
                handN = v(0.600f, 0.305f), kneeN = v(0.341f, 0.759f), footN = v(0.240f, 0.920f), toeN = v(0.180f, 0.920f),
                elbowF = v(0.567f, 0.431f), handF = v(0.600f, 0.305f), kneeF = v(0.341f, 0.759f), footF = v(0.240f, 0.920f),
                toeF = v(0.180f, 0.920f)
            ),
            poseB = MotionPose(
                head = v(0.750f, 0.560f), neck = v(0.620f, 0.560f), hip = v(0.360f, 0.560f), elbowN = v(0.498f, 0.630f),
                handN = v(0.560f, 0.515f), kneeN = v(0.341f, 0.759f), footN = v(0.240f, 0.920f), toeN = v(0.180f, 0.920f),
                elbowF = v(0.498f, 0.630f), handF = v(0.560f, 0.515f), kneeF = v(0.341f, 0.759f), footF = v(0.240f, 0.920f),
                toeF = v(0.180f, 0.920f)
            )
        )
        MotionPattern.INCLINE_PRESS -> MotionDef(
            view = MotionView.SIDE,
            durationMillis = 1800,
            anchor = null,
            props = listOf(MotionProp.Bench(0.140f, 0.720f, 0.800f, 0.440f)),
            poseA = MotionPose(
                head = v(0.644f, 0.437f), neck = v(0.530f, 0.498f), hip = v(0.300f, 0.620f), elbowN = v(0.480f, 0.367f),
                handN = v(0.520f, 0.243f), kneeN = v(0.133f, 0.730f), footN = v(0.140f, 0.920f), toeN = v(0.080f, 0.920f),
                elbowF = v(0.480f, 0.367f), handF = v(0.520f, 0.243f), kneeF = v(0.133f, 0.730f), footF = v(0.140f, 0.920f),
                toeF = v(0.080f, 0.920f)
            ),
            poseB = MotionPose(
                head = v(0.644f, 0.437f), neck = v(0.530f, 0.498f), hip = v(0.300f, 0.620f), elbowN = v(0.391f, 0.520f),
                handN = v(0.500f, 0.448f), kneeN = v(0.133f, 0.730f), footN = v(0.140f, 0.920f), toeN = v(0.080f, 0.920f),
                elbowF = v(0.391f, 0.520f), handF = v(0.500f, 0.448f), kneeF = v(0.133f, 0.730f), footF = v(0.140f, 0.920f),
                toeF = v(0.080f, 0.920f)
            )
        )
        MotionPattern.DECLINE_PRESS -> MotionDef(
            view = MotionView.SIDE,
            durationMillis = 1800,
            anchor = null,
            props = listOf(MotionProp.Bench(0.180f, 0.420f, 0.820f, 0.640f)),
            poseA = MotionPose(
                head = v(0.676f, 0.579f), neck = v(0.558f, 0.526f), hip = v(0.320f, 0.420f), elbowN = v(0.508f, 0.395f),
                handN = v(0.548f, 0.271f), kneeN = v(0.180f, 0.460f), footN = v(0.160f, 0.650f), toeN = v(0.110f, 0.660f),
                elbowF = v(0.508f, 0.395f), handF = v(0.548f, 0.271f), kneeF = v(0.180f, 0.460f), footF = v(0.160f, 0.650f),
                toeF = v(0.110f, 0.660f)
            ),
            poseB = MotionPose(
                head = v(0.676f, 0.579f), neck = v(0.558f, 0.526f), hip = v(0.320f, 0.420f), elbowN = v(0.418f, 0.531f),
                handN = v(0.538f, 0.481f), kneeN = v(0.180f, 0.460f), footN = v(0.160f, 0.650f), toeN = v(0.110f, 0.660f),
                elbowF = v(0.418f, 0.531f), handF = v(0.538f, 0.481f), kneeF = v(0.180f, 0.460f), footF = v(0.160f, 0.650f),
                toeF = v(0.110f, 0.660f)
            )
        )
        MotionPattern.FLY -> MotionDef(
            view = MotionView.FRONT,
            durationMillis = 1800,
            anchor = null,
            props = listOf(MotionProp.Bench(0.360f, 0.640f, 0.640f, 0.640f)),
            poseA = MotionPose(
                head = v(0.500f, 0.480f), neck = v(0.500f, 0.560f), hip = v(0.500f, 0.680f), elbowN = v(0.458f, 0.426f),
                handN = v(0.442f, 0.297f), kneeN = v(0.410f, 0.760f), footN = v(0.390f, 0.920f), toeN = v(0.340f, 0.920f),
                elbowF = v(0.542f, 0.426f), handF = v(0.558f, 0.297f), kneeF = v(0.590f, 0.760f), footF = v(0.610f, 0.920f),
                toeF = v(0.660f, 0.920f)
            ),
            poseB = MotionPose(
                head = v(0.500f, 0.480f), neck = v(0.500f, 0.560f), hip = v(0.500f, 0.680f), elbowN = v(0.360f, 0.562f),
                handN = v(0.232f, 0.541f), kneeN = v(0.410f, 0.760f), footN = v(0.390f, 0.920f), toeN = v(0.340f, 0.920f),
                elbowF = v(0.640f, 0.562f), handF = v(0.768f, 0.541f), kneeF = v(0.590f, 0.760f), footF = v(0.610f, 0.920f),
                toeF = v(0.660f, 0.920f)
            )
        )
        MotionPattern.CABLE_FLY -> MotionDef(
            view = MotionView.FRONT,
            durationMillis = 1800,
            anchor = v(0.040f, 0.080f),
            props = listOf(),
            poseA = MotionPose(
                head = v(0.500f, 0.140f), neck = v(0.500f, 0.270f), hip = v(0.500f, 0.530f), elbowN = v(0.368f, 0.316f),
                handN = v(0.254f, 0.380f), kneeN = v(0.461f, 0.726f), footN = v(0.451f, 0.916f), toeN = v(0.415f, 0.924f),
                elbowF = v(0.632f, 0.316f), handF = v(0.746f, 0.380f), kneeF = v(0.539f, 0.726f), footF = v(0.549f, 0.916f),
                toeF = v(0.585f, 0.924f)
            ),
            poseB = MotionPose(
                head = v(0.500f, 0.140f), neck = v(0.500f, 0.270f), hip = v(0.500f, 0.530f), elbowN = v(0.387f, 0.353f),
                handN = v(0.460f, 0.460f), kneeN = v(0.461f, 0.726f), footN = v(0.451f, 0.916f), toeN = v(0.415f, 0.924f),
                elbowF = v(0.613f, 0.353f), handF = v(0.540f, 0.460f), kneeF = v(0.539f, 0.726f), footF = v(0.549f, 0.916f),
                toeF = v(0.585f, 0.924f)
            )
        )
        MotionPattern.DIP_BARS -> MotionDef(
            view = MotionView.SIDE,
            durationMillis = 1800,
            anchor = null,
            props = listOf(MotionProp.Bench(0.340f, 0.490f, 0.660f, 0.490f)),
            poseA = MotionPose(
                head = v(0.500f, 0.090f), neck = v(0.500f, 0.220f), hip = v(0.500f, 0.480f), elbowN = v(0.488f, 0.360f),
                handN = v(0.500f, 0.489f), kneeN = v(0.572f, 0.666f), footN = v(0.420f, 0.780f), toeN = v(0.459f, 0.832f),
                elbowF = v(0.488f, 0.360f), handF = v(0.500f, 0.489f), kneeF = v(0.572f, 0.666f), footF = v(0.420f, 0.780f),
                toeF = v(0.459f, 0.832f)
            ),
            poseB = MotionPose(
                head = v(0.581f, 0.219f), neck = v(0.554f, 0.346f), hip = v(0.500f, 0.600f), elbowN = v(0.420f, 0.387f),
                handN = v(0.500f, 0.490f), kneeN = v(0.567f, 0.789f), footN = v(0.400f, 0.880f), toeN = v(0.431f, 0.937f),
                elbowF = v(0.420f, 0.387f), handF = v(0.500f, 0.490f), kneeF = v(0.567f, 0.789f), footF = v(0.400f, 0.880f),
                toeF = v(0.431f, 0.937f)
            )
        )
        MotionPattern.DIP_BENCH -> MotionDef(
            view = MotionView.SIDE,
            durationMillis = 1800,
            anchor = null,
            props = listOf(MotionProp.Bench(0.120f, 0.620f, 0.380f, 0.620f)),
            poseA = MotionPose(
                head = v(0.480f, 0.260f), neck = v(0.460f, 0.390f), hip = v(0.490f, 0.640f), elbowN = v(0.353f, 0.480f),
                handN = v(0.360f, 0.610f), kneeN = v(0.659f, 0.746f), footN = v(0.804f, 0.869f), toeN = v(0.880f, 0.850f),
                elbowF = v(0.353f, 0.480f), handF = v(0.360f, 0.610f), kneeF = v(0.659f, 0.746f), footF = v(0.804f, 0.869f),
                toeF = v(0.880f, 0.850f)
            ),
            poseB = MotionPose(
                head = v(0.500f, 0.420f), neck = v(0.480f, 0.550f), hip = v(0.510f, 0.800f), elbowN = v(0.359f, 0.480f),
                handN = v(0.360f, 0.610f), kneeN = v(0.710f, 0.794f), footN = v(0.860f, 0.910f), toeN = v(0.880f, 0.850f),
                elbowF = v(0.359f, 0.480f), handF = v(0.360f, 0.610f), kneeF = v(0.710f, 0.794f), footF = v(0.860f, 0.910f),
                toeF = v(0.880f, 0.850f)
            )
        )
        MotionPattern.SQUAT -> MotionDef(
            view = MotionView.SIDE,
            durationMillis = 1800,
            anchor = null,
            props = listOf(),
            poseA = MotionPose(
                head = v(0.500f, 0.140f), neck = v(0.500f, 0.270f), hip = v(0.500f, 0.530f), elbowN = v(0.539f, 0.404f),
                handN = v(0.450f, 0.310f), kneeN = v(0.514f, 0.730f), footN = v(0.500f, 0.919f), toeN = v(0.565f, 0.924f),
                elbowF = v(0.539f, 0.404f), handF = v(0.450f, 0.310f), kneeF = v(0.514f, 0.730f), footF = v(0.500f, 0.919f),
                toeF = v(0.565f, 0.924f)
            ),
            poseB = MotionPose(
                head = v(0.611f, 0.361f), neck = v(0.527f, 0.461f), hip = v(0.360f, 0.660f), elbowN = v(0.437f, 0.568f),
                handN = v(0.460f, 0.440f), kneeN = v(0.545f, 0.735f), footN = v(0.500f, 0.920f), toeN = v(0.563f, 0.935f),
                elbowF = v(0.437f, 0.568f), handF = v(0.460f, 0.440f), kneeF = v(0.545f, 0.735f), footF = v(0.500f, 0.920f),
                toeF = v(0.563f, 0.935f)
            )
        )
        MotionPattern.SQUAT_MACHINE -> MotionDef(
            view = MotionView.SIDE,
            durationMillis = 1800,
            anchor = null,
            props = listOf(MotionProp.Rail(0.150f, 0.140f, 0.520f, 0.900f), MotionProp.Rail(0.570f, 0.910f, 0.730f, 0.770f)),
            poseA = MotionPose(
                head = v(0.258f, 0.217f), neck = v(0.310f, 0.325f), hip = v(0.420f, 0.550f), elbowN = v(0.296f, 0.465f),
                handN = v(0.390f, 0.375f), kneeN = v(0.580f, 0.670f), footN = v(0.640f, 0.850f), toeN = v(0.690f, 0.810f),
                elbowF = v(0.296f, 0.465f), handF = v(0.390f, 0.375f), kneeF = v(0.580f, 0.670f), footF = v(0.640f, 0.850f),
                toeF = v(0.690f, 0.810f)
            ),
            poseB = MotionPose(
                head = v(0.338f, 0.387f), neck = v(0.390f, 0.495f), hip = v(0.500f, 0.720f), elbowN = v(0.376f, 0.635f),
                handN = v(0.470f, 0.545f), kneeN = v(0.693f, 0.668f), footN = v(0.640f, 0.850f), toeN = v(0.690f, 0.810f),
                elbowF = v(0.376f, 0.635f), handF = v(0.470f, 0.545f), kneeF = v(0.693f, 0.668f), footF = v(0.640f, 0.850f),
                toeF = v(0.690f, 0.810f)
            )
        )
        MotionPattern.LEG_PRESS -> MotionDef(
            view = MotionView.SIDE,
            durationMillis = 1800,
            anchor = null,
            props = listOf(MotionProp.Rail(0.160f, 0.300f, 0.260f, 0.660f), MotionProp.Bench(0.300f, 0.640f, 0.520f, 0.640f)),
            poseA = MotionPose(
                head = v(0.109f, 0.301f), neck = v(0.193f, 0.401f), hip = v(0.360f, 0.600f), elbowN = v(0.234f, 0.535f),
                handN = v(0.340f, 0.460f), kneeN = v(0.525f, 0.487f), footN = v(0.695f, 0.403f), toeN = v(0.667f, 0.344f),
                elbowF = v(0.234f, 0.535f), handF = v(0.340f, 0.460f), kneeF = v(0.525f, 0.487f), footF = v(0.695f, 0.403f),
                toeF = v(0.667f, 0.344f)
            ),
            poseB = MotionPose(
                head = v(0.109f, 0.301f), neck = v(0.193f, 0.401f), hip = v(0.360f, 0.600f), elbowN = v(0.234f, 0.535f),
                handN = v(0.340f, 0.460f), kneeN = v(0.409f, 0.406f), footN = v(0.520f, 0.560f), toeN = v(0.573f, 0.522f),
                elbowF = v(0.234f, 0.535f), handF = v(0.340f, 0.460f), kneeF = v(0.409f, 0.406f), footF = v(0.520f, 0.560f),
                toeF = v(0.573f, 0.522f)
            )
        )
        MotionPattern.LUNGE -> MotionDef(
            view = MotionView.SIDE,
            durationMillis = 1800,
            anchor = null,
            props = listOf(),
            poseA = MotionPose(
                head = v(0.500f, 0.140f), neck = v(0.500f, 0.270f), hip = v(0.500f, 0.530f), elbowN = v(0.480f, 0.410f),
                handN = v(0.480f, 0.540f), kneeN = v(0.510f, 0.730f), footN = v(0.500f, 0.920f), toeN = v(0.565f, 0.920f),
                elbowF = v(0.480f, 0.410f), handF = v(0.480f, 0.540f), kneeF = v(0.510f, 0.730f), footF = v(0.500f, 0.920f),
                toeF = v(0.565f, 0.920f)
            ),
            poseB = MotionPose(
                head = v(0.510f, 0.270f), neck = v(0.500f, 0.400f), hip = v(0.480f, 0.660f), elbowN = v(0.480f, 0.540f),
                handN = v(0.480f, 0.670f), kneeN = v(0.667f, 0.730f), footN = v(0.680f, 0.920f), toeN = v(0.745f, 0.920f),
                elbowF = v(0.480f, 0.540f), handF = v(0.480f, 0.670f), kneeF = v(0.416f, 0.850f), footF = v(0.240f, 0.920f),
                toeF = v(0.290f, 0.920f)
            )
        )
        MotionPattern.BULGARIAN_SPLIT_SQUAT -> MotionDef(
            view = MotionView.SIDE,
            durationMillis = 1800,
            anchor = null,
            props = listOf(MotionProp.Bench(0.100f, 0.720f, 0.340f, 0.720f)),
            poseA = MotionPose(
                head = v(0.590f, 0.150f), neck = v(0.580f, 0.280f), hip = v(0.560f, 0.540f), elbowN = v(0.570f, 0.420f),
                handN = v(0.570f, 0.550f), kneeN = v(0.633f, 0.726f), footN = v(0.677f, 0.911f), toeN = v(0.745f, 0.920f),
                elbowF = v(0.570f, 0.420f), handF = v(0.570f, 0.550f), kneeF = v(0.487f, 0.726f), footF = v(0.300f, 0.695f),
                toeF = v(0.240f, 0.710f)
            ),
            poseB = MotionPose(
                head = v(0.600f, 0.320f), neck = v(0.580f, 0.450f), hip = v(0.520f, 0.710f), elbowN = v(0.570f, 0.590f),
                handN = v(0.570f, 0.720f), kneeN = v(0.719f, 0.734f), footN = v(0.680f, 0.920f), toeN = v(0.745f, 0.920f),
                elbowF = v(0.570f, 0.590f), handF = v(0.570f, 0.720f), kneeF = v(0.390f, 0.862f), footF = v(0.300f, 0.695f),
                toeF = v(0.240f, 0.710f)
            )
        )
        MotionPattern.LEG_EXTENSION -> MotionDef(
            view = MotionView.SIDE,
            durationMillis = 1800,
            anchor = null,
            props = listOf(MotionProp.Bench(0.280f, 0.740f, 0.500f, 0.740f), MotionProp.Rail(0.270f, 0.240f, 0.270f, 0.700f)),
            poseA = MotionPose(
                head = v(0.326f, 0.314f), neck = v(0.344f, 0.443f), hip = v(0.380f, 0.700f), elbowN = v(0.252f, 0.548f),
                handN = v(0.360f, 0.620f), kneeN = v(0.578f, 0.731f), footN = v(0.600f, 0.920f), toeN = v(0.665f, 0.912f),
                elbowF = v(0.252f, 0.548f), handF = v(0.360f, 0.620f), kneeF = v(0.578f, 0.731f), footF = v(0.600f, 0.920f),
                toeF = v(0.665f, 0.912f)
            ),
            poseB = MotionPose(
                head = v(0.326f, 0.314f), neck = v(0.344f, 0.443f), hip = v(0.380f, 0.700f), elbowN = v(0.252f, 0.548f),
                handN = v(0.360f, 0.620f), kneeN = v(0.579f, 0.676f), footN = v(0.762f, 0.627f), toeN = v(0.745f, 0.564f),
                elbowF = v(0.252f, 0.548f), handF = v(0.360f, 0.620f), kneeF = v(0.579f, 0.676f), footF = v(0.762f, 0.627f),
                toeF = v(0.745f, 0.564f)
            )
        )
        MotionPattern.LEG_CURL_SEATED -> MotionDef(
            view = MotionView.SIDE,
            durationMillis = 1800,
            anchor = null,
            props = listOf(MotionProp.Bench(0.280f, 0.740f, 0.500f, 0.740f), MotionProp.Rail(0.270f, 0.240f, 0.270f, 0.700f)),
            poseA = MotionPose(
                head = v(0.326f, 0.314f), neck = v(0.344f, 0.443f), hip = v(0.380f, 0.700f), elbowN = v(0.252f, 0.548f),
                handN = v(0.360f, 0.620f), kneeN = v(0.580f, 0.700f), footN = v(0.759f, 0.635f), toeN = v(0.736f, 0.574f),
                elbowF = v(0.252f, 0.548f), handF = v(0.360f, 0.620f), kneeF = v(0.580f, 0.700f), footF = v(0.759f, 0.635f),
                toeF = v(0.736f, 0.574f)
            ),
            poseB = MotionPose(
                head = v(0.326f, 0.314f), neck = v(0.344f, 0.443f), hip = v(0.380f, 0.700f), elbowN = v(0.252f, 0.548f),
                handN = v(0.360f, 0.620f), kneeN = v(0.580f, 0.700f), footN = v(0.446f, 0.834f), toeN = v(0.492f, 0.880f),
                elbowF = v(0.252f, 0.548f), handF = v(0.360f, 0.620f), kneeF = v(0.580f, 0.700f), footF = v(0.446f, 0.834f),
                toeF = v(0.492f, 0.880f)
            )
        )
        MotionPattern.LEG_CURL_LYING -> MotionDef(
            view = MotionView.SIDE,
            durationMillis = 1800,
            anchor = null,
            props = listOf(MotionProp.Bench(0.140f, 0.600f, 0.860f, 0.600f)),
            poseA = MotionPose(
                head = v(0.130f, 0.550f), neck = v(0.260f, 0.550f), hip = v(0.520f, 0.550f), elbowN = v(0.122f, 0.574f),
                handN = v(0.220f, 0.660f), kneeN = v(0.720f, 0.550f), footN = v(0.900f, 0.550f), toeN = v(0.900f, 0.485f),
                elbowF = v(0.122f, 0.574f), handF = v(0.220f, 0.660f), kneeF = v(0.720f, 0.550f), footF = v(0.900f, 0.550f),
                toeF = v(0.900f, 0.485f)
            ),
            poseB = MotionPose(
                head = v(0.130f, 0.550f), neck = v(0.260f, 0.550f), hip = v(0.520f, 0.550f), elbowN = v(0.122f, 0.574f),
                handN = v(0.220f, 0.660f), kneeN = v(0.720f, 0.550f), footN = v(0.590f, 0.411f), toeN = v(0.543f, 0.455f),
                elbowF = v(0.122f, 0.574f), handF = v(0.220f, 0.660f), kneeF = v(0.720f, 0.550f), footF = v(0.590f, 0.411f),
                toeF = v(0.543f, 0.455f)
            )
        )
        MotionPattern.HIP_THRUST -> MotionDef(
            view = MotionView.SIDE,
            durationMillis = 1800,
            anchor = null,
            props = listOf(MotionProp.Bench(0.100f, 0.640f, 0.380f, 0.640f)),
            poseA = MotionPose(
                head = v(0.082f, 0.605f), neck = v(0.195f, 0.670f), hip = v(0.420f, 0.800f), elbowN = v(0.290f, 0.772f),
                handN = v(0.420f, 0.780f), kneeN = v(0.608f, 0.730f), footN = v(0.620f, 0.920f), toeN = v(0.685f, 0.916f),
                elbowF = v(0.290f, 0.772f), handF = v(0.420f, 0.780f), kneeF = v(0.608f, 0.730f), footF = v(0.620f, 0.920f),
                toeF = v(0.685f, 0.916f)
            ),
            poseB = MotionPose(
                head = v(0.076f, 0.648f), neck = v(0.204f, 0.625f), hip = v(0.460f, 0.580f), elbowN = v(0.343f, 0.637f),
                handN = v(0.460f, 0.580f), kneeN = v(0.592f, 0.730f), footN = v(0.600f, 0.920f), toeN = v(0.665f, 0.917f),
                elbowF = v(0.343f, 0.637f), handF = v(0.460f, 0.580f), kneeF = v(0.592f, 0.730f), footF = v(0.600f, 0.920f),
                toeF = v(0.665f, 0.917f)
            )
        )
        MotionPattern.ABDUCTOR -> MotionDef(
            view = MotionView.FRONT,
            durationMillis = 1800,
            anchor = null,
            props = listOf(MotionProp.Bench(0.360f, 0.740f, 0.640f, 0.740f)),
            poseA = MotionPose(
                head = v(0.500f, 0.310f), neck = v(0.500f, 0.440f), hip = v(0.500f, 0.700f), elbowN = v(0.393f, 0.531f),
                handN = v(0.380f, 0.660f), kneeN = v(0.400f, 0.700f), footN = v(0.450f, 0.883f), toeN = v(0.414f, 0.891f),
                elbowF = v(0.607f, 0.531f), handF = v(0.620f, 0.660f), kneeF = v(0.600f, 0.700f), footF = v(0.550f, 0.883f),
                toeF = v(0.586f, 0.891f)
            ),
            poseB = MotionPose(
                head = v(0.500f, 0.310f), neck = v(0.500f, 0.440f), hip = v(0.500f, 0.700f), elbowN = v(0.393f, 0.531f),
                handN = v(0.380f, 0.660f), kneeN = v(0.240f, 0.720f), footN = v(0.295f, 0.902f), toeN = v(0.259f, 0.910f),
                elbowF = v(0.607f, 0.531f), handF = v(0.620f, 0.660f), kneeF = v(0.760f, 0.720f), footF = v(0.705f, 0.902f),
                toeF = v(0.741f, 0.910f)
            )
        )
        MotionPattern.RDL -> MotionDef(
            view = MotionView.SIDE,
            durationMillis = 1800,
            anchor = null,
            props = listOf(),
            poseA = MotionPose(
                head = v(0.500f, 0.140f), neck = v(0.500f, 0.270f), hip = v(0.500f, 0.530f), elbowN = v(0.521f, 0.408f),
                handN = v(0.519f, 0.538f), kneeN = v(0.514f, 0.730f), footN = v(0.500f, 0.919f), toeN = v(0.565f, 0.924f),
                elbowF = v(0.521f, 0.408f), handF = v(0.519f, 0.538f), kneeF = v(0.514f, 0.730f), footF = v(0.500f, 0.919f),
                toeF = v(0.565f, 0.924f)
            ),
            poseB = MotionPose(
                head = v(0.678f, 0.385f), neck = v(0.565f, 0.450f), hip = v(0.340f, 0.580f), elbowN = v(0.541f, 0.588f),
                handN = v(0.540f, 0.718f), kneeN = v(0.469f, 0.732f), footN = v(0.500f, 0.920f), toeN = v(0.564f, 0.910f),
                elbowF = v(0.541f, 0.588f), handF = v(0.540f, 0.718f), kneeF = v(0.469f, 0.732f), footF = v(0.500f, 0.920f),
                toeF = v(0.564f, 0.910f)
            )
        )
        MotionPattern.DEADLIFT -> MotionDef(
            view = MotionView.SIDE,
            durationMillis = 1800,
            anchor = null,
            props = listOf(),
            poseA = MotionPose(
                head = v(0.639f, 0.496f), neck = v(0.533f, 0.571f), hip = v(0.320f, 0.720f), elbowN = v(0.528f, 0.711f),
                handN = v(0.501f, 0.838f), kneeN = v(0.518f, 0.747f), footN = v(0.440f, 0.920f), toeN = v(0.499f, 0.947f),
                elbowF = v(0.528f, 0.711f), handF = v(0.501f, 0.838f), kneeF = v(0.518f, 0.747f), footF = v(0.440f, 0.920f),
                toeF = v(0.499f, 0.947f)
            ),
            poseB = MotionPose(
                head = v(0.500f, 0.140f), neck = v(0.500f, 0.270f), hip = v(0.500f, 0.530f), elbowN = v(0.512f, 0.410f),
                handN = v(0.500f, 0.539f), kneeN = v(0.514f, 0.730f), footN = v(0.500f, 0.919f), toeN = v(0.565f, 0.924f),
                elbowF = v(0.512f, 0.410f), handF = v(0.500f, 0.539f), kneeF = v(0.514f, 0.730f), footF = v(0.500f, 0.919f),
                toeF = v(0.565f, 0.924f)
            )
        )
        MotionPattern.PULLUP -> MotionDef(
            view = MotionView.FRONT,
            durationMillis = 1800,
            anchor = null,
            props = listOf(MotionProp.Rail(0.140f, 0.130f, 0.860f, 0.130f)),
            poseA = MotionPose(
                head = v(0.500f, 0.220f), neck = v(0.500f, 0.350f), hip = v(0.500f, 0.600f), elbowN = v(0.404f, 0.248f),
                handN = v(0.350f, 0.130f), kneeN = v(0.480f, 0.780f), footN = v(0.480f, 0.920f), toeN = v(0.440f, 0.920f),
                elbowF = v(0.596f, 0.248f), handF = v(0.650f, 0.130f), kneeF = v(0.520f, 0.780f), footF = v(0.520f, 0.920f),
                toeF = v(0.560f, 0.920f)
            ),
            poseB = MotionPose(
                head = v(0.500f, 0.085f), neck = v(0.500f, 0.200f), hip = v(0.500f, 0.450f), elbowN = v(0.373f, 0.258f),
                handN = v(0.350f, 0.130f), kneeN = v(0.470f, 0.640f), footN = v(0.480f, 0.820f), toeN = v(0.440f, 0.830f),
                elbowF = v(0.627f, 0.258f), handF = v(0.650f, 0.130f), kneeF = v(0.530f, 0.640f), footF = v(0.520f, 0.820f),
                toeF = v(0.560f, 0.830f)
            )
        )
        MotionPattern.PULLDOWN -> MotionDef(
            view = MotionView.FRONT,
            durationMillis = 1800,
            anchor = v(0.500f, 0.040f),
            props = listOf(MotionProp.Bench(0.400f, 0.740f, 0.600f, 0.740f)),
            poseA = MotionPose(
                head = v(0.500f, 0.310f), neck = v(0.500f, 0.440f), hip = v(0.500f, 0.700f), elbowN = v(0.414f, 0.329f),
                handN = v(0.353f, 0.215f), kneeN = v(0.430f, 0.760f), footN = v(0.440f, 0.920f), toeN = v(0.400f, 0.920f),
                elbowF = v(0.586f, 0.329f), handF = v(0.647f, 0.215f), kneeF = v(0.570f, 0.760f), footF = v(0.560f, 0.920f),
                toeF = v(0.600f, 0.920f)
            ),
            poseB = MotionPose(
                head = v(0.500f, 0.310f), neck = v(0.500f, 0.440f), hip = v(0.500f, 0.700f), elbowN = v(0.412f, 0.549f),
                handN = v(0.360f, 0.430f), kneeN = v(0.430f, 0.760f), footN = v(0.440f, 0.920f), toeN = v(0.400f, 0.920f),
                elbowF = v(0.588f, 0.549f), handF = v(0.640f, 0.430f), kneeF = v(0.570f, 0.760f), footF = v(0.560f, 0.920f),
                toeF = v(0.600f, 0.920f)
            )
        )
        MotionPattern.ROW_BENT -> MotionDef(
            view = MotionView.SIDE,
            durationMillis = 1800,
            anchor = null,
            props = listOf(),
            poseA = MotionPose(
                head = v(0.691f, 0.409f), neck = v(0.574f, 0.466f), hip = v(0.340f, 0.580f), elbowN = v(0.554f, 0.605f),
                handN = v(0.584f, 0.731f), kneeN = v(0.472f, 0.730f), footN = v(0.460f, 0.920f), toeN = v(0.525f, 0.920f),
                elbowF = v(0.554f, 0.605f), handF = v(0.584f, 0.731f), kneeF = v(0.472f, 0.730f), footF = v(0.460f, 0.920f),
                toeF = v(0.525f, 0.920f)
            ),
            poseB = MotionPose(
                head = v(0.691f, 0.409f), neck = v(0.574f, 0.466f), hip = v(0.340f, 0.580f), elbowN = v(0.435f, 0.445f),
                handN = v(0.484f, 0.566f), kneeN = v(0.472f, 0.730f), footN = v(0.460f, 0.920f), toeN = v(0.525f, 0.920f),
                elbowF = v(0.435f, 0.445f), handF = v(0.484f, 0.566f), kneeF = v(0.472f, 0.730f), footF = v(0.460f, 0.920f),
                toeF = v(0.525f, 0.920f)
            )
        )
        MotionPattern.REAR_DELT_FLY -> MotionDef(
            view = MotionView.FRONT,
            durationMillis = 1800,
            anchor = null,
            props = listOf(),
            poseA = MotionPose(
                head = v(0.500f, 0.290f), neck = v(0.500f, 0.370f), hip = v(0.500f, 0.550f), elbowN = v(0.429f, 0.490f),
                handN = v(0.440f, 0.620f), kneeN = v(0.440f, 0.730f), footN = v(0.430f, 0.920f), toeN = v(0.390f, 0.920f),
                elbowF = v(0.571f, 0.490f), handF = v(0.560f, 0.620f), kneeF = v(0.560f, 0.730f), footF = v(0.570f, 0.920f),
                toeF = v(0.610f, 0.920f)
            ),
            poseB = MotionPose(
                head = v(0.500f, 0.290f), neck = v(0.500f, 0.370f), hip = v(0.500f, 0.550f), elbowN = v(0.368f, 0.325f),
                handN = v(0.240f, 0.350f), kneeN = v(0.440f, 0.730f), footN = v(0.430f, 0.920f), toeN = v(0.390f, 0.920f),
                elbowF = v(0.632f, 0.325f), handF = v(0.760f, 0.350f), kneeF = v(0.560f, 0.730f), footF = v(0.570f, 0.920f),
                toeF = v(0.610f, 0.920f)
            )
        )
        MotionPattern.ROW_SEATED_CABLE -> MotionDef(
            view = MotionView.SIDE,
            durationMillis = 1800,
            anchor = v(0.920f, 0.500f),
            props = listOf(MotionProp.Bench(0.260f, 0.740f, 0.480f, 0.740f)),
            poseA = MotionPose(
                head = v(0.410f, 0.310f), neck = v(0.400f, 0.440f), hip = v(0.380f, 0.700f), elbowN = v(0.530f, 0.491f),
                handN = v(0.660f, 0.500f), kneeN = v(0.564f, 0.777f), footN = v(0.690f, 0.920f), toeN = v(0.740f, 0.880f),
                elbowF = v(0.530f, 0.491f), handF = v(0.660f, 0.500f), kneeF = v(0.564f, 0.777f), footF = v(0.690f, 0.920f),
                toeF = v(0.740f, 0.880f)
            ),
            poseB = MotionPose(
                head = v(0.410f, 0.310f), neck = v(0.400f, 0.440f), hip = v(0.380f, 0.700f), elbowN = v(0.313f, 0.550f),
                handN = v(0.440f, 0.580f), kneeN = v(0.564f, 0.777f), footN = v(0.690f, 0.920f), toeN = v(0.740f, 0.880f),
                elbowF = v(0.313f, 0.550f), handF = v(0.440f, 0.580f), kneeF = v(0.564f, 0.777f), footF = v(0.690f, 0.920f),
                toeF = v(0.740f, 0.880f)
            )
        )
        MotionPattern.ROW_ONE_ARM -> MotionDef(
            view = MotionView.SIDE,
            durationMillis = 1800,
            anchor = null,
            props = listOf(MotionProp.Bench(0.200f, 0.690f, 0.700f, 0.690f)),
            poseA = MotionPose(
                head = v(0.708f, 0.479f), neck = v(0.579f, 0.493f), hip = v(0.320f, 0.520f), elbowN = v(0.553f, 0.630f),
                handN = v(0.579f, 0.758f), kneeN = v(0.285f, 0.717f), footN = v(0.226f, 0.897f), toeN = v(0.285f, 0.920f),
                elbowF = v(0.702f, 0.559f), handF = v(0.620f, 0.660f), kneeF = v(0.380f, 0.660f), footF = v(0.220f, 0.660f),
                toeF = v(0.200f, 0.720f)
            ),
            poseB = MotionPose(
                head = v(0.708f, 0.479f), neck = v(0.579f, 0.493f), hip = v(0.320f, 0.520f), elbowN = v(0.444f, 0.455f),
                handN = v(0.499f, 0.573f), kneeN = v(0.285f, 0.717f), footN = v(0.226f, 0.897f), toeN = v(0.285f, 0.920f),
                elbowF = v(0.702f, 0.559f), handF = v(0.620f, 0.660f), kneeF = v(0.380f, 0.660f), footF = v(0.220f, 0.660f),
                toeF = v(0.200f, 0.720f)
            )
        )
        MotionPattern.STRAIGHT_ARM_PULLDOWN -> MotionDef(
            view = MotionView.SIDE,
            durationMillis = 1800,
            anchor = v(0.840f, 0.060f),
            props = listOf(),
            poseA = MotionPose(
                head = v(0.528f, 0.146f), neck = v(0.505f, 0.274f), hip = v(0.460f, 0.530f), elbowN = v(0.643f, 0.297f),
                handN = v(0.760f, 0.240f), kneeN = v(0.494f, 0.727f), footN = v(0.500f, 0.917f), toeN = v(0.565f, 0.915f),
                elbowF = v(0.643f, 0.297f), handF = v(0.760f, 0.240f), kneeF = v(0.494f, 0.727f), footF = v(0.500f, 0.917f),
                toeF = v(0.565f, 0.915f)
            ),
            poseB = MotionPose(
                head = v(0.528f, 0.146f), neck = v(0.505f, 0.274f), hip = v(0.460f, 0.530f), elbowN = v(0.524f, 0.413f),
                handN = v(0.519f, 0.543f), kneeN = v(0.494f, 0.727f), footN = v(0.500f, 0.917f), toeN = v(0.565f, 0.915f),
                elbowF = v(0.524f, 0.413f), handF = v(0.519f, 0.543f), kneeF = v(0.494f, 0.727f), footF = v(0.500f, 0.917f),
                toeF = v(0.565f, 0.915f)
            )
        )
        MotionPattern.OVERHEAD_PRESS -> MotionDef(
            view = MotionView.SIDE,
            durationMillis = 1800,
            anchor = null,
            props = listOf(),
            poseA = MotionPose(
                head = v(0.500f, 0.150f), neck = v(0.500f, 0.280f), hip = v(0.500f, 0.540f), elbowN = v(0.552f, 0.410f),
                handN = v(0.560f, 0.280f), kneeN = v(0.514f, 0.735f), footN = v(0.500f, 0.920f), toeN = v(0.565f, 0.920f),
                elbowF = v(0.552f, 0.410f), handF = v(0.560f, 0.280f), kneeF = v(0.514f, 0.735f), footF = v(0.500f, 0.920f),
                toeF = v(0.565f, 0.920f)
            ),
            poseB = MotionPose(
                head = v(0.500f, 0.150f), neck = v(0.500f, 0.280f), hip = v(0.500f, 0.540f), elbowN = v(0.611f, 0.194f),
                handN = v(0.540f, 0.085f), kneeN = v(0.514f, 0.735f), footN = v(0.500f, 0.920f), toeN = v(0.565f, 0.920f),
                elbowF = v(0.611f, 0.194f), handF = v(0.540f, 0.085f), kneeF = v(0.514f, 0.735f), footF = v(0.500f, 0.920f),
                toeF = v(0.565f, 0.920f)
            )
        )
        MotionPattern.LATERAL_RAISE -> MotionDef(
            view = MotionView.FRONT,
            durationMillis = 1800,
            anchor = null,
            props = listOf(),
            poseA = MotionPose(
                head = v(0.500f, 0.140f), neck = v(0.500f, 0.270f), hip = v(0.500f, 0.530f), elbowN = v(0.464f, 0.405f),
                handN = v(0.452f, 0.535f), kneeN = v(0.466f, 0.727f), footN = v(0.460f, 0.917f), toeN = v(0.425f, 0.925f),
                elbowF = v(0.536f, 0.405f), handF = v(0.548f, 0.535f), kneeF = v(0.534f, 0.727f), footF = v(0.540f, 0.917f),
                toeF = v(0.575f, 0.925f)
            ),
            poseB = MotionPose(
                head = v(0.500f, 0.140f), neck = v(0.500f, 0.270f), hip = v(0.500f, 0.530f), elbowN = v(0.360f, 0.282f),
                handN = v(0.231f, 0.270f), kneeN = v(0.466f, 0.727f), footN = v(0.460f, 0.917f), toeN = v(0.425f, 0.925f),
                elbowF = v(0.640f, 0.282f), handF = v(0.769f, 0.270f), kneeF = v(0.534f, 0.727f), footF = v(0.540f, 0.917f),
                toeF = v(0.575f, 0.925f)
            )
        )
        MotionPattern.LATERAL_RAISE_CABLE -> MotionDef(
            view = MotionView.FRONT,
            durationMillis = 1800,
            anchor = v(0.040f, 0.920f),
            props = listOf(),
            poseA = MotionPose(
                head = v(0.500f, 0.140f), neck = v(0.500f, 0.270f), hip = v(0.500f, 0.530f), elbowN = v(0.464f, 0.405f),
                handN = v(0.452f, 0.535f), kneeN = v(0.466f, 0.727f), footN = v(0.460f, 0.917f), toeN = v(0.425f, 0.925f),
                elbowF = v(0.536f, 0.405f), handF = v(0.548f, 0.535f), kneeF = v(0.534f, 0.727f), footF = v(0.540f, 0.917f),
                toeF = v(0.575f, 0.925f)
            ),
            poseB = MotionPose(
                head = v(0.500f, 0.140f), neck = v(0.500f, 0.270f), hip = v(0.500f, 0.530f), elbowN = v(0.360f, 0.282f),
                handN = v(0.231f, 0.270f), kneeN = v(0.466f, 0.727f), footN = v(0.460f, 0.917f), toeN = v(0.425f, 0.925f),
                elbowF = v(0.640f, 0.282f), handF = v(0.769f, 0.270f), kneeF = v(0.534f, 0.727f), footF = v(0.540f, 0.917f),
                toeF = v(0.575f, 0.925f)
            )
        )
        MotionPattern.FACE_PULL -> MotionDef(
            view = MotionView.SIDE,
            durationMillis = 1800,
            anchor = v(0.920f, 0.220f),
            props = listOf(),
            poseA = MotionPose(
                head = v(0.500f, 0.140f), neck = v(0.480f, 0.270f), hip = v(0.460f, 0.530f), elbowN = v(0.608f, 0.213f),
                handN = v(0.735f, 0.240f), kneeN = v(0.490f, 0.730f), footN = v(0.480f, 0.920f), toeN = v(0.545f, 0.920f),
                elbowF = v(0.608f, 0.213f), handF = v(0.735f, 0.240f), kneeF = v(0.490f, 0.730f), footF = v(0.480f, 0.920f),
                toeF = v(0.545f, 0.920f)
            ),
            poseB = MotionPose(
                head = v(0.500f, 0.140f), neck = v(0.480f, 0.270f), hip = v(0.460f, 0.530f), elbowN = v(0.394f, 0.160f),
                handN = v(0.520f, 0.190f), kneeN = v(0.490f, 0.730f), footN = v(0.480f, 0.920f), toeN = v(0.545f, 0.920f),
                elbowF = v(0.394f, 0.160f), handF = v(0.520f, 0.190f), kneeF = v(0.490f, 0.730f), footF = v(0.480f, 0.920f),
                toeF = v(0.545f, 0.920f)
            )
        )
        MotionPattern.CURL -> MotionDef(
            view = MotionView.SIDE,
            durationMillis = 1800,
            anchor = null,
            props = listOf(),
            poseA = MotionPose(
                head = v(0.500f, 0.140f), neck = v(0.500f, 0.270f), hip = v(0.500f, 0.530f), elbowN = v(0.490f, 0.410f),
                handN = v(0.538f, 0.531f), kneeN = v(0.514f, 0.730f), footN = v(0.500f, 0.919f), toeN = v(0.565f, 0.924f),
                elbowF = v(0.490f, 0.410f), handF = v(0.538f, 0.531f), kneeF = v(0.514f, 0.730f), footF = v(0.500f, 0.919f),
                toeF = v(0.565f, 0.924f)
            ),
            poseB = MotionPose(
                head = v(0.500f, 0.140f), neck = v(0.500f, 0.270f), hip = v(0.500f, 0.530f), elbowN = v(0.490f, 0.410f),
                handN = v(0.520f, 0.300f), kneeN = v(0.514f, 0.730f), footN = v(0.500f, 0.919f), toeN = v(0.565f, 0.924f),
                elbowF = v(0.490f, 0.410f), handF = v(0.520f, 0.300f), kneeF = v(0.514f, 0.730f), footF = v(0.500f, 0.919f),
                toeF = v(0.565f, 0.924f)
            )
        )
        MotionPattern.PREACHER_CURL -> MotionDef(
            view = MotionView.SIDE,
            durationMillis = 1800,
            anchor = null,
            props = listOf(MotionProp.Bench(0.180f, 0.740f, 0.400f, 0.740f), MotionProp.Rail(0.460f, 0.490f, 0.610f, 0.610f), MotionProp.Rail(0.530f, 0.550f, 0.530f, 0.920f)),
            poseA = MotionPose(
                head = v(0.410f, 0.341f), neck = v(0.380f, 0.457f), hip = v(0.320f, 0.700f), elbowN = v(0.497f, 0.536f),
                handN = v(0.609f, 0.601f), kneeN = v(0.517f, 0.734f), footN = v(0.480f, 0.920f), toeN = v(0.545f, 0.920f),
                elbowF = v(0.497f, 0.536f), handF = v(0.609f, 0.601f), kneeF = v(0.517f, 0.734f), footF = v(0.480f, 0.920f),
                toeF = v(0.545f, 0.920f)
            ),
            poseB = MotionPose(
                head = v(0.410f, 0.341f), neck = v(0.380f, 0.457f), hip = v(0.320f, 0.700f), elbowN = v(0.497f, 0.536f),
                handN = v(0.452f, 0.414f), kneeN = v(0.517f, 0.734f), footN = v(0.480f, 0.920f), toeN = v(0.545f, 0.920f),
                elbowF = v(0.497f, 0.536f), handF = v(0.452f, 0.414f), kneeF = v(0.517f, 0.734f), footF = v(0.480f, 0.920f),
                toeF = v(0.545f, 0.920f)
            )
        )
        MotionPattern.INCLINE_CURL -> MotionDef(
            view = MotionView.SIDE,
            durationMillis = 1800,
            anchor = null,
            props = listOf(MotionProp.Bench(0.220f, 0.340f, 0.560f, 0.740f)),
            poseA = MotionPose(
                head = v(0.275f, 0.360f), neck = v(0.335f, 0.463f), hip = v(0.460f, 0.680f), elbowN = v(0.345f, 0.603f),
                handN = v(0.355f, 0.733f), kneeN = v(0.653f, 0.732f), footN = v(0.680f, 0.920f), toeN = v(0.745f, 0.920f),
                elbowF = v(0.345f, 0.603f), handF = v(0.355f, 0.733f), kneeF = v(0.653f, 0.732f), footF = v(0.680f, 0.920f),
                toeF = v(0.745f, 0.920f)
            ),
            poseB = MotionPose(
                head = v(0.275f, 0.360f), neck = v(0.335f, 0.463f), hip = v(0.460f, 0.680f), elbowN = v(0.345f, 0.603f),
                handN = v(0.429f, 0.504f), kneeN = v(0.653f, 0.732f), footN = v(0.680f, 0.920f), toeN = v(0.745f, 0.920f),
                elbowF = v(0.345f, 0.603f), handF = v(0.429f, 0.504f), kneeF = v(0.653f, 0.732f), footF = v(0.680f, 0.920f),
                toeF = v(0.745f, 0.920f)
            )
        )
        MotionPattern.TRICEP_PUSHDOWN -> MotionDef(
            view = MotionView.SIDE,
            durationMillis = 1800,
            anchor = v(0.820f, 0.060f),
            props = listOf(),
            poseA = MotionPose(
                head = v(0.534f, 0.144f), neck = v(0.516f, 0.273f), hip = v(0.480f, 0.530f), elbowN = v(0.520f, 0.400f),
                handN = v(0.600f, 0.300f), kneeN = v(0.504f, 0.729f), footN = v(0.500f, 0.918f), toeN = v(0.565f, 0.920f),
                elbowF = v(0.520f, 0.400f), handF = v(0.600f, 0.300f), kneeF = v(0.504f, 0.729f), footF = v(0.500f, 0.918f),
                toeF = v(0.565f, 0.920f)
            ),
            poseB = MotionPose(
                head = v(0.534f, 0.144f), neck = v(0.516f, 0.273f), hip = v(0.480f, 0.530f), elbowN = v(0.520f, 0.400f),
                handN = v(0.552f, 0.526f), kneeN = v(0.504f, 0.729f), footN = v(0.500f, 0.918f), toeN = v(0.565f, 0.920f),
                elbowF = v(0.520f, 0.400f), handF = v(0.552f, 0.526f), kneeF = v(0.504f, 0.729f), footF = v(0.500f, 0.918f),
                toeF = v(0.565f, 0.920f)
            )
        )
        MotionPattern.SKULL_CRUSHER -> MotionDef(
            view = MotionView.SIDE,
            durationMillis = 1800,
            anchor = null,
            props = listOf(MotionProp.Bench(0.100f, 0.615f, 0.920f, 0.615f)),
            poseA = MotionPose(
                head = v(0.750f, 0.560f), neck = v(0.620f, 0.560f), hip = v(0.360f, 0.560f), elbowN = v(0.620f, 0.420f),
                handN = v(0.620f, 0.290f), kneeN = v(0.341f, 0.759f), footN = v(0.240f, 0.920f), toeN = v(0.295f, 0.955f),
                elbowF = v(0.620f, 0.420f), handF = v(0.620f, 0.290f), kneeF = v(0.341f, 0.759f), footF = v(0.240f, 0.920f),
                toeF = v(0.295f, 0.955f)
            ),
            poseB = MotionPose(
                head = v(0.750f, 0.560f), neck = v(0.620f, 0.560f), hip = v(0.360f, 0.560f), elbowN = v(0.620f, 0.420f),
                handN = v(0.700f, 0.460f), kneeN = v(0.341f, 0.759f), footN = v(0.240f, 0.920f), toeN = v(0.295f, 0.955f),
                elbowF = v(0.620f, 0.420f), handF = v(0.700f, 0.460f), kneeF = v(0.341f, 0.759f), footF = v(0.240f, 0.920f),
                toeF = v(0.295f, 0.955f)
            )
        )
        MotionPattern.OVERHEAD_TRICEP -> MotionDef(
            view = MotionView.SIDE,
            durationMillis = 1800,
            anchor = v(0.080f, 0.580f),
            props = listOf(),
            poseA = MotionPose(
                head = v(0.572f, 0.171f), neck = v(0.543f, 0.288f), hip = v(0.480f, 0.540f), elbowN = v(0.623f, 0.173f),
                handN = v(0.494f, 0.184f), kneeN = v(0.520f, 0.730f), footN = v(0.480f, 0.920f), toeN = v(0.545f, 0.920f),
                elbowF = v(0.623f, 0.173f), handF = v(0.494f, 0.184f), kneeF = v(0.520f, 0.730f), footF = v(0.480f, 0.920f),
                toeF = v(0.545f, 0.920f)
            ),
            poseB = MotionPose(
                head = v(0.572f, 0.171f), neck = v(0.543f, 0.288f), hip = v(0.480f, 0.540f), elbowN = v(0.623f, 0.173f),
                handN = v(0.741f, 0.118f), kneeN = v(0.520f, 0.730f), footN = v(0.480f, 0.920f), toeN = v(0.545f, 0.920f),
                elbowF = v(0.623f, 0.173f), handF = v(0.741f, 0.118f), kneeF = v(0.520f, 0.730f), footF = v(0.480f, 0.920f),
                toeF = v(0.545f, 0.920f)
            )
        )
        MotionPattern.CALF_RAISE -> MotionDef(
            view = MotionView.SIDE,
            durationMillis = 1600,
            anchor = null,
            props = listOf(MotionProp.Rail(0.500f, 0.895f, 0.620f, 0.895f)),
            poseA = MotionPose(
                head = v(0.500f, 0.120f), neck = v(0.500f, 0.250f), hip = v(0.500f, 0.510f), elbowN = v(0.480f, 0.390f),
                handN = v(0.490f, 0.520f), kneeN = v(0.500f, 0.710f), footN = v(0.490f, 0.900f), toeN = v(0.560f, 0.870f),
                elbowF = v(0.480f, 0.390f), handF = v(0.490f, 0.520f), kneeF = v(0.500f, 0.710f), footF = v(0.490f, 0.900f),
                toeF = v(0.560f, 0.870f)
            ),
            poseB = MotionPose(
                head = v(0.500f, 0.055f), neck = v(0.500f, 0.160f), hip = v(0.500f, 0.410f), elbowN = v(0.480f, 0.300f),
                handN = v(0.490f, 0.430f), kneeN = v(0.510f, 0.610f), footN = v(0.500f, 0.800f), toeN = v(0.560f, 0.870f),
                elbowF = v(0.480f, 0.300f), handF = v(0.490f, 0.430f), kneeF = v(0.510f, 0.610f), footF = v(0.500f, 0.800f),
                toeF = v(0.560f, 0.870f)
            )
        )
        MotionPattern.CALF_RAISE_SEATED -> MotionDef(
            view = MotionView.SIDE,
            durationMillis = 1600,
            anchor = null,
            props = listOf(MotionProp.Bench(0.240f, 0.740f, 0.480f, 0.740f), MotionProp.Rail(0.580f, 0.905f, 0.700f, 0.905f)),
            poseA = MotionPose(
                head = v(0.360f, 0.310f), neck = v(0.360f, 0.440f), hip = v(0.360f, 0.700f), elbowN = v(0.340f, 0.570f),
                handN = v(0.460f, 0.640f), kneeN = v(0.560f, 0.720f), footN = v(0.580f, 0.900f), toeN = v(0.650f, 0.900f),
                elbowF = v(0.340f, 0.570f), handF = v(0.460f, 0.640f), kneeF = v(0.560f, 0.720f), footF = v(0.580f, 0.900f),
                toeF = v(0.650f, 0.900f)
            ),
            poseB = MotionPose(
                head = v(0.360f, 0.310f), neck = v(0.360f, 0.440f), hip = v(0.360f, 0.700f), elbowN = v(0.340f, 0.570f),
                handN = v(0.460f, 0.640f), kneeN = v(0.560f, 0.610f), footN = v(0.590f, 0.800f), toeN = v(0.650f, 0.900f),
                elbowF = v(0.340f, 0.570f), handF = v(0.460f, 0.640f), kneeF = v(0.560f, 0.610f), footF = v(0.590f, 0.800f),
                toeF = v(0.650f, 0.900f)
            )
        )
        MotionPattern.CABLE_CRUNCH -> MotionDef(
            view = MotionView.SIDE,
            durationMillis = 1800,
            anchor = v(0.860f, 0.060f),
            props = listOf(),
            poseA = MotionPose(
                head = v(0.380f, 0.290f), neck = v(0.380f, 0.420f), hip = v(0.380f, 0.680f), elbowN = v(0.501f, 0.349f),
                handN = v(0.430f, 0.240f), kneeN = v(0.370f, 0.890f), footN = v(0.180f, 0.910f), toeN = v(0.140f, 0.860f),
                elbowF = v(0.501f, 0.349f), handF = v(0.430f, 0.240f), kneeF = v(0.370f, 0.890f), footF = v(0.180f, 0.910f),
                toeF = v(0.140f, 0.860f)
            ),
            poseB = MotionPose(
                head = v(0.680f, 0.430f), neck = v(0.580f, 0.510f), hip = v(0.380f, 0.680f), elbowN = v(0.719f, 0.529f),
                handN = v(0.700f, 0.400f), kneeN = v(0.370f, 0.890f), footN = v(0.180f, 0.910f), toeN = v(0.140f, 0.860f),
                elbowF = v(0.719f, 0.529f), handF = v(0.700f, 0.400f), kneeF = v(0.370f, 0.890f), footF = v(0.180f, 0.910f),
                toeF = v(0.140f, 0.860f)
            )
        )
        MotionPattern.HANGING_LEG_RAISE -> MotionDef(
            view = MotionView.SIDE,
            durationMillis = 1800,
            anchor = null,
            props = listOf(MotionProp.Rail(0.220f, 0.060f, 0.780f, 0.060f)),
            poseA = MotionPose(
                head = v(0.460f, 0.190f), neck = v(0.460f, 0.320f), hip = v(0.460f, 0.580f), elbowN = v(0.415f, 0.188f),
                handN = v(0.440f, 0.060f), kneeN = v(0.573f, 0.745f), footN = v(0.500f, 0.920f), toeN = v(0.560f, 0.945f),
                elbowF = v(0.415f, 0.188f), handF = v(0.440f, 0.060f), kneeF = v(0.573f, 0.745f), footF = v(0.500f, 0.920f),
                toeF = v(0.560f, 0.945f)
            ),
            poseB = MotionPose(
                head = v(0.460f, 0.190f), neck = v(0.460f, 0.320f), hip = v(0.460f, 0.580f), elbowN = v(0.415f, 0.188f),
                handN = v(0.440f, 0.060f), kneeN = v(0.657f, 0.548f), footN = v(0.840f, 0.600f), toeN = v(0.858f, 0.538f),
                elbowF = v(0.415f, 0.188f), handF = v(0.440f, 0.060f), kneeF = v(0.657f, 0.548f), footF = v(0.840f, 0.600f),
                toeF = v(0.858f, 0.538f)
            )
        )
        MotionPattern.AB_WHEEL -> MotionDef(
            view = MotionView.SIDE,
            durationMillis = 1800,
            anchor = null,
            props = listOf(),
            poseA = MotionPose(
                head = v(0.496f, 0.393f), neck = v(0.422f, 0.488f), hip = v(0.290f, 0.700f), elbowN = v(0.447f, 0.626f),
                handN = v(0.448f, 0.756f), kneeN = v(0.280f, 0.900f), footN = v(0.110f, 0.910f), toeN = v(0.080f, 0.860f),
                elbowF = v(0.447f, 0.626f), handF = v(0.448f, 0.756f), kneeF = v(0.280f, 0.900f), footF = v(0.110f, 0.910f),
                toeF = v(0.080f, 0.860f)
            ),
            poseB = MotionPose(
                head = v(0.791f, 0.723f), neck = v(0.673f, 0.740f), hip = v(0.430f, 0.800f), elbowN = v(0.810f, 0.765f),
                handN = v(0.880f, 0.875f), kneeN = v(0.280f, 0.900f), footN = v(0.110f, 0.910f), toeN = v(0.080f, 0.860f),
                elbowF = v(0.810f, 0.765f), handF = v(0.880f, 0.875f), kneeF = v(0.280f, 0.900f), footF = v(0.110f, 0.910f),
                toeF = v(0.080f, 0.860f)
            )
        )
        MotionPattern.PLANK -> MotionDef(
            view = MotionView.SIDE,
            durationMillis = 2400,
            anchor = null,
            props = listOf(),
            poseA = MotionPose(
                head = v(0.820f, 0.710f), neck = v(0.700f, 0.750f), hip = v(0.450f, 0.790f), elbowN = v(0.720f, 0.905f),
                handN = v(0.840f, 0.905f), kneeN = v(0.290f, 0.910f), footN = v(0.100f, 0.900f), toeN = v(0.100f, 0.920f),
                elbowF = v(0.720f, 0.905f), handF = v(0.840f, 0.905f), kneeF = v(0.290f, 0.910f), footF = v(0.100f, 0.900f),
                toeF = v(0.100f, 0.920f)
            ),
            poseB = MotionPose(
                head = v(0.820f, 0.702f), neck = v(0.700f, 0.742f), hip = v(0.450f, 0.772f), elbowN = v(0.720f, 0.905f),
                handN = v(0.840f, 0.905f), kneeN = v(0.290f, 0.892f), footN = v(0.100f, 0.900f), toeN = v(0.100f, 0.920f),
                elbowF = v(0.720f, 0.905f), handF = v(0.840f, 0.905f), kneeF = v(0.290f, 0.892f), footF = v(0.100f, 0.900f),
                toeF = v(0.100f, 0.920f)
            )
        )
        MotionPattern.ROW_CHEST_SUPPORTED -> MotionDef(
            view = MotionView.SIDE,
            durationMillis = 1800,
            anchor = null,
            props = listOf(MotionProp.Bench(0.300f, 0.740f, 0.720f, 0.480f)),
            poseA = MotionPose(
                head = v(0.732f, 0.449f), neck = v(0.627f, 0.505f), hip = v(0.410f, 0.630f), elbowN = v(0.600f, 0.642f),
                handN = v(0.637f, 0.767f), kneeN = v(0.340f, 0.817f), footN = v(0.180f, 0.920f), toeN = v(0.240f, 0.920f),
                elbowF = v(0.600f, 0.642f), handF = v(0.637f, 0.767f), kneeF = v(0.340f, 0.817f), footF = v(0.180f, 0.920f),
                toeF = v(0.240f, 0.920f)
            ),
            poseB = MotionPose(
                head = v(0.732f, 0.449f), neck = v(0.627f, 0.505f), hip = v(0.410f, 0.630f), elbowN = v(0.488f, 0.522f),
                handN = v(0.567f, 0.625f), kneeN = v(0.340f, 0.817f), footN = v(0.180f, 0.920f), toeN = v(0.240f, 0.920f),
                elbowF = v(0.488f, 0.522f), handF = v(0.567f, 0.625f), kneeF = v(0.340f, 0.817f), footF = v(0.180f, 0.920f),
                toeF = v(0.240f, 0.920f)
            )
        )
        MotionPattern.PUSHUP -> MotionDef(
            view = MotionView.SIDE,
            durationMillis = 1800,
            anchor = null,
            props = listOf(),
            poseA = MotionPose(
                head = v(0.830f, 0.600f), neck = v(0.710f, 0.640f), hip = v(0.450f, 0.730f), elbowN = v(0.715f, 0.780f),
                handN = v(0.750f, 0.905f), kneeN = v(0.308f, 0.871f), footN = v(0.120f, 0.900f), toeN = v(0.120f, 0.920f),
                elbowF = v(0.715f, 0.780f), handF = v(0.750f, 0.905f), kneeF = v(0.308f, 0.871f), footF = v(0.120f, 0.900f),
                toeF = v(0.120f, 0.920f)
            ),
            poseB = MotionPose(
                head = v(0.830f, 0.780f), neck = v(0.710f, 0.800f), hip = v(0.450f, 0.830f), elbowN = v(0.620f, 0.907f),
                handN = v(0.750f, 0.905f), kneeN = v(0.300f, 0.962f), footN = v(0.120f, 0.900f), toeN = v(0.120f, 0.920f),
                elbowF = v(0.620f, 0.907f), handF = v(0.750f, 0.905f), kneeF = v(0.300f, 0.962f), footF = v(0.120f, 0.900f),
                toeF = v(0.120f, 0.920f)
            )
        )
        MotionPattern.CHEST_PRESS_MACHINE -> MotionDef(
            view = MotionView.SIDE,
            durationMillis = 1800,
            anchor = null,
            props = listOf(MotionProp.Bench(0.260f, 0.720f, 0.480f, 0.720f), MotionProp.Rail(0.280f, 0.260f, 0.280f, 0.720f)),
            poseA = MotionPose(
                head = v(0.360f, 0.290f), neck = v(0.360f, 0.420f), hip = v(0.360f, 0.680f), elbowN = v(0.387f, 0.557f),
                handN = v(0.460f, 0.450f), kneeN = v(0.560f, 0.700f), footN = v(0.580f, 0.920f), toeN = v(0.645f, 0.920f),
                elbowF = v(0.387f, 0.557f), handF = v(0.460f, 0.450f), kneeF = v(0.560f, 0.700f), footF = v(0.580f, 0.920f),
                toeF = v(0.645f, 0.920f)
            ),
            poseB = MotionPose(
                head = v(0.360f, 0.290f), neck = v(0.360f, 0.420f), hip = v(0.360f, 0.680f), elbowN = v(0.496f, 0.454f),
                handN = v(0.625f, 0.440f), kneeN = v(0.560f, 0.700f), footN = v(0.580f, 0.920f), toeN = v(0.645f, 0.920f),
                elbowF = v(0.496f, 0.454f), handF = v(0.625f, 0.440f), kneeF = v(0.560f, 0.700f), footF = v(0.580f, 0.920f),
                toeF = v(0.645f, 0.920f)
            )
        )
        MotionPattern.PEC_DECK -> MotionDef(
            view = MotionView.FRONT,
            durationMillis = 1800,
            anchor = null,
            props = listOf(MotionProp.Bench(0.380f, 0.730f, 0.620f, 0.730f)),
            poseA = MotionPose(
                head = v(0.500f, 0.300f), neck = v(0.500f, 0.430f), hip = v(0.500f, 0.690f), elbowN = v(0.360f, 0.440f),
                handN = v(0.320f, 0.315f), kneeN = v(0.430f, 0.760f), footN = v(0.440f, 0.920f), toeN = v(0.400f, 0.920f),
                elbowF = v(0.640f, 0.440f), handF = v(0.680f, 0.315f), kneeF = v(0.570f, 0.760f), footF = v(0.560f, 0.920f),
                toeF = v(0.600f, 0.920f)
            ),
            poseB = MotionPose(
                head = v(0.500f, 0.300f), neck = v(0.500f, 0.430f), hip = v(0.500f, 0.690f), elbowN = v(0.430f, 0.460f),
                handN = v(0.460f, 0.335f), kneeN = v(0.430f, 0.760f), footN = v(0.440f, 0.920f), toeN = v(0.400f, 0.920f),
                elbowF = v(0.570f, 0.460f), handF = v(0.540f, 0.335f), kneeF = v(0.570f, 0.760f), footF = v(0.560f, 0.920f),
                toeF = v(0.600f, 0.920f)
            )
        )
        MotionPattern.DB_PULLOVER -> MotionDef(
            view = MotionView.SIDE,
            durationMillis = 1800,
            anchor = null,
            props = listOf(MotionProp.Bench(0.140f, 0.615f, 0.760f, 0.615f)),
            poseA = MotionPose(
                head = v(0.690f, 0.560f), neck = v(0.560f, 0.560f), hip = v(0.300f, 0.560f), elbowN = v(0.580f, 0.421f),
                handN = v(0.550f, 0.295f), kneeN = v(0.280f, 0.755f), footN = v(0.180f, 0.920f), toeN = v(0.120f, 0.920f),
                elbowF = v(0.580f, 0.421f), handF = v(0.550f, 0.295f), kneeF = v(0.280f, 0.755f), footF = v(0.180f, 0.920f),
                toeF = v(0.120f, 0.920f)
            ),
            poseB = MotionPose(
                head = v(0.690f, 0.560f), neck = v(0.560f, 0.560f), hip = v(0.300f, 0.560f), elbowN = v(0.690f, 0.509f),
                handN = v(0.820f, 0.520f), kneeN = v(0.280f, 0.755f), footN = v(0.180f, 0.920f), toeN = v(0.120f, 0.920f),
                elbowF = v(0.690f, 0.509f), handF = v(0.820f, 0.520f), kneeF = v(0.280f, 0.755f), footF = v(0.180f, 0.920f),
                toeF = v(0.120f, 0.920f)
            )
        )
        MotionPattern.SHRUG -> MotionDef(
            view = MotionView.FRONT,
            durationMillis = 1500,
            anchor = null,
            props = listOf(),
            poseA = MotionPose(
                head = v(0.500f, 0.160f), neck = v(0.500f, 0.290f), hip = v(0.500f, 0.540f), elbowN = v(0.410f, 0.420f),
                handN = v(0.410f, 0.550f), kneeN = v(0.465f, 0.730f), footN = v(0.460f, 0.920f), toeN = v(0.425f, 0.920f),
                elbowF = v(0.590f, 0.420f), handF = v(0.590f, 0.550f), kneeF = v(0.535f, 0.730f), footF = v(0.540f, 0.920f),
                toeF = v(0.575f, 0.920f)
            ),
            poseB = MotionPose(
                head = v(0.500f, 0.160f), neck = v(0.500f, 0.225f), hip = v(0.500f, 0.540f), elbowN = v(0.400f, 0.355f),
                handN = v(0.400f, 0.485f), kneeN = v(0.465f, 0.730f), footN = v(0.460f, 0.920f), toeN = v(0.425f, 0.920f),
                elbowF = v(0.600f, 0.355f), handF = v(0.600f, 0.485f), kneeF = v(0.535f, 0.730f), footF = v(0.540f, 0.920f),
                toeF = v(0.575f, 0.920f)
            )
        )
        MotionPattern.BACK_EXTENSION -> MotionDef(
            view = MotionView.SIDE,
            durationMillis = 1800,
            anchor = null,
            props = listOf(MotionProp.Rail(0.160f, 0.910f, 0.480f, 0.640f), MotionProp.Rail(0.450f, 0.650f, 0.450f, 0.920f)),
            poseA = MotionPose(
                head = v(0.696f, 0.904f), neck = v(0.627f, 0.806f), hip = v(0.460f, 0.620f), elbowN = v(0.587f, 0.886f),
                handN = v(0.657f, 0.846f), kneeN = v(0.329f, 0.771f), footN = v(0.185f, 0.895f), toeN = v(0.150f, 0.920f),
                elbowF = v(0.587f, 0.886f), handF = v(0.657f, 0.846f), kneeF = v(0.329f, 0.771f), footF = v(0.185f, 0.895f),
                toeF = v(0.150f, 0.920f)
            ),
            poseB = MotionPose(
                head = v(0.743f, 0.382f), neck = v(0.652f, 0.459f), hip = v(0.460f, 0.620f), elbowN = v(0.592f, 0.549f),
                handN = v(0.672f, 0.509f), kneeN = v(0.329f, 0.771f), footN = v(0.185f, 0.895f), toeN = v(0.150f, 0.920f),
                elbowF = v(0.592f, 0.549f), handF = v(0.672f, 0.509f), kneeF = v(0.329f, 0.771f), footF = v(0.185f, 0.895f),
                toeF = v(0.150f, 0.920f)
            )
        )
        MotionPattern.GLUTE_KICKBACK -> MotionDef(
            view = MotionView.SIDE,
            durationMillis = 1800,
            anchor = v(0.880f, 0.880f),
            props = listOf(MotionProp.Rail(0.880f, 0.080f, 0.880f, 0.920f)),
            poseA = MotionPose(
                head = v(0.696f, 0.176f), neck = v(0.646f, 0.285f), hip = v(0.560f, 0.520f), elbowN = v(0.740f, 0.389f),
                handN = v(0.860f, 0.340f), kneeN = v(0.560f, 0.720f), footN = v(0.520f, 0.900f), toeN = v(0.580f, 0.900f),
                elbowF = v(0.740f, 0.389f), handF = v(0.860f, 0.340f), kneeF = v(0.580f, 0.720f), footF = v(0.560f, 0.920f),
                toeF = v(0.625f, 0.920f)
            ),
            poseB = MotionPose(
                head = v(0.696f, 0.176f), neck = v(0.646f, 0.285f), hip = v(0.560f, 0.520f), elbowN = v(0.740f, 0.389f),
                handN = v(0.860f, 0.340f), kneeN = v(0.390f, 0.626f), footN = v(0.223f, 0.715f), toeN = v(0.243f, 0.772f),
                elbowF = v(0.740f, 0.389f), handF = v(0.860f, 0.340f), kneeF = v(0.580f, 0.720f), footF = v(0.560f, 0.920f),
                toeF = v(0.625f, 0.920f)
            )
        )
        MotionPattern.FRONT_RAISE -> MotionDef(
            view = MotionView.SIDE,
            durationMillis = 1800,
            anchor = null,
            props = listOf(),
            poseA = MotionPose(
                head = v(0.460f, 0.140f), neck = v(0.460f, 0.270f), hip = v(0.460f, 0.530f), elbowN = v(0.470f, 0.410f),
                handN = v(0.480f, 0.540f), kneeN = v(0.475f, 0.730f), footN = v(0.460f, 0.920f), toeN = v(0.525f, 0.920f),
                elbowF = v(0.470f, 0.410f), handF = v(0.480f, 0.540f), kneeF = v(0.475f, 0.730f), footF = v(0.460f, 0.920f),
                toeF = v(0.525f, 0.920f)
            ),
            poseB = MotionPose(
                head = v(0.460f, 0.140f), neck = v(0.460f, 0.270f), hip = v(0.460f, 0.530f), elbowN = v(0.600f, 0.280f),
                handN = v(0.730f, 0.270f), kneeN = v(0.475f, 0.730f), footN = v(0.460f, 0.920f), toeN = v(0.525f, 0.920f),
                elbowF = v(0.600f, 0.280f), handF = v(0.730f, 0.270f), kneeF = v(0.475f, 0.730f), footF = v(0.460f, 0.920f),
                toeF = v(0.525f, 0.920f)
            )
        )
        MotionPattern.UPRIGHT_ROW -> MotionDef(
            view = MotionView.FRONT,
            durationMillis = 1800,
            anchor = null,
            props = listOf(),
            poseA = MotionPose(
                head = v(0.500f, 0.150f), neck = v(0.500f, 0.280f), hip = v(0.500f, 0.540f), elbowN = v(0.437f, 0.405f),
                handN = v(0.440f, 0.535f), kneeN = v(0.465f, 0.730f), footN = v(0.460f, 0.920f), toeN = v(0.425f, 0.920f),
                elbowF = v(0.563f, 0.405f), handF = v(0.560f, 0.535f), kneeF = v(0.535f, 0.730f), footF = v(0.540f, 0.920f),
                toeF = v(0.575f, 0.920f)
            ),
            poseB = MotionPose(
                head = v(0.500f, 0.150f), neck = v(0.500f, 0.280f), hip = v(0.500f, 0.540f), elbowN = v(0.464f, 0.145f),
                handN = v(0.430f, 0.270f), kneeN = v(0.465f, 0.730f), footN = v(0.460f, 0.920f), toeN = v(0.425f, 0.920f),
                elbowF = v(0.536f, 0.145f), handF = v(0.570f, 0.270f), kneeF = v(0.535f, 0.730f), footF = v(0.540f, 0.920f),
                toeF = v(0.575f, 0.920f)
            )
        )
        MotionPattern.TRICEP_KICKBACK -> MotionDef(
            view = MotionView.SIDE,
            durationMillis = 1800,
            anchor = null,
            props = listOf(),
            poseA = MotionPose(
                head = v(0.705f, 0.421f), neck = v(0.594f, 0.466f), hip = v(0.360f, 0.580f), elbowN = v(0.454f, 0.471f),
                handN = v(0.454f, 0.601f), kneeN = v(0.486f, 0.736f), footN = v(0.440f, 0.920f), toeN = v(0.505f, 0.920f),
                elbowF = v(0.454f, 0.471f), handF = v(0.454f, 0.601f), kneeF = v(0.486f, 0.736f), footF = v(0.440f, 0.920f),
                toeF = v(0.505f, 0.920f)
            ),
            poseB = MotionPose(
                head = v(0.705f, 0.421f), neck = v(0.594f, 0.466f), hip = v(0.360f, 0.580f), elbowN = v(0.454f, 0.471f),
                handN = v(0.324f, 0.475f), kneeN = v(0.486f, 0.736f), footN = v(0.440f, 0.920f), toeN = v(0.505f, 0.920f),
                elbowF = v(0.454f, 0.471f), handF = v(0.324f, 0.475f), kneeF = v(0.486f, 0.736f), footF = v(0.440f, 0.920f),
                toeF = v(0.505f, 0.920f)
            )
        )
        MotionPattern.FLOOR_CRUNCH -> MotionDef(
            view = MotionView.SIDE,
            durationMillis = 1800,
            anchor = null,
            props = listOf(),
            poseA = MotionPose(
                head = v(0.091f, 0.910f), neck = v(0.211f, 0.897f), hip = v(0.460f, 0.880f), elbowN = v(0.251f, 0.797f),
                handN = v(0.111f, 0.860f), kneeN = v(0.629f, 0.773f), footN = v(0.760f, 0.910f), toeN = v(0.820f, 0.910f),
                elbowF = v(0.251f, 0.797f), handF = v(0.111f, 0.860f), kneeF = v(0.629f, 0.773f), footF = v(0.760f, 0.910f),
                toeF = v(0.820f, 0.910f)
            ),
            poseB = MotionPose(
                head = v(0.194f, 0.628f), neck = v(0.263f, 0.726f), hip = v(0.460f, 0.880f), elbowN = v(0.343f, 0.666f),
                handN = v(0.214f, 0.588f), kneeN = v(0.629f, 0.773f), footN = v(0.760f, 0.910f), toeN = v(0.820f, 0.910f),
                elbowF = v(0.343f, 0.666f), handF = v(0.214f, 0.588f), kneeF = v(0.629f, 0.773f), footF = v(0.760f, 0.910f),
                toeF = v(0.820f, 0.910f)
            )
        )
        MotionPattern.IDLE -> MotionDef(
            view = MotionView.FRONT,
            durationMillis = 2400,
            anchor = null,
            props = listOf(),
            poseA = MotionPose(
                head = v(0.500f, 0.140f), neck = v(0.500f, 0.270f), hip = v(0.500f, 0.530f), elbowN = v(0.462f, 0.405f),
                handN = v(0.449f, 0.534f), kneeN = v(0.466f, 0.727f), footN = v(0.460f, 0.917f), toeN = v(0.425f, 0.925f),
                elbowF = v(0.538f, 0.405f), handF = v(0.551f, 0.534f), kneeF = v(0.534f, 0.727f), footF = v(0.540f, 0.917f),
                toeF = v(0.575f, 0.925f)
            ),
            poseB = MotionPose(
                head = v(0.500f, 0.120f), neck = v(0.500f, 0.250f), hip = v(0.500f, 0.510f), elbowN = v(0.462f, 0.385f),
                handN = v(0.449f, 0.514f), kneeN = v(0.467f, 0.707f), footN = v(0.462f, 0.897f), toeN = v(0.426f, 0.905f),
                elbowF = v(0.538f, 0.385f), handF = v(0.551f, 0.514f), kneeF = v(0.533f, 0.707f), footF = v(0.538f, 0.897f),
                toeF = v(0.574f, 0.905f)
            )
        )
}
