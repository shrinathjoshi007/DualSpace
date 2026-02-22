package com.dualspace.app.presentation.ui.components

import android.content.Context
import android.util.AttributeSet
import com.dualspace.app.R
import com.google.android.material.button.MaterialButton

class SecondaryButton @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : MaterialButton(context, attrs, defStyleAttr) {
    // Secondary button styling is defined in component_secondary_button.xml
    // This class provides a programmatic way to use the styled button
}
