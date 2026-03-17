package com.nothinglondon.sdkdemo.demos 

import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

// Add this file to your GlyphMatrix-Example-Project under:
// app/src/main/java/com/nothinglondon/sdkdemo/demos/

class GlyphAquariumDemo {

    private val SIZE = 25
    private var tick = 0

    // Frame output array expected by GlyphMatrixManager
    val outputFrame = IntArray(SIZE * SIZE)

    // Translated SPECIES Data
    private val SPECIES = mapOf(
        "fish" to arrayOf(
            "00004997400000",
            "00499119970990",
            "09991119999110",
            "00499119970990",
            "00004997400000"
        ),
        "shark" to arrayOf(
            "0000000000004000000",
            "0000000000079000000",
            "0000000000499400004",
            "0000000007999900049",
            "0000049999999999999",
            "0049999999999999997",
            "0999911999999999900",
            "9991111199999999997",
            "0999911999999999900",
            "0049999999999999997",
            "0000049999999900049",
            "0000000004999000004",
            "0000000000079000000",
            "0000000000004000000"
        ),
        "ray" to arrayOf(
            "0000479740000000",
            "0047991199740000",
            "0799111119970000",
            "9991111199974411",
            "0799111119970000",
            "0047991199740000",
            "0000479740000000"
        ),
        "squid" to arrayOf(
            "000000000400007",
            "000000004900490",
            "000499999900994",
            "049999999999999", 
            "499999999999111", 
            "049999999999999",
            "000499999900994",
            "000000004900490",
            "000000000400007"
        ),
        "crab" to arrayOf(
            "9000009",
            "0900090",
            "0499940",
            "9901099",
            "4999994",
            "0900090",
            "4000004"
        ),
        "smallFish" to arrayOf(
            "0099704",
            "9911991",
            "0099704"
        ),
        "hook" to arrayOf(
            "090",
            "090",
            "090",
            "090",
            "099",
            "909",
            "099"
        ),
        "bubbleBig" to arrayOf(
            "04940",
            "49094",
            "90009",
            "49094",
            "04940"
        ),
        "bubbleSmall" to arrayOf(
            "070",
            "707",
            "070"
        )
    )

    data class Decor(val x: Int, val y: Int, val h: Int, val offset: Double)
    
    private val decor = listOf(
        Decor(3, 22, 3, 0.0), Decor(6, 21, 4, 1.0),
        Decor(9, 23, 2, 2.0), Decor(12, 22, 3, 3.0),
        Decor(15, 21, 4, 0.5), Decor(18, 22, 3, 1.5),
        Decor(21, 23, 2, 2.5)
    )

    class Bubble(var x: Double, var y: Double, var speed: Double, var size: String, var wobble: Double)

    // Demo State
    private var sceneType = "wait"
    private var sceneTimer = 40
    private var posX = 30.0
    private var posY = 10.0
    private var angle = 0.0
    private var hookY = -10.0
    private var fishPhase = 0
    private var bubbles = mutableListOf<Bubble>()

    init {
        initEvent("wait")
    }

    private fun initEvent(type: String) {
        sceneType = type
        posX = 30.0
        sceneTimer = 0
        angle = 0.0

        when (type) {
            "hook" -> {
                hookY = -15.0
                fishPhase = 0
                posX = 34.0
                posY = 14.0
            }
            "shark" -> posY = 7.0
            "ray" -> posY = 9.0
            "school" -> posY = 5.0
            "squid" -> posY = 9.0
            "crab" -> sceneTimer = 0
            "idle" -> {
                bubbles.clear()
                for (i in 0 until 4) {
                    bubbles.add(
                        Bubble(
                            x = 5.0 + Random.nextDouble() * 15.0,
                            y = 25.0 + Random.nextDouble() * 20.0,
                            speed = 0.1 + Random.nextDouble() * 0.1,
                            size = if (Random.nextBoolean()) "big" else "small",
                            wobble = Random.nextDouble() * Math.PI * 2.0
                        )
                    )
                }
                sceneTimer = 0
            }
            "fish" -> posY = 13.0
            "wait" -> {
                sceneTimer = (30 + Random.nextInt(60))
            }
        }
    }

    private fun endEvent() {
        initEvent("wait")
    }

