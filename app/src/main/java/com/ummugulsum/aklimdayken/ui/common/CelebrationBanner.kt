package com.ummugulsum.aklimdayken.ui.common

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.ummugulsum.aklimdayken.ui.theme.LocalExtraColors

/**
 * Günün bütün görevleri bitince beliren kutlama kartı.
 * Neşeli modda zıplayan 🎉, Sade modda sakin bir onay ikonu.
 */
@Composable
fun CelebrationBanner(visible: Boolean, modifier: Modifier = Modifier) {
    val extra = LocalExtraColors.current
    AnimatedVisibility(
        visible = visible,
        enter = scaleIn() + fadeIn(),
        exit = scaleOut() + fadeOut(),
        modifier = modifier
    ) {
        val transition = rememberInfiniteTransition(label = "kutlama")
        val wiggle by transition.animateFloat(
            initialValue = -12f, targetValue = 12f,
            animationSpec = infiniteRepeatable(tween(450), RepeatMode.Reverse), label = "salla"
        )
        val pulse by transition.animateFloat(
            initialValue = 1f, targetValue = 1.15f,
            animationSpec = infiniteRepeatable(tween(600), RepeatMode.Reverse), label = "nabız"
        )
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
        ) {
            Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                if (extra.useEmoji) {
                    Text("🎉", style = MaterialTheme.typography.headlineMedium, modifier = Modifier.rotate(wiggle).scale(pulse))
                } else {
                    Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = extra.success, modifier = Modifier.scale(pulse))
                }
                Spacer(Modifier.width(14.dp))
                Column {
                    Text(
                        if (extra.useEmoji) "Bugünü tamamladın!" else "Tüm görevler tamamlandı",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Text(
                        if (extra.useEmoji) "Harikasın, kendine bir çay ısmarla ☕✨" else "Günün hedefi tamamlandı. Tebrikler.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }
        }
    }
}
