package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.remote.GoogleAppsScriptTemplate
import com.example.ui.i18n.LocalAppStrings
import kotlinx.coroutines.delay

@Composable
fun AdminScriptConfigScreen(
    currentUrl: String,
    savedPin: String,
    onSaveConfig: (newPin: String?, newUrl: String) -> Unit,
    onClearUrl: () -> Unit,
    onCodeCopied: () -> Unit,
    onClose: () -> Unit
) {
    BackHandler { onClose() }

    val strings = LocalAppStrings.current
    val clipboard = LocalClipboardManager.current
    // First-time setup (no URL or no PIN set yet): bypass red warning & countdown completely
    val isFirstTimeSetup = remember { currentUrl.isBlank() || savedPin.isBlank() }

    var secondsRemaining by remember { mutableIntStateOf(if (isFirstTimeSetup) 0 else 5) }
    var pinInput by remember { mutableStateOf("") }
    var pinUnlocked by remember { mutableStateOf(isFirstTimeSetup) }

    var newPinInput by remember { mutableStateOf("") }
    var urlInput by remember(currentUrl) { mutableStateOf(currentUrl) }
    var formError by remember { mutableStateOf<String?>(null) }

    if (!isFirstTimeSetup && !pinUnlocked) {
        LaunchedEffect(Unit) {
            while (secondsRemaining > 0) {
                delay(1000L)
                secondsRemaining--
            }
        }
    }

    val backgroundBrush = if (pinUnlocked) {
        Brush.verticalGradient(
            colors = listOf(
                MaterialTheme.colorScheme.background,
                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
            )
        )
    } else {
        Brush.verticalGradient(
            colors = listOf(
                Color(0xFF7F0000),
                Color(0xFFB71C1C),
                Color(0xFF6A0000)
            )
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(backgroundBrush)
            .systemBarsPadding()
            .imePadding()
            .testTag(if (pinUnlocked) "admin_script_editor_screen" else "admin_red_warning_screen")
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            val topContentColor = if (pinUnlocked) MaterialTheme.colorScheme.onBackground else Color.White

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 600.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onClose,
                    modifier = Modifier.testTag("admin_close_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = strings.backLabel,
                        tint = topContentColor
                    )
                }
                Text(
                    text = strings.backLabel,
                    color = topContentColor,
                    style = MaterialTheme.typography.titleMedium
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 600.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                if (!pinUnlocked) {
                    // Red Warning + 5s Timer + User's PIN Gate
                    Surface(
                        shape = CircleShape,
                        color = Color.White.copy(alpha = 0.16f),
                        modifier = Modifier.size(84.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.Warning,
                                contentDescription = strings.warningContentDesc,
                                tint = Color(0xFFFFD54F),
                                modifier = Modifier.size(46.dp)
                            )
                        }
                    }

                    Text(
                        text = strings.sensitiveSettingTitle,
                        style = MaterialTheme.typography.headlineLarge,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )

                    Text(
                        text = strings.sensitiveSettingDesc,
                        style = MaterialTheme.typography.bodyLarge,
                        color = Color.White.copy(alpha = 0.92f),
                        textAlign = TextAlign.Center
                    )

                    if (secondsRemaining > 0) {
                        Card(
                            colors = CardDefaults.cardColors(
                                containerColor = Color.Black.copy(alpha = 0.28f)
                            ),
                            shape = RoundedCornerShape(18.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = "$secondsRemaining",
                                    fontSize = 48.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFFFFD54F),
                                    modifier = Modifier.testTag("admin_countdown_text")
                                )
                                Text(
                                    text = strings.waitSecondsText(secondsRemaining),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = Color.White,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    } else {
                        Card(
                            colors = CardDefaults.cardColors(
                                containerColor = Color.Black.copy(alpha = 0.28f)
                            ),
                            shape = RoundedCornerShape(18.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(20.dp),
                                verticalArrangement = Arrangement.spacedBy(14.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                OutlinedTextField(
                                    value = pinInput,
                                    onValueChange = { input ->
                                        pinInput = input.filter { it.isDigit() }.take(4)
                                    },
                                    label = { Text(strings.pinLabel, color = Color.White.copy(alpha = 0.85f)) },
                                    placeholder = { Text(strings.pinPlaceholder, color = Color.White.copy(alpha = 0.5f)) },
                                    leadingIcon = {
                                        Icon(
                                            imageVector = Icons.Rounded.Lock,
                                            contentDescription = null,
                                            tint = Color(0xFFFFD54F)
                                        )
                                    },
                                    singleLine = true,
                                    visualTransformation = PasswordVisualTransformation(),
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedTextColor = Color.White,
                                        unfocusedTextColor = Color.White,
                                        focusedBorderColor = Color(0xFFFFD54F),
                                        unfocusedBorderColor = Color.White.copy(alpha = 0.6f),
                                        cursorColor = Color(0xFFFFD54F)
                                    ),
                                    textStyle = MaterialTheme.typography.headlineMedium,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("admin_pin_input")
                                )

                                if (pinInput.length == 4 && pinInput != savedPin) {
                                    Text(
                                        text = strings.wrongPinError,
                                        color = Color(0xFFFFCDD2),
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                }

                                AnimatedVisibility(visible = pinInput == savedPin) {
                                    Button(
                                        onClick = { pinUnlocked = true },
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = Color(0xFFFFD54F),
                                            contentColor = Color(0xFF4E0000)
                                        ),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(54.dp)
                                            .testTag("admin_pin_continue_button")
                                    ) {
                                        Text(
                                            text = strings.continueAction,
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }
                    }
                } else {
                    // Unlocked Link Editor + PIN Setup/Change + Full Google Apps Script Code
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Link,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(30.dp)
                        )
                        Text(
                            text = if (isFirstTimeSetup) {
                                strings.googleSheetsSetupTitle
                            } else {
                                strings.changeScriptLinkTitle
                            },
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        shape = RoundedCornerShape(18.dp),
                        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            if (savedPin.isBlank()) {
                                OutlinedTextField(
                                    value = newPinInput,
                                    onValueChange = { raw ->
                                        newPinInput = raw.filter { it.isDigit() }.take(4)
                                        formError = null
                                    },
                                    label = { Text(strings.createPinLabel) },
                                    placeholder = { Text(strings.createPinPlaceholder) },
                                    leadingIcon = { Icon(Icons.Rounded.Lock, contentDescription = null) },
                                    singleLine = true,
                                    visualTransformation = PasswordVisualTransformation(),
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("admin_create_pin_input")
                                )
                            } else {
                                OutlinedTextField(
                                    value = newPinInput,
                                    onValueChange = { raw ->
                                        newPinInput = raw.filter { it.isDigit() }.take(4)
                                        formError = null
                                    },
                                    label = { Text(strings.changePinOptionalLabel) },
                                    placeholder = { Text(strings.changePinOptionalPlaceholder) },
                                    leadingIcon = { Icon(Icons.Rounded.Lock, contentDescription = null) },
                                    singleLine = true,
                                    visualTransformation = PasswordVisualTransformation(),
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("admin_change_pin_input")
                                )
                            }

                            OutlinedTextField(
                                value = urlInput,
                                onValueChange = {
                                    urlInput = it
                                    formError = null
                                },
                                label = { Text(strings.scriptUrlLabel) },
                                placeholder = { Text(strings.scriptUrlPlaceholder) },
                                maxLines = 4,
                                textStyle = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("admin_script_url_input")
                            )

                            if (!formError.isNullOrBlank()) {
                                Text(
                                    text = formError.orEmpty(),
                                    color = MaterialTheme.colorScheme.error,
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }

                            Button(
                                onClick = {
                                    val trimmedUrl = urlInput.trim()
                                    val cleanNewPin = newPinInput.filter { it.isDigit() }
                                    when {
                                        savedPin.isBlank() && cleanNewPin.length != 4 -> {
                                            formError = strings.errCreate4DigitPin
                                        }
                                        cleanNewPin.isNotEmpty() && cleanNewPin.length != 4 -> {
                                            formError = strings.errPinExact4Digits
                                        }
                                        !trimmedUrl.startsWith("https://") -> {
                                            formError = strings.errUrlMustStartHttps
                                        }
                                        else -> {
                                            onSaveConfig(
                                                cleanNewPin.ifEmpty { null },
                                                trimmedUrl
                                            )
                                        }
                                    }
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(52.dp)
                                    .testTag("admin_save_url_button")
                            ) {
                                Icon(Icons.Rounded.Save, contentDescription = null)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(strings.saveLinkButton, style = MaterialTheme.typography.labelLarge)
                            }

                            if (currentUrl.isNotBlank()) {
                                OutlinedButton(
                                    onClick = onClearUrl,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                        .testTag("admin_clear_url_button")
                                ) {
                                    Icon(Icons.Rounded.DeleteOutline, contentDescription = null)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(strings.removeLinkButton)
                                }
                            }

                            TextButton(
                                onClick = onClose,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(strings.cancelButton)
                            }
                        }
                    }

                    // Full Google Sheets Apps Script Code right below the link editor
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surface
                        ),
                        shape = RoundedCornerShape(18.dp),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Code,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = strings.appsScriptCodeSectionTitle,
                                    style = MaterialTheme.typography.titleLarge,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }

                            Text(
                                text = strings.appsScriptStepsText,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            Button(
                                onClick = {
                                    clipboard.setText(AnnotatedString(GoogleAppsScriptTemplate.FULL_CODE))
                                    onCodeCopied()
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("admin_copy_script_code_button")
                            ) {
                                Icon(Icons.Rounded.ContentCopy, contentDescription = null)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(strings.copyFullCode, style = MaterialTheme.typography.labelLarge)
                            }

                            Surface(
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = GoogleAppsScriptTemplate.FULL_CODE,
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 11.sp,
                                    lineHeight = 16.sp,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier
                                        .horizontalScroll(rememberScrollState())
                                        .padding(12.dp)
                                        .testTag("admin_script_code_text")
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
