package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.LetterFeedback
import com.example.ui.theme.LocalGridleColors
import com.example.ui.theme.PlusJakartaSansFontFamily

private val ROW_1 = listOf('Q', 'W', 'E', 'R', 'T', 'Y', 'U', 'I', 'O', 'P')
private val ROW_2 = listOf('A', 'S', 'D', 'F', 'G', 'H', 'J', 'K', 'L')
private val ROW_3 = listOf('Z', 'X', 'C', 'V', 'B', 'N', 'M')

@Composable
fun GameKeyboard(
    keyStates: Map<Char, LetterFeedback>,
    canSubmit: Boolean,
    enabled: Boolean,
    onKeyTap: (Char) -> Unit,
    onBackspace: () -> Unit,
    onCheck: () -> Unit,
    modifier: Modifier = Modifier,
    submitLabel: String? = null
) {
    val gridleColors = LocalGridleColors.current

    Column(
        modifier = modifier
            .fillMaxWidth(0.95f)
            .widthIn(max = 532.dp)
            .padding(horizontal = 4.dp),
        verticalArrangement = Arrangement.spacedBy(5.5.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Row 1
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            ROW_1.forEach { ch ->
                LetterKey(
                    letter = ch,
                    feedback = keyStates[ch] ?: LetterFeedback.NONE,
                    enabled = enabled,
                    onClick = { onKeyTap(ch) },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Row 2
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 15.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            ROW_2.forEach { ch ->
                LetterKey(
                    letter = ch,
                    feedback = keyStates[ch] ?: LetterFeedback.NONE,
                    enabled = enabled,
                    onClick = { onKeyTap(ch) },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Row 3: CHECK + letters + Backspace
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            val checkBg by animateColorAsState(
                targetValue = if (canSubmit && enabled) gridleColors.wordleGreen else gridleColors.keyBg,
                animationSpec = tween(200),
                label = "checkBg"
            )
            val checkFg by animateColorAsState(
                targetValue = if (canSubmit && enabled) gridleColors.onFeedback else gridleColors.onKey,
                animationSpec = tween(200),
                label = "checkFg"
            )
            val checkDesc = stringResource(R.string.cd_submit_word)
            Box(
                modifier = Modifier
                    .weight(1.65f)
                    .height(47.5.dp)
                    .clip(RoundedCornerShape(6.5.dp))
                    .background(checkBg)
                    .clickable(
                        enabled = enabled,
                        interactionSource = remember { MutableInteractionSource() },
                        indication = ripple(),
                        onClick = onCheck
                    )
                    .semantics { contentDescription = checkDesc }
                    .testTag("key_check"),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = submitLabel ?: stringResource(R.string.label_check),
                    fontFamily = PlusJakartaSansFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 10.5.sp,
                    letterSpacing = 0.5.sp,
                    color = checkFg
                )
            }

            ROW_3.forEach { ch ->
                LetterKey(
                    letter = ch,
                    feedback = keyStates[ch] ?: LetterFeedback.NONE,
                    enabled = enabled,
                    onClick = { onKeyTap(ch) },
                    modifier = Modifier.weight(1f)
                )
            }

            val backDesc = stringResource(R.string.cd_backspace)
            Box(
                modifier = Modifier
                    .weight(1.45f)
                    .height(47.5.dp)
                    .clip(RoundedCornerShape(6.5.dp))
                    .background(gridleColors.keyBg)
                    .clickable(
                        enabled = enabled,
                        interactionSource = remember { MutableInteractionSource() },
                        indication = ripple(),
                        onClick = onBackspace
                    )
                    .semantics { contentDescription = backDesc }
                    .testTag("key_backspace"),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.Backspace,
                    contentDescription = null,
                    tint = gridleColors.onKey,
                    modifier = Modifier.size(19.dp)
                )
            }
        }
    }
}

@Composable
private fun LetterKey(
    letter: Char,
    feedback: LetterFeedback,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val gridleColors = LocalGridleColors.current

    val targetBg = when (feedback) {
        LetterFeedback.CORRECT -> gridleColors.wordleGreen
        LetterFeedback.PRESENT -> gridleColors.wordleYellow
        LetterFeedback.ABSENT -> gridleColors.wordleAbsent
        LetterFeedback.NONE -> gridleColors.keyBg
    }
    val targetFg = when (feedback) {
        LetterFeedback.NONE -> gridleColors.onKey
        else -> gridleColors.onFeedback
    }

    val bg by animateColorAsState(targetValue = targetBg, animationSpec = tween(220), label = "keyBg")
    val fg by animateColorAsState(targetValue = targetFg, animationSpec = tween(200), label = "keyFg")

    Box(
        modifier = modifier
            .height(47.5.dp)
            .clip(RoundedCornerShape(6.5.dp))
            .background(bg)
            .clickable(
                enabled = enabled,
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(),
                onClick = onClick
            )
            .testTag("key_${letter.lowercaseChar()}"),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = letter.toString(),
            fontFamily = PlusJakartaSansFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp,
            color = fg
        )
    }
}