    private fun updateLogic() {
        if (sceneType == "wait") {
            sceneTimer--
            if (sceneTimer <= 0) {
                val r = Random.nextDouble()
                val next = when {
                    r < 0.1 -> "hook"
                    r < 0.25 -> "shark"
                    r < 0.45 -> "ray"
                    r < 0.60 -> "school"
                    r < 0.75 -> "crab"
                    r < 0.85 -> "squid"
                    else -> "idle"
                }
                initEvent(next)
            }
        } else {
            sceneTimer++
            if (sceneType == "hook") {
                if (fishPhase == 0) {
                    if (hookY < 12.0) hookY += 0.25
                    if (posX > 18.0) posX -= 0.35
                    if (hookY >= 12.0 && posX <= 18.0) {
                        fishPhase = 1
                        sceneTimer = 0
                    }
                } else if (fishPhase == 1) {
                    if (sceneTimer > 40) fishPhase = 2
                } else if (fishPhase == 2) {
                    posX += 0.7
                    hookY -= 0.5
                    if (posX > 35.0) endEvent()
                }
            } else if (sceneType == "shark") {
                posX -= 0.40
                if (posX < -25.0) endEvent()
            } else if (sceneType == "squid") {
                if (sceneTimer % 30 < 8) {
                    posX -= 0.8
                } else {
                    posX -= 0.15
                }
                if (posX < -20.0) endEvent()
            } else if (sceneType == "crab") {
                val progress = sceneTimer.toDouble() / 200.0
                angle = progress * -Math.PI
                posX = 12.0 + cos(angle) * 11.0
                posY = 12.0 + sin(angle) * 11.0
                if (sceneTimer > 200) endEvent()
            } else if (sceneType == "idle") {
                for (b in bubbles) {
                    b.y -= b.speed
                    if (b.y < -10.0) {
                        b.y = 25.0 + Random.nextDouble() * 15.0
                        b.x = 5.0 + Random.nextDouble() * 15.0
                    }
                }
                if (sceneTimer > 300) endEvent()
            } else {
                posX -= 0.25
                if (posX < -20.0) endEvent()
            }
        }
    }

    fun renderNextFrame(): IntArray {
        // Clear frame
        for (i in outputFrame.indices) { outputFrame[i] = 0 }
        
        tick++
        updateLogic()

        // 1. Draw Decor (Seaweed)
        for (d in decor) {
            val sway = sin(tick * 0.05 + d.offset) * 0.8
            for (i in 0 until d.h) {
                val bend = (i.toDouble() / d.h) * sway
                val tx = (d.x + bend).toInt()
                val ty = (SIZE - 1) - i
                if (tx in 0 until SIZE && ty in 0 until SIZE) {
                    val idx = ty * SIZE + tx
                    outputFrame[idx] = 80 + (i * 15)
                }
            }
        }

        // 2. Draw Active Events
        if (sceneType != "wait") {
            val tailWag = sin(tick * 0.3) * 0.7
            val wingFlap = sin(tick * 0.1) * 1.2

            if (sceneType == "idle") {
                for (b in bubbles) {
                    val bx = (b.x + sin(tick * 0.05 + b.wobble) * 2.0).toInt()
                    val by = b.y.toInt()
                    drawShape(SPECIES[if (b.size == "big") "bubbleBig" else "bubbleSmall"], bx, by)
                }
            } else if (sceneType == "school") {
                val fishies = listOf(
                    Pair(posX, posY),
                    Pair(posX + 8, posY + 3),
                    Pair(posX + 4, posY + 7),
                    Pair(posX + 10, posY + 10)
                )
                fishies.forEachIndexed { i, f ->
                    val individualWag = sin(tick * 0.3 + i) * 0.4
                    drawShape(
                        SPECIES["smallFish"], 
                        f.first.toInt(), (f.second + individualWag).toInt(), 
                        wagOffset = individualWag, wagLength = 2
                    )
                }
            } else if (sceneType == "ray") {
                drawShape(SPECIES["ray"], posX.toInt(), posY.toInt(), flap = wingFlap, wagOffset = tailWag * 0.5, wagLength = 6)
            } else if (sceneType == "shark") {
                val slowWag = sin(tick * 0.1) * 1.5
                drawShape(SPECIES["shark"], posX.toInt(), posY.toInt(), wagOffset = slowWag, wagLength = 7)
            } else if (sceneType == "squid") {
                val isJetting = sceneTimer % 30 < 8
                val tentaclePulse = if (isJetting) 0.0 else 0.6
                drawShape(SPECIES["squid"], posX.toInt(), posY.toInt(), pulse = tentaclePulse)
            } else if (sceneType == "crab") {
                val isScuttling = (sceneTimer % 6 < 3)
                drawShape(SPECIES["crab"], posX.toInt(), posY.toInt(), scuttle = if (isScuttling) 1 else 0, rotation = angle - Math.PI / 2)
            } else if (sceneType == "hook") {
                val stringEndY = (hookY - 3.5).toInt()
                for (y in 0..stringEndY) {
                    val idx = y * SIZE + 12
                    if (idx in 0 until 625) {
                        outputFrame[idx] = 200
                    }
                }
                drawShape(SPECIES["hook"], 12, hookY.toInt())

                val isFlipped = fishPhase == 2
                val swimWag = if (fishPhase == 1) 0.0 else tailWag * (if (isFlipped) 2.0 else 1.0)
                drawShape(SPECIES["fish"], posX.toInt(), posY.toInt(), flipX = isFlipped, wagOffset = swimWag, wagLength = 3)
            } else {
                drawShape(SPECIES[sceneType], posX.toInt(), posY.toInt(), wagOffset = tailWag, wagLength = 4)
            }
        }

        // Apply Circular bounds masking properly at the end
        for (y in 0 until SIZE) {
            for (x in 0 until SIZE) {
                val dist = kotlin.math.sqrt((x - 12.0) * (x - 12.0) + (y - 12.0) * (y - 12.0))
                if (dist > 12.37) {
                    val idx = y * SIZE + x
                    outputFrame[idx] = 0
                }
            }
        }

        return outputFrame
    }

