package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.remote.GoogleAppsScriptTemplate
import com.example.ui.components.LanguageSelectorRow
import com.example.ui.components.NevtaCrestBadge
import com.example.ui.components.TraditionalOrnamentalDivider
import com.example.ui.i18n.AppLanguage
import com.example.ui.i18n.LocalAppStrings

@Composable
fun OnboardingScreen(
    selectedLanguage: AppLanguage,
    onLanguageChange: (AppLanguage) -> Unit,
    onSetupComplete: (language: AppLanguage, editorName: String, familyTitle: String, pin: String, appsScriptUrl: String) -> Unit
) {
    val strings = LocalAppStrings.current
    val clipboard = LocalClipboardManager.current
    var editorName by remember { mutableStateOf("") }
    var familyTitle by remember { mutableStateOf("") }
    var pinInput by remember { mutableStateOf("") }
    var scriptUrl by remember { mutableStateOf("") }
    var showScriptCode by remember { mutableStateOf(false) }
    var codeCopied by remember { mutableStateOf(false) }

    var nameError by remember { mutableStateOf<String?>(null) }
    var pinError by remember { mutableStateOf<String?>(null) }
    var urlError by remember { mutableStateOf<String?>(null) }

    val submit = {
        val cleanName = editorName.trim()
        val cleanTitle = familyTitle.trim()
        val cleanPin = pinInput.filter { it.isDigit() }
        val cleanUrl = scriptUrl.trim()

        var valid = true
        if (cleanName.isEmpty()) {
            nameError = strings.errEnterEditorName
            valid = false
        }
        if (cleanPin.length != 4) {
            pinError = strings.errCreate4DigitPin
            valid = false
        }
        if (cleanUrl.isNotEmpty() && !cleanUrl.startsWith("https://")) {
            urlError = strings.errUrlMustStartHttpsOrEmpty
            valid = false
        }
        if (valid) {
            onSetupComplete(selectedLanguage, cleanName, cleanTitle, cleanPin, cleanUrl)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f),
                        MaterialTheme.colorScheme.background,
                        MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.35f)
                    )
                )
            )
            .systemBarsPadding()
            .imePadding(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 560.dp)
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            NevtaCrestBadge(size = 92.dp)
            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = strings.onboardingTitle,
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.primary,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(6.dp))
            TraditionalOrnamentalDivider(modifier = Modifier.widthIn(max = 220.dp))
            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = strings.onboardingSubtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(20.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Translate,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = strings.chooseLanguageTitle,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Text(
                        text = strings.chooseLanguageSubtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    LanguageSelectorRow(
                        selectedLanguage = selectedLanguage,
                        onSelectLanguage = onLanguageChange
                    )

                    HorizontalDivider(
                        modifier = Modifier.padding(vertical = 2.dp),
                        color = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
                    )

                    OutlinedTextField(
                        value = editorName,
                        onValueChange = {
                            editorName = it
                            nameError = null
                        },
                        label = { Text(strings.editorNameLabel) },
                        placeholder = { Text(strings.editorNamePlaceholder) },
                        leadingIcon = { Icon(Icons.Rounded.Person, contentDescription = null) },
                        singleLine = true,
                        isError = nameError != null,
                        supportingText = nameError?.let { msg -> { Text(msg) } },
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                        textStyle = MaterialTheme.typography.bodyLarge,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("onboarding_editor_name_input")
                    )

                    OutlinedTextField(
                        value = familyTitle,
                        onValueChange = { familyTitle = it },
                        label = { Text(strings.familyTitleOptionalLabel) },
                        placeholder = { Text(strings.familyTitlePlaceholder) },
                        leadingIcon = { Icon(Icons.Rounded.Home, contentDescription = null) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                        textStyle = MaterialTheme.typography.bodyLarge,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("onboarding_family_title_input")
                    )

                    OutlinedTextField(
                        value = pinInput,
                        onValueChange = { raw ->
                            pinInput = raw.filter { it.isDigit() }.take(4)
                            pinError = null
                        },
                        label = { Text(strings.createPinLabel) },
                        placeholder = { Text(strings.createPinPlaceholder) },
                        leadingIcon = { Icon(Icons.Rounded.Lock, contentDescription = null) },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        isError = pinError != null,
                        supportingText = pinError?.let { msg -> { Text(msg) } }
                            ?: { Text(strings.createPinHelper) },
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.NumberPassword,
                            imeAction = ImeAction.Next
                        ),
                        textStyle = MaterialTheme.typography.bodyLarge,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("onboarding_pin_input")
                    )

                    OutlinedTextField(
                        value = scriptUrl,
                        onValueChange = {
                            scriptUrl = it
                            urlError = null
                        },
                        label = { Text(strings.scriptUrlOptionalLabel) },
                        placeholder = { Text(strings.scriptUrlPlaceholder) },
                        leadingIcon = { Icon(Icons.Rounded.Link, contentDescription = null) },
                        maxLines = 2,
                        isError = urlError != null,
                        supportingText = urlError?.let { msg -> { Text(msg) } }
                            ?: { Text(strings.scriptUrlHelper) },
                        textStyle = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("onboarding_script_url_input")
                    )

                    TextButton(
                        onClick = { showScriptCode = !showScriptCode },
                        modifier = Modifier.align(Alignment.Start)
                    ) {
                        Icon(Icons.Rounded.Code, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (showScriptCode) {
                                strings.hideScriptCodeToggle
                            } else {
                                strings.showScriptCodeToggle
                            }
                        )
                    }

                    AnimatedVisibility(visible = showScriptCode) {
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            shape = MaterialTheme.shapes.small,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = strings.scriptCodeGuideShort,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                OutlinedButton(
                                    onClick = {
                                        clipboard.setText(AnnotatedString(GoogleAppsScriptTemplate.FULL_CODE))
                                        codeCopied = true
                                    },
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Icon(Icons.Rounded.ContentCopy, contentDescription = null)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(if (codeCopied) strings.codeCopiedShort else strings.copyFullCode)
                                }
                                Text(
                                    text = GoogleAppsScriptTemplate.FULL_CODE,
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 10.sp,
                                    lineHeight = 14.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    Button(
                        onClick = submit,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp)
                            .testTag("onboarding_continue_button")
                    ) {
                        Text(
                            text = strings.continueButton,
                            style = MaterialTheme.typography.labelLarge
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = null
                        )
                    }
                }
            }
        }
    }
}
