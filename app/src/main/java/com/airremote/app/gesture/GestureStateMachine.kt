package com.airremote.app.gesture

import com.airremote.app.core.model.GestureType
import com.airremote.app.core.model.HandLandmark
import com.airremote.app.vision.HandLandmarkDetector
import kotlin.math.abs

class GestureStateMachine {

    private val detector = HandLandmarkDetector()
    private val magicCursorEngine = MagicCursorEngine()
    private val pinchDetector = PinchDetector()
    private val wristDetector = WristRotationDetector()

    private var lastGestureTriggerTime = 0L
    private var fistStartTime = 0L
    private var lastCustomGestureTime = 0L

    data class GestureResult(
        val gesture: GestureType,
        val confidence: Float,
        val cursorX: Float = 0.5f,
        val cursorY: Float = 0.5f,
        val fistHoldProgress: Float = 0f,
        val customKey: String? = null
    )

    fun evaluate(
        landmarks: List<HandLandmark>,
        rawConfidence: Float,
        sensitivity: Float = 0.75f,
        pointerSpeed: Float = 1.2f,
        smoothing: Float = 0.6f
    ): GestureResult {
        if (landmarks.size < 21) {
            wristDetector.reset()
            fistStartTime = 0L
            return GestureResult(GestureType.NONE, 0f)
        }

        val wrist = landmarks[0]
        val thumbTip = landmarks[4]
        val thumbIp = landmarks[3]
        val indexTip = landmarks[8]
        val indexPip = landmarks[6]
        val indexMcp = landmarks[5]
        val middleTip = landmarks[12]
        val middlePip = landmarks[10]
        val middleMcp = landmarks[9]
        val ringTip = landmarks[16]
        val ringPip = landmarks[14]
        val pinkyTip = landmarks[20]
        val pinkyPip = landmarks[18]
        val pinkyMcp = landmarks[17]

        val indexExtended = detector.isFingerExtended(indexTip, indexPip, indexMcp, wrist)
        val middleExtended = detector.isFingerExtended(middleTip, middlePip, middleMcp, wrist)
        val ringExtended = detector.isFingerExtended(ringTip, ringPip, middleMcp, wrist)
        val pinkyExtended = detector.isFingerExtended(pinkyTip, pinkyPip, middleMcp, wrist)
        val thumbExtended = detector.isThumbExtended(thumbTip, thumbIp, indexMcp)

        val allExtended = indexExtended && middleExtended && ringExtended && pinkyExtended && thumbExtended
        val allCurled = !indexExtended && !middleExtended && !ringExtended && !pinkyExtended

        val now = System.currentTimeMillis()

        // 1. CLOSED FIST (Hold for Back / Return)
        if (allCurled && !thumbExtended) {
            if (fistStartTime == 0L) {
                fistStartTime = now
            }
            val elapsed = now - fistStartTime
            val progress = (elapsed.toFloat() / 1500f).coerceIn(0f, 1f)
            return if (progress >= 1f) {
                fistStartTime = 0L
                GestureResult(GestureType.CLOSED_FIST_HOME, 0.98f, fistHoldProgress = 1f)
            } else {
                GestureResult(GestureType.NONE, 0.95f, fistHoldProgress = progress)
            }
        } else {
            fistStartTime = 0L
        }

        // 2. FINGER ON LIPS (Shh - Instant Mute)
        // Index is extended vertically near upper center of frame, other fingers curled
        val isIndexVertical = indexExtended && abs(indexTip.x - indexMcp.x) < 0.08f
        if (isIndexVertical && !middleExtended && !ringExtended && !pinkyExtended && indexTip.y < 0.45f) {
            if (now - lastGestureTriggerTime > 900L) {
                lastGestureTriggerTime = now
                return GestureResult(GestureType.FINGER_ON_LIPS_MUTE, 0.97f)
            }
        }

        // 3. PEACE SIGN (Index + Middle extended, Ring + Pinky curled)
        val isPeaceSign = indexExtended && middleExtended && !ringExtended && !pinkyExtended
        if (isPeaceSign) {
            // Check wrist rotation first (Continuous Rotary Volume Dial)
            val wristRotation = wristDetector.detectRotation(wrist, middleMcp)
            if (wristRotation == WristRotationDetector.WristRotationState.CLOCKWISE) {
                return GestureResult(GestureType.ROTATE_WRIST_CW_VOL_UP, 0.96f)
            } else if (wristRotation == WristRotationDetector.WristRotationState.COUNTER_CLOCKWISE) {
                return GestureResult(GestureType.ROTATE_WRIST_CCW_VOL_DOWN, 0.96f)
            }

            // Differentiate Palm Forward vs Palm Backwards
            // Palm forward: thumb is on opposite side of pinky
            val isPalmForward = (indexMcp.x - pinkyMcp.x) * (thumbTip.x - indexMcp.x) >= 0
            if (now - lastGestureTriggerTime > 350L) {
                lastGestureTriggerTime = now
                return if (isPalmForward) {
                    GestureResult(GestureType.PEACE_SIGN_UP, 0.97f)
                } else {
                    GestureResult(GestureType.REVERSE_PEACE_DOWN, 0.97f)
                }
            }
        }

        // 4. PINCH CLICK: Index & Thumb tips close together while aiming
        val (cursorX, cursorY) = magicCursorEngine.calculateCursorPosition(indexTip, pointerSpeed, smoothing)
        val isPinching = pinchDetector.isPinching(indexTip, thumbTip)
        val pinchState = pinchDetector.updatePinchState(isPinching)

        if (pinchState == PinchDetector.PinchState.START) {
            lastGestureTriggerTime = now
            return GestureResult(
                gesture = GestureType.PINCH_CLICK,
                confidence = 0.98f,
                cursorX = cursorX,
                cursorY = cursorY
            )
        } else if (pinchState == PinchDetector.PinchState.HOLDING) {
            return GestureResult(
                gesture = GestureType.HOLD_PINCH_DRAG,
                confidence = 0.98f,
                cursorX = cursorX,
                cursorY = cursorY
            )
        }

        // 5. OPEN PALM (Media Play / Pause)
        if (allExtended) {
            if (now - lastGestureTriggerTime > 900L) {
                lastGestureTriggerTime = now
                return GestureResult(GestureType.OPEN_PALM_PLAY_PAUSE, 0.96f)
            }
        }

        // 6. CUSTOM HAND POSES
        // Rock On (Index + Pinky extended, Middle + Ring curled)
        if (indexExtended && pinkyExtended && !middleExtended && !ringExtended) {
            if (now - lastCustomGestureTime > 1200L) {
                lastCustomGestureTime = now
                return GestureResult(GestureType.ROCK_ON_CUSTOM, 0.95f, customKey = "ROCK_ON")
            }
        }

        // Call Me (Thumb + Pinky extended, Index + Middle + Ring curled)
        if (thumbExtended && pinkyExtended && !indexExtended && !middleExtended && !ringExtended) {
            if (now - lastCustomGestureTime > 1200L) {
                lastCustomGestureTime = now
                return GestureResult(GestureType.CALL_ME_CUSTOM, 0.95f, customKey = "CALL_ME")
            }
        }

        // Double Index (Two-Finger Point)
        if (indexExtended && middleExtended && !ringExtended && !pinkyExtended && detector.distance(indexTip, middleTip) < 0.06f) {
            if (now - lastCustomGestureTime > 1200L) {
                lastCustomGestureTime = now
                return GestureResult(GestureType.DOUBLE_INDEX_CUSTOM, 0.95f, customKey = "DOUBLE_INDEX")
            }
        }

        // Thumbs Up Hold (All curled except thumb up)
        if (allCurled && thumbExtended && thumbTip.y < thumbIp.y) {
            if (now - lastCustomGestureTime > 1200L) {
                lastCustomGestureTime = now
                return GestureResult(GestureType.THUMB_UP_HOLD_CUSTOM, 0.95f, customKey = "THUMB_UP_HOLD")
            }
        }

        // 7. DEFAULT: MAGIC CURSOR POINTER
        if (indexExtended && !middleExtended) {
            return GestureResult(
                gesture = GestureType.MAGIC_CURSOR,
                confidence = rawConfidence.coerceAtLeast(0.95f),
                cursorX = cursorX,
                cursorY = cursorY
            )
        }

        return GestureResult(GestureType.NONE, rawConfidence)
    }
}
