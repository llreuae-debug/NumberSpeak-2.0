package com.example.ui

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.res.Configuration
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.calculator.CalculatorViewModel
import com.example.model.CalculationHistory
import com.example.model.Language
import com.example.util.TtsHelper

// Premium Tactile / Neumorphic Theme Colors
private val WarmCreamBackground = Color(0xFFF3EFEA)
private val DeepNavyDisplayStart = Color(0xFF1B2333)
private val DeepNavyDisplayEnd = Color(0xFF131B28)
private val CardFloatingBackground = Color(0xFFFFFFFF)

// Accent Colors
private val CoralAccentStart = Color(0xFFFF6B4A)
private val CoralAccentEnd = Color(0xFFE85734)
private val AmberOperatorStart = Color(0xFFF4A261)
private val AmberOperatorEnd = Color(0xFFE76F51)
private val ClearKeyStart = Color(0xFFE63946)
private val ClearKeyEnd = Color(0xFFC92A37)
private val SpecialKeyStart = Color(0xFF8D99AE)
private val SpecialKeyEnd = Color(0xFF6C757D)

// Key Face Gradients
private val NumberKeyStart = Color(0xFFFFFFFF)
private val NumberKeyEnd = Color(0xFFEAE4DC)

// Text Colors
private val DarkTextCharcoal = Color(0xFF2B303A)
private val SubduedLabelColor = Color(0xFF7A8392)
private val SoftShadowColor = Color(0x40BDB3A6)
private val LightHighlightColor = Color(0xF2FFFFFF)

enum class KeyType {
    NUMBER,
    OPERATOR,
    CLEAR,
    SPECIAL,
    EQUALS
}

