package dev.alvr.katana.core.ui.modifiers

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shape
import com.eygraber.compose.placeholder.PlaceholderDefaults
import com.eygraber.compose.placeholder.PlaceholderHighlight
import com.eygraber.compose.placeholder.material3.placeholder
import com.eygraber.compose.placeholder.material3.shimmerHighlightColor
import com.eygraber.compose.placeholder.shimmer
import dev.alvr.katana.core.ui.theme.KatanaTheme

@Composable
@ReadOnlyComposable
@Suppress("ModifierComposable")
fun Modifier.katanaPlaceholder(visible: Boolean, shape: Shape? = null): Modifier =
    placeholder(
        visible = visible,
        shape = shape,
        highlight =
            PlaceholderHighlight.shimmer(
                highlightColor = PlaceholderDefaults.shimmerHighlightColor(alpha = KatanaTheme.alpha.alpha33),
            ),
    )
