package com.molokosoft.decisionengine.newdecisionscreen.dialogs

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.molokosoft.decisionengine.commonuielements.DecisionEngineLogoImage
import com.molokosoft.decisionengine.commonuielements.buttons.ActionButtonWithSecondaryText
import com.molokosoft.decisionengine.theme.DecisionBlue
import com.molokosoft.decisionengine.theme.DecisionBlueLight
import com.molokosoft.decisionengine.theme.DecisionBlueMediumLight
import com.molokosoft.decisionengine.theme.LocalAppTypography

@Composable
fun EnterOptionDialog(
    modifier: Modifier = Modifier,
    exampleOption: String,
    onOptionEntered: (name: String) -> Unit,
    onDismissRequest: () -> Unit
) {
    val typography = LocalAppTypography.current
    val logoSize = with(LocalDensity.current) { typography.titleMedium.fontSize.toDp() * 3f }
    var optionName by rememberSaveable { mutableStateOf("") }
    val name = optionName.trim()
    val submitOption: () -> Unit = {
        if (name.isNotEmpty()) onOptionEntered(name)
    }

    Dialog(onDismissRequest = onDismissRequest) {
        Surface(
            modifier = modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            color = Color.White,
            contentColor = Color.Black,
            shadowElevation = 8.dp
        ) {
            Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(DecisionBlueLight)
                        .padding(horizontal = 20.dp, vertical = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    DecisionEngineLogoImage(modifier = Modifier.size(logoSize))
                    Text(
                        text = "Add your Option",
                        style = typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier
                            .weight(1f)
                            .semantics { heading() }
                    )
                }

                Column(
                    modifier = Modifier.padding(start = 20.dp, top = 14.dp, end = 20.dp, bottom = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    OutlinedTextField(
                        value = optionName,
                        onValueChange = { optionName = it },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Option name") },
                        placeholder = { Text("e.g. $exampleOption") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                        keyboardActions = KeyboardActions(onDone = { submitOption() }),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.Black,
                            unfocusedTextColor = Color.Black,
                            focusedBorderColor = DecisionBlue,
                            unfocusedBorderColor = DecisionBlueMediumLight,
                            focusedLabelColor = DecisionBlue,
                            unfocusedLabelColor = Color.DarkGray,
                            cursorColor = DecisionBlue
                        )
                    )

                    ActionButtonWithSecondaryText(
                        actionText = "Add option",
                        onAction = submitOption,
                        secondaryText = "Cancel",
                        onSecondaryAction = onDismissRequest,
                        actionEnabled = name.isNotEmpty(),
                        secondaryTextSpacing = 10.dp,
                        modifier = Modifier.padding(vertical = 8.dp)
                    )
                }
            }
        }
    }
}