    private fun drawShape(
        shape: Array<String>?, ox: Int, oy: Int,
        flipX: Boolean = false,
        wagOffset: Double = 0.0,
        wagLength: Int = 4,
        flap: Double = 0.0,
        pulse: Double = 0.0,
        scuttle: Int = 0,
        rotation: Double? = null
    ) {
        if (shape == null) return
        val srcW = shape[0].length
        val srcH = shape.size

        val cx = srcW / 2.0
        val cy = srcH / 2.0

        for (srcY in 0 until srcH) {
            for (rawSrcX in 0 until srcW) {
                val srcX = if (flipX) srcW - 1 - rawSrcX else rawSrcX
                val char = shape[srcY][srcX]

                if (char != '0') {
                    var py = srcY.toDouble()
                    val spriteX = if (flipX) srcW - 1 - srcX else srcX

                    // Wag
                    if (wagOffset != 0.0 && spriteX >= (srcW - wagLength)) {
                        val tailFactor = (spriteX - (srcW - wagLength)).toDouble() / wagLength
                        py += Math.round(wagOffset * tailFactor * 2.0)
                    }

                    // Flap
                    if (flap != 0.0 && (srcY < 2 || srcY > srcH - 3)) {
                        val intensity = if (srcY < 2) (2.0 - srcY) else (srcY - (srcH - 3)).toDouble()
                        py += if (srcY < 2) -Math.round(flap * intensity) else Math.round(flap * intensity)
                    }

                    // Pulse
                    if (pulse != 0.0 && spriteX > srcW / 2.0) {
                        val centerDiff = srcY - srcH / 2.0
                        py -= Math.round(centerDiff * pulse)
                    }

                    // Scuttle
                    if (scuttle != 0 && srcY >= srcH - 1) {
                        py -= scuttle
                    }

                    var tx = 0
                    var ty = 0

                    if (rotation != null) {
                        val rx = rawSrcX - cx
                        val ry = py - cy
                        val rotX = rx * Math.cos(rotation) - ry * Math.sin(rotation)
                        val rotY = rx * Math.sin(rotation) + ry * Math.cos(rotation)
                        tx = (ox + rotX).toInt()
                        ty = (oy + rotY).toInt()
                    } else {
                        tx = (ox + rawSrcX - cx).toInt()
                        ty = (oy + py - cy).toInt()
                    }

                    if (tx in 0 until SIZE && ty in 0 until SIZE) {
                        val idx = ty * SIZE + tx
                        val bValue = if (char == '1') 40 else Character.getNumericValue(char) * 28
                        if (bValue > outputFrame[idx]) {
                            outputFrame[idx] = bValue
                        }
                    }
                }
            }
        }
    }
}