@Composable
fun CalculatorScreen(viewModel: CalculatorViewModel) {
    val context = LocalContext.current
    val expression by viewModel.expression.collectAsState()
    val displayResult by viewModel.displayResult.collectAsState()
    val wordResult by viewModel.wordResult.collectAsState()
    val selectedLanguage by viewModel.selectedLanguage.collectAsState()
    val historyList by viewModel.historyList.collectAsState()

    var showHistoryPortrait by remember { mutableStateOf(false) }
    var isSpeaking by remember { mutableStateOf(false) }

    val ttsHelper = remember {
        TtsHelper(context).apply {
            onSpeakingStateChanged = { speaking ->
                isSpeaking = speaking
            }
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            ttsHelper.shutdown()
        }
    }

    val statusBarPadding = WindowInsets.statusBars.asPaddingValues()
    val navBarPadding = WindowInsets.navigationBars.asPaddingValues()

    val configuration = LocalConfiguration.current
    val isLandscape = configuration.orientation == Configuration.ORIENTATION_LANDSCAPE

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = WarmCreamBackground
    ) {
        if (isLandscape) {
            // Two-column design: Calculator on Left, History on Right
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(
                        top = statusBarPadding.calculateTopPadding(),
                        bottom = navBarPadding.calculateBottomPadding()
                    )
                    .padding(horizontal = 20.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                // Left Column: Calculator Interface
                Column(
                    modifier = Modifier
                        .weight(1.2f)
                        .fillMaxHeight(),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    HeaderLanguageBar(
                        selectedLanguage = selectedLanguage,
                        onLanguageSelect = { viewModel.selectLanguage(it) },
                        showHistory = false,
                        onToggleHistory = {},
                        isLandscape = true
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    CalculatorDisplayScreen(
                        expression = expression,
                        displayResult = displayResult,
                        wordResult = wordResult,
                        selectedLanguage = selectedLanguage,
                        isCompact = true,
                        isSpeaking = isSpeaking,
                        onSpeakWords = {
                            if (isSpeaking) {
                                ttsHelper.stop()
                            } else {
                                ttsHelper.speak(wordResult, selectedLanguage)
                            }
                        },
                        onCopyWords = {
                            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                            val clip = ClipData.newPlainText("Word Result", wordResult)
                            clipboard.setPrimaryClip(clip)
                            Toast.makeText(context, selectedLanguage.copyToast, Toast.LENGTH_SHORT).show()
                        }
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    CalculatorKeypad(
                        onDigit = { viewModel.onDigitClick(it) },
                        onOperator = { viewModel.onOperatorClick(it) },
                        onDecimal = { viewModel.onDecimalClick() },
                        onClear = { viewModel.onClearClick() },
                        onBackspace = { viewModel.onBackspaceClick() },
                        onNegation = { viewModel.onNegationClick() },
                        onPercent = { viewModel.onPercentClick() },
                        onEquals = { viewModel.onEqualsClick() },
                        buttonAspectRatio = 2.2f
                    )
                }

                // Right Column: Always-visible Calculation History
                HistoryPanel(
                    historyList = historyList,
                    onItemClick = { item -> viewModel.restoreHistoryItem(item) },
                    onSpeakItem = { item -> ttsHelper.speak(item.wordResult, item.language) },
                    onClearHistory = { viewModel.clearHistory() },
                    modifier = Modifier
                        .weight(0.8f)
                        .fillMaxHeight()
                )
            }
        } else {
            // Single Column Portrait Layout
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(
                        top = statusBarPadding.calculateTopPadding(),
                        bottom = navBarPadding.calculateBottomPadding()
                    )
                    .padding(horizontal = 18.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // Header Bar: App Name & Language Selector
                HeaderLanguageBar(
                    selectedLanguage = selectedLanguage,
                    onLanguageSelect = { viewModel.selectLanguage(it) },
                    showHistory = showHistoryPortrait,
                    onToggleHistory = { showHistoryPortrait = !showHistoryPortrait },
                    isLandscape = false
                )

                // Optional Collapsible History Drawer
                AnimatedVisibility(
                    visible = showHistoryPortrait,
                    enter = expandVertically() + fadeIn(),
                    exit = shrinkVertically() + fadeOut()
                ) {
                    HistoryPanel(
                        historyList = historyList,
                        onItemClick = { item ->
                            viewModel.restoreHistoryItem(item)
                            showHistoryPortrait = false
                        },
                        onSpeakItem = { item -> ttsHelper.speak(item.wordResult, item.language) },
                        onClearHistory = { viewModel.clearHistory() },
                        modifier = Modifier.heightIn(max = 210.dp)
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Display Screen Container
                CalculatorDisplayScreen(
                    expression = expression,
                    displayResult = displayResult,
                    wordResult = wordResult,
                    selectedLanguage = selectedLanguage,
                    isCompact = false,
                    isSpeaking = isSpeaking,
                    onSpeakWords = {
                        if (isSpeaking) {
                            ttsHelper.stop()
                        } else {
                            ttsHelper.speak(wordResult, selectedLanguage)
                        }
                    },
                    onCopyWords = {
                        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                        val clip = ClipData.newPlainText("Word Result", wordResult)
                        clipboard.setPrimaryClip(clip)
                        Toast.makeText(context, selectedLanguage.copyToast, Toast.LENGTH_SHORT).show()
                    }
                )

                Spacer(modifier = Modifier.height(14.dp))

                // Keypad Grid
                CalculatorKeypad(
                    onDigit = { viewModel.onDigitClick(it) },
                    onOperator = { viewModel.onOperatorClick(it) },
                    onDecimal = { viewModel.onDecimalClick() },
                    onClear = { viewModel.onClearClick() },
                    onBackspace = { viewModel.onBackspaceClick() },
                    onNegation = { viewModel.onNegationClick() },
                    onPercent = { viewModel.onPercentClick() },
                    onEquals = { viewModel.onEqualsClick() },
                    buttonAspectRatio = 1.15f
                )
            }
        }
    }
}

@Composable
private fun HeaderLanguageBar(
    selectedLanguage: Language,
    onLanguageSelect: (Language) -> Unit,
    showHistory: Boolean,
    onToggleHistory: () -> Unit,
    isLandscape: Boolean = false
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_app_logo_1786145958721),
                contentDescription = "NumberSpeak Logo",
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .shadow(4.dp, RoundedCornerShape(10.dp))
            )
            Text(
                text = "NumberSpeak",
                color = DarkTextCharcoal,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.SansSerif
            )
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Segmented Pill Language Switcher
            Row(
                modifier = Modifier
                    .shadow(
                        elevation = 3.dp,
                        shape = RoundedCornerShape(24.dp),
                        ambientColor = SoftShadowColor,
                        spotColor = SoftShadowColor
                    )
                    .clip(RoundedCornerShape(24.dp))
                    .background(Color(0xFFE8E2D8))
                    .padding(3.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Language.values().forEach { lang ->
                    val isSelected = lang == selectedLanguage
                    Box(
                        modifier = Modifier
                            .testTag("lang_${lang.code}")
                            .clip(RoundedCornerShape(20.dp))
                            .background(
                                if (isSelected) {
                                    Brush.horizontalGradient(
                                        listOf(CoralAccentStart, CoralAccentEnd)
                                    )
                                } else {
                                    Brush.linearGradient(
                                        listOf(Color.Transparent, Color.Transparent)
                                    )
                                }
                            )
                            .clickable { onLanguageSelect(lang) }
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = lang.displayName,
                            color = if (isSelected) Color.White else DarkTextCharcoal.copy(alpha = 0.7f),
                            fontSize = 12.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                        )
                    }
                }
            }

            if (!isLandscape) {
                // Soft 3D History Toggle Button
                TactileIconButton(
                    onClick = onToggleHistory,
                    isSelected = showHistory,
                    tag = "history_toggle_button"
                ) {
                    Icon(
                        imageVector = Icons.Default.History,
                        contentDescription = "Calculation History",
                        tint = if (showHistory) CoralAccentStart else DarkTextCharcoal,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun CalculatorDisplayScreen(
    expression: String,
    displayResult: String,
    wordResult: String,
    selectedLanguage: Language,
    isCompact: Boolean = false,
    isSpeaking: Boolean = false,
    onSpeakWords: () -> Unit,
    onCopyWords: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Top Deep Navy Screen Panel
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(
                    elevation = 8.dp,
                    shape = RoundedCornerShape(if (isCompact) 20.dp else 26.dp),
                    spotColor = Color(0x30000000)
                )
                .testTag("calculator_display_screen"),
            shape = RoundedCornerShape(if (isCompact) 20.dp else 26.dp),
            colors = CardDefaults.cardColors(containerColor = DeepNavyDisplayStart)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            listOf(DeepNavyDisplayStart, DeepNavyDisplayEnd)
                        )
                    )
                    .padding(if (isCompact) 14.dp else 20.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.End
                ) {
                    // Expression String
                    Text(
                        text = expression,
                        color = Color(0xFF8B9BB4),
                        fontSize = if (isCompact) 14.sp else 18.sp,
                        fontWeight = FontWeight.Medium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.End,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(if (isCompact) 2.dp else 6.dp))

                    // Main Numeric Result Display
                    Text(
                        text = displayResult,
                        color = Color.White,
                        fontSize = if (isCompact) 30.sp else 44.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.SansSerif,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.End,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }

        // Floating "In Words" Result Card
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(
                    elevation = 6.dp,
                    shape = RoundedCornerShape(if (isCompact) 18.dp else 24.dp),
                    ambientColor = SoftShadowColor,
                    spotColor = SoftShadowColor
                ),
            shape = RoundedCornerShape(if (isCompact) 18.dp else 24.dp),
            colors = CardDefaults.cardColors(containerColor = CardFloatingBackground)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(if (isCompact) 12.dp else 18.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = "In Words AI Translation",
                            tint = CoralAccentStart,
                            modifier = Modifier.size(if (isCompact) 14.dp else 16.dp)
                        )
                        Text(
                            text = "IN WORDS (${selectedLanguage.displayName.uppercase()})",
                            color = SubduedLabelColor,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.2.sp
                        )
                    }

                    // Floating Action Icons: Speak & Copy
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Speak / TTS Button
                        TactileActionButton(
                            onClick = onSpeakWords,
                            isHighlighted = isSpeaking,
                            tag = "speak_words_button",
                            isCompact = isCompact
                        ) {
                            Icon(
                                imageVector = Icons.Default.VolumeUp,
                                contentDescription = "Speak translation",
                                tint = if (isSpeaking) Color.White else DarkTextCharcoal,
                                modifier = Modifier.size(if (isCompact) 15.dp else 18.dp)
                            )
                        }

                        // Copy Button
                        TactileActionButton(
                            onClick = onCopyWords,
                            isHighlighted = false,
                            tag = "copy_words_button",
                            isCompact = isCompact
                        ) {
                            Icon(
                                imageVector = Icons.Default.ContentCopy,
                                contentDescription = "Copy text",
                                tint = DarkTextCharcoal,
                                modifier = Modifier.size(if (isCompact) 15.dp else 18.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(if (isCompact) 4.dp else 8.dp))

                val layoutDirection = if (selectedLanguage.isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr
                CompositionLocalProvider(LocalLayoutDirection provides layoutDirection) {
                    Text(
                        text = wordResult,
                        color = DarkTextCharcoal,
                        fontSize = if (isCompact) 15.sp else 19.sp,
                        fontWeight = FontWeight.SemiBold,
                        fontFamily = FontFamily.Serif,
                        lineHeight = if (isCompact) 20.sp else 26.sp,
                        textAlign = if (selectedLanguage.isRtl) TextAlign.Right else TextAlign.Left,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}

@Composable
private fun TactileActionButton(
    onClick: () -> Unit,
    isHighlighted: Boolean,
    tag: String,
    isCompact: Boolean,
    content: @Composable () -> Unit
) {
    var isPressed by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.90f else 1f,
        animationSpec = tween(durationMillis = 100),
        label = "action_button_scale"
    )

    Box(
        modifier = Modifier
            .testTag(tag)
            .scale(scale)
            .size(if (isCompact) 32.dp else 38.dp)
            .clip(RoundedCornerShape(if (isCompact) 10.dp else 12.dp))
            .background(
                if (isHighlighted) {
                    Brush.horizontalGradient(listOf(CoralAccentStart, CoralAccentEnd))
                } else {
                    Brush.verticalGradient(listOf(Color(0xFFF7F4EF), Color(0xFFE8E2D8)))
                }
            )
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        content()
    }
}

@Composable
private fun TactileIconButton(
    onClick: () -> Unit,
    isSelected: Boolean,
    tag: String,
    content: @Composable () -> Unit
) {
    var isPressed by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.90f else 1f,
        animationSpec = tween(durationMillis = 100),
        label = "icon_button_scale"
    )

    Box(
        modifier = Modifier
            .testTag(tag)
            .scale(scale)
            .size(38.dp)
            .shadow(3.dp, RoundedCornerShape(12.dp), spotColor = SoftShadowColor)
            .clip(RoundedCornerShape(12.dp))
            .background(
                if (isSelected) Color(0xFFFFE8E0) else Color(0xFFE8E2D8)
            )
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        content()
    }
}

@Composable
private fun HistoryPanel(
    historyList: List<CalculationHistory>,
    onItemClick: (CalculationHistory) -> Unit,
    onSpeakItem: (CalculationHistory) -> Unit,
    onClearHistory: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .shadow(
                elevation = 4.dp,
                shape = RoundedCornerShape(22.dp),
                ambientColor = SoftShadowColor
            ),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = CardFloatingBackground)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Recent Calculations",
                    color = DarkTextCharcoal,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
                if (historyList.isNotEmpty()) {
                    IconButton(
                        onClick = onClearHistory,
                        modifier = Modifier.size(28.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.DeleteOutline,
                            contentDescription = "Clear History",
                            tint = ClearKeyStart,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            if (historyList.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No history recorded yet.",
                        color = SubduedLabelColor,
                        fontSize = 13.sp
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(historyList, key = { it.id }) { item ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(Color(0xFFF7F4EF))
                                .clickable { onItemClick(item) }
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${item.expression} = ${item.result}",
                                    color = DarkTextCharcoal,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = item.wordResult,
                                    color = CoralAccentStart,
                                    fontSize = 12.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    fontFamily = FontFamily.Serif
                                )
                            }

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = item.language.displayName,
                                    color = SubduedLabelColor,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Medium
                                )

                                IconButton(
                                    onClick = { onSpeakItem(item) },
                                    modifier = Modifier.size(28.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.VolumeUp,
                                        contentDescription = "Speak history item",
                                        tint = DarkTextCharcoal,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CalculatorKeypad(
    onDigit: (String) -> Unit,
    onOperator: (String) -> Unit,
    onDecimal: () -> Unit,
    onClear: () -> Unit,
    onBackspace: () -> Unit,
    onNegation: () -> Unit,
    onPercent: () -> Unit,
    onEquals: () -> Unit,
    buttonAspectRatio: Float = 1.15f
) {
    val spacing = if (buttonAspectRatio > 1.5f) 8.dp else 12.dp

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(spacing)
    ) {
        // Row 1: C, ⌫, %, ÷
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(spacing)
        ) {
            NeumorphicCalcButton("C", KeyType.CLEAR, Modifier.weight(1f), tag = "calc_button_C", aspectRatio = buttonAspectRatio) { onClear() }
            NeumorphicCalcButton("⌫", KeyType.SPECIAL, Modifier.weight(1f), tag = "calc_button_backspace", aspectRatio = buttonAspectRatio) { onBackspace() }
            NeumorphicCalcButton("%", KeyType.SPECIAL, Modifier.weight(1f), tag = "calc_button_percent", aspectRatio = buttonAspectRatio) { onPercent() }
            NeumorphicCalcButton("÷", KeyType.OPERATOR, Modifier.weight(1f), tag = "calc_button_divide", aspectRatio = buttonAspectRatio) { onOperator("÷") }
        }

        // Row 2: 7, 8, 9, ×
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(spacing)
        ) {
            NeumorphicCalcButton("7", KeyType.NUMBER, Modifier.weight(1f), tag = "calc_button_7", aspectRatio = buttonAspectRatio) { onDigit("7") }
            NeumorphicCalcButton("8", KeyType.NUMBER, Modifier.weight(1f), tag = "calc_button_8", aspectRatio = buttonAspectRatio) { onDigit("8") }
            NeumorphicCalcButton("9", KeyType.NUMBER, Modifier.weight(1f), tag = "calc_button_9", aspectRatio = buttonAspectRatio) { onDigit("9") }
            NeumorphicCalcButton("×", KeyType.OPERATOR, Modifier.weight(1f), tag = "calc_button_multiply", aspectRatio = buttonAspectRatio) { onOperator("×") }
        }

        // Row 3: 4, 5, 6, −
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(spacing)
        ) {
            NeumorphicCalcButton("4", KeyType.NUMBER, Modifier.weight(1f), tag = "calc_button_4", aspectRatio = buttonAspectRatio) { onDigit("4") }
            NeumorphicCalcButton("5", KeyType.NUMBER, Modifier.weight(1f), tag = "calc_button_5", aspectRatio = buttonAspectRatio) { onDigit("5") }
            NeumorphicCalcButton("6", KeyType.NUMBER, Modifier.weight(1f), tag = "calc_button_6", aspectRatio = buttonAspectRatio) { onDigit("6") }
            NeumorphicCalcButton("−", KeyType.OPERATOR, Modifier.weight(1f), tag = "calc_button_minus", aspectRatio = buttonAspectRatio) { onOperator("−") }
        }

        // Row 4: 1, 2, 3, +
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(spacing)
        ) {
            NeumorphicCalcButton("1", KeyType.NUMBER, Modifier.weight(1f), tag = "calc_button_1", aspectRatio = buttonAspectRatio) { onDigit("1") }
            NeumorphicCalcButton("2", KeyType.NUMBER, Modifier.weight(1f), tag = "calc_button_2", aspectRatio = buttonAspectRatio) { onDigit("2") }
            NeumorphicCalcButton("3", KeyType.NUMBER, Modifier.weight(1f), tag = "calc_button_3", aspectRatio = buttonAspectRatio) { onDigit("3") }
            NeumorphicCalcButton("+", KeyType.OPERATOR, Modifier.weight(1f), tag = "calc_button_plus", aspectRatio = buttonAspectRatio) { onOperator("+") }
        }

        // Row 5: ±, 0, ., =
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(spacing)
        ) {
            NeumorphicCalcButton("±", KeyType.SPECIAL, Modifier.weight(1f), tag = "calc_button_negate", aspectRatio = buttonAspectRatio) { onNegation() }
            NeumorphicCalcButton("0", KeyType.NUMBER, Modifier.weight(1f), tag = "calc_button_0", aspectRatio = buttonAspectRatio) { onDigit("0") }
            NeumorphicCalcButton(".", KeyType.NUMBER, Modifier.weight(1f), tag = "calc_button_decimal", aspectRatio = buttonAspectRatio) { onDecimal() }
            NeumorphicCalcButton("=", KeyType.EQUALS, Modifier.weight(1f), tag = "calc_button_equals", aspectRatio = buttonAspectRatio) { onEquals() }
        }
    }
}

@Composable
private fun NeumorphicCalcButton(
    text: String,
    keyType: KeyType,
    modifier: Modifier = Modifier,
    tag: String,
    aspectRatio: Float = 1.15f,
    onClick: () -> Unit
) {
    var isPressed by remember { mutableStateOf(false) }

    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.94f else 1f,
        animationSpec = tween(durationMillis = 120),
        label = "btn_scale"
    )

    val shadowOffsetPx = if (isPressed) 1.5f else 5.0f
    val cornerRadiusDp = if (aspectRatio > 1.5f) 14.dp else 20.dp

    val (brush, textColor) = when (keyType) {
        KeyType.NUMBER -> Pair(
            Brush.verticalGradient(listOf(NumberKeyStart, NumberKeyEnd)),
            DarkTextCharcoal
        )
        KeyType.OPERATOR -> Pair(
            Brush.verticalGradient(listOf(AmberOperatorStart, AmberOperatorEnd)),
            Color.White
        )
        KeyType.EQUALS -> Pair(
            Brush.verticalGradient(listOf(CoralAccentStart, CoralAccentEnd)),
            Color.White
        )
        KeyType.CLEAR -> Pair(
            Brush.verticalGradient(listOf(ClearKeyStart, ClearKeyEnd)),
            Color.White
        )
        KeyType.SPECIAL -> Pair(
            Brush.verticalGradient(listOf(SpecialKeyStart, SpecialKeyEnd)),
            Color.White
        )
    }

    Box(
        modifier = modifier
            .testTag(tag)
            .scale(scale)
            .aspectRatio(aspectRatio)
            .drawBehind {
                val radiusPx = cornerRadiusDp.toPx()
                val offsetVal = shadowOffsetPx.dp.toPx()

                // Bottom-Right Dark Soft Shadow
                drawRoundRect(
                    color = SoftShadowColor,
                    topLeft = Offset(offsetVal, offsetVal),
                    size = size,
                    cornerRadius = CornerRadius(radiusPx)
                )

                // Top-Left Light Highlight Shadow
                drawRoundRect(
                    color = LightHighlightColor,
                    topLeft = Offset(-offsetVal * 0.8f, -offsetVal * 0.8f),
                    size = size,
                    cornerRadius = CornerRadius(radiusPx)
                )

                // Main Gradient Surface Fill
                drawRoundRect(
                    brush = brush,
                    size = size,
                    cornerRadius = CornerRadius(radiusPx)
                )

                // Top Edge Subtle Bevel Highlight
                drawRoundRect(
                    brush = Brush.verticalGradient(
                        listOf(Color.White.copy(alpha = 0.45f), Color.Transparent)
                    ),
                    size = Size(size.width, size.height * 0.35f),
                    cornerRadius = CornerRadius(radiusPx)
                )
            }
            .clip(RoundedCornerShape(cornerRadiusDp))
            .pointerInput(Unit) {
                detectTapGestures(
                    onPress = {
                        isPressed = true
                        tryAwaitRelease()
                        isPressed = false
                    },
                    onTap = { onClick() }
                )
            },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            color = textColor,
            fontSize = if (aspectRatio > 1.5f) 18.sp else 23.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.SansSerif
        )
    }
}
