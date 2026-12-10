package com.example.myapp014achristmasapp.ui

import android.animation.ObjectAnimator
import android.animation.ValueAnimator
import android.view.View
import android.view.animation.LinearInterpolator
import android.widget.FrameLayout
import android.widget.TextView
import com.example.myapp014achristmasapp.R
import kotlin.random.Random

/**
 * Padající sníh pro Štědrý den.
 * Do průhledné vrstvy (FrameLayout přes celou obrazovku) přidá vločky – obyčejné TextView s ❄.
 * Každá vločka má vlastní ObjectAnimator, který ji dokola posouvá shora dolů.
 */
class Snowfall(private val layer: FrameLayout) {

    private val animators = mutableListOf<ObjectAnimator>()
    private var running = false

    fun start(flakeCount: Int = 30) {
        if (running) return // sníh už padá
        running = true

        // Šířku a výšku vrstvy známe až po jejím vykreslení -> post { }
        layer.post {
            // Mezitím mohl uživatel obrazovku zavřít (zavolalo se stop) -> nic nespouštět
            if (!running) return@post

            val width = layer.width
            val height = layer.height.toFloat()

            repeat(flakeCount) {
                val flake = TextView(layer.context)
                flake.setText(R.string.snowflake)
                flake.setTextColor(layer.context.getColor(R.color.cream))
                flake.textSize = Random.nextInt(12, 26).toFloat() // různě velké vločky
                flake.alpha = 0.5f + Random.nextFloat() * 0.5f    // a různě průhledné
                flake.x = Random.nextInt(width).toFloat()         // náhodně vodorovně
                flake.translationY = -100f                        // na začátku nad obrazovkou
                layer.addView(flake)

                // Pohyb shora dolů; každá vločka padá jinak rychle a vyrazí v jinou chvíli
                val animator = ObjectAnimator.ofFloat(flake, View.TRANSLATION_Y, -100f, height)
                animator.duration = Random.nextLong(4000, 9000)
                animator.startDelay = Random.nextLong(0, 4000)
                animator.repeatCount = ValueAnimator.INFINITE      // dole začne znovu nahoře
                animator.interpolator = LinearInterpolator()       // stálá rychlost
                animator.start()

                animators.add(animator)
            }
        }
    }

    // Zastaví všechny animace a vločky odstraní (volá se v onDestroyView)
    fun stop() {
        running = false
        for (animator in animators) {
            animator.cancel()
        }
        animators.clear()
        layer.removeAllViews()
    }
}
