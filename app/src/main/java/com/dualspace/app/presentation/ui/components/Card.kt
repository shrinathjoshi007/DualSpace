package com.dualspace.app.presentation.ui.components

import android.content.Context
import android.util.AttributeSet
import android.view.LayoutInflater
import android.widget.FrameLayout
import android.widget.LinearLayout
import com.dualspace.app.R
import com.google.android.material.card.MaterialCardView

class Card @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : FrameLayout(context, attrs, defStyleAttr) {

    private val cardView: MaterialCardView
    private val contentContainer: LinearLayout

    init {
        val view = LayoutInflater.from(context).inflate(R.layout.component_card, this, true)
        cardView = view as MaterialCardView
        contentContainer = view.getChildAt(0) as LinearLayout
    }

    fun setContent(view: android.view.View) {
        contentContainer.removeAllViews()
        contentContainer.addView(view)
    }

    fun setCardElevation(elevation: Float) {
        cardView.cardElevation = elevation
    }

    fun setCardCornerRadius(radius: Float) {
        cardView.radius = radius
    }

    fun getCardView(): MaterialCardView = cardView
}
