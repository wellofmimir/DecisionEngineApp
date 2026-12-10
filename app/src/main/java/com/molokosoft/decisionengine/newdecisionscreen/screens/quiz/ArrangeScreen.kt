package com.molokosoft.decisionengine.newdecisionscreen.screens.quiz

import com.molokosoft.decisionengine.commonuielements.DecisionEngineLogo
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.toMutableStateList
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.molokosoft.decisionengine.commonuielements.buttons.ActionButtonWithSecondaryText
import com.molokosoft.decisionengine.theme.DecisionBlue
import com.molokosoft.decisionengine.theme.DecisionBlueLight
import com.molokosoft.decisionengine.theme.LocalAppTypography

@Composable
private fun ArrangeTile(
    text: String,
    rank: Int,
    isDragging: Boolean,
    modifier: Modifier = Modifier
) {
    val typography = LocalAppTypography.current
    val textColor = if (isDragging) Color.Black else Color.White

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(if (isDragging) DecisionBlueLight else DecisionBlue)
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "$rank.",
            fontSize = typography.titleSmall.fontSize * 1.1f,
            color = textColor
        )
        Text(
            modifier = Modifier.weight(1f),
            text = text,
            fontSize = typography.titleSmall.fontSize * 1.1f,
            overflow = TextOverflow.Ellipsis,
            color = textColor
        )
    }
}

@Composable
fun ArrangeScreen(
    question: String,
    options: List<String>,
    onNextClicked: (rankedItems: List<String>) -> Unit,
    onBackClicked: () -> Unit,
    modifier: Modifier = Modifier
) {
    val typography = LocalAppTypography.current
    val arrangedOptions = remember(question, options) {
        options.mapIndexed { index, label -> IndexedValue(index, label) }.toMutableStateList()
    }
    var draggedOffset by remember(question, options) { mutableFloatStateOf(0f) }
    var draggedItemId by remember(question, options) { mutableStateOf<Int?>(null) }
    val itemBounds = remember(question, options) { mutableStateMapOf<Int, Rect>() }

    Column(
        modifier = modifier.fillMaxSize().background(Color.White),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        DecisionEngineLogo()

        Text(
            text = question,
            modifier = Modifier.padding(horizontal = 16.dp),
            textAlign = TextAlign.Center,
            fontSize = typography.titleMedium.fontSize,
            color = Color.Black
        )
        Text(
            text = "Drag the items to rank your priorities, most important first.",
            modifier = Modifier.padding(start = 16.dp, top = 8.dp, end = 16.dp),
            textAlign = TextAlign.Center,
            fontSize = typography.titleSmall.fontSize,
            color = Color.Black
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .clipToBounds()
                .padding(horizontal = 8.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            arrangedOptions.forEachIndexed { index, item ->
                val itemId = item.index
                val isDragging = draggedItemId == itemId
                key(itemId) {
                    ArrangeTile(
                        modifier = Modifier
                            .weight(1f)
                            .zIndex(if (isDragging) 1f else 0f)
                            .onGloballyPositioned {
                                itemBounds[itemId] = it.boundsInRoot()
                            }
                            .graphicsLayer {
                                if (isDragging) {
                                    translationY = draggedOffset
                                    scaleX = 1.1f
                                    scaleY = 1.1f
                                    shadowElevation = 12.dp.toPx()
                                }
                            }
                            .pointerInput(arrangedOptions, itemId) {
                                detectDragGestures(
                                    onDragStart = {
                                        draggedItemId = itemId
                                        draggedOffset = 0f
                                    },
                                    onDrag = { change, dragAmount ->
                                        change.consume()
                                        draggedOffset += dragAmount.y

                                        val currentIndex = arrangedOptions.indexOf(item)
                                        val currentBounds = itemBounds[itemId]
                                            ?: return@detectDragGestures
                                        val targetIndex = when {
                                            dragAmount.y > 0 -> currentIndex + 1
                                            dragAmount.y < 0 -> currentIndex - 1
                                            else -> return@detectDragGestures
                                        }
                                        val targetItem = arrangedOptions.getOrNull(targetIndex)
                                            ?: return@detectDragGestures
                                        val targetBounds = itemBounds[targetItem.index]
                                            ?: return@detectDragGestures
                                        val slotDistance = targetBounds.center.y - currentBounds.center.y
                                        val shouldSwap = when {
                                            dragAmount.y > 0 -> draggedOffset > slotDistance
                                            else -> draggedOffset < slotDistance
                                        }

                                        if (shouldSwap) {
                                            val moved = arrangedOptions.removeAt(currentIndex)
                                            arrangedOptions.add(targetIndex, moved)
                                            draggedOffset -= slotDistance
                                        }
                                    },
                                    onDragEnd = {
                                        draggedItemId = null
                                        draggedOffset = 0f
                                    },
                                    onDragCancel = {
                                        draggedItemId = null
                                        draggedOffset = 0f
                                    }
                                )
                            },
                        text = item.value,
                        rank = index + 1,
                        isDragging = isDragging
                    )
                }
            }
        }

        ActionButtonWithSecondaryText(
            actionText = "Done",
            onAction = { onNextClicked(arrangedOptions.map { it.value }) },
            secondaryText = "Back",
            onSecondaryAction = onBackClicked,
            modifier = Modifier.padding(bottom = 16.dp)
        )
    }
}
