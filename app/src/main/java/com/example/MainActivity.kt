package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {
      MyApplicationTheme {
        CalculatorApp()
      }
    }
  }
}

enum class KeypadMode(val displayName: String) {
  STANDARD("Standard"),
  SCIENTIFIC("Scientific"),
  INCOME("App Income")
}

@Composable
fun KeypadModeSwitcher(
  activeMode: KeypadMode,
  onModeChange: (KeypadMode) -> Unit,
  theme: CalcTheme
) {
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .clip(RoundedCornerShape(18.dp))
      .background(theme.background.copy(alpha = 0.5f))
      .padding(4.dp)
      .testTag("keypad_mode_switcher"),
    horizontalArrangement = Arrangement.spacedBy(4.dp)
  ) {
    KeypadMode.values().forEach { mode ->
      val isSelected = activeMode == mode
      val tabBgColor by animateColorAsState(
        targetValue = if (isSelected) theme.accentTint else Color.Transparent,
        label = "tab_bg"
      )
      val tabTextColor by animateColorAsState(
        targetValue = if (isSelected) theme.btnEqualText else theme.displayText.copy(alpha = 0.7f),
        label = "tab_text"
      )

      Box(
        modifier = Modifier
          .weight(1f)
          .clip(RoundedCornerShape(14.dp))
          .background(tabBgColor)
          .clickable { onModeChange(mode) }
          .padding(vertical = 10.dp)
          .testTag("tab_${mode.name.lowercase()}"),
        contentAlignment = Alignment.Center
      ) {
        Text(
          text = mode.displayName,
          color = tabTextColor,
          fontSize = 11.sp,
          fontWeight = FontWeight.Bold,
          letterSpacing = 0.5.sp
        )
      }
    }
  }
}

@Composable
fun IncomeEstimatorView(
  theme: CalcTheme,
  modifier: Modifier = Modifier,
  onExportValue: (String) -> Unit
) {
  var paidDownloads by remember { mutableStateOf(10f) }
  var downloadPrice by remember { mutableStateOf(1.99f) }
  var adImpressions by remember { mutableStateOf(5000f) }
  var ecpm by remember { mutableStateOf(2.50f) }

  val playStoreFeeRate = 0.15f // 15% Google Play tax
  val netDownloadIncome = paidDownloads * downloadPrice * (1f - playStoreFeeRate)
  val adIncome = (adImpressions / 1000f) * ecpm
  val totalEarnings = netDownloadIncome + adIncome
  val finalEarningsStr = String.format("%.2f", totalEarnings)
  
  val targetGoal = 20.00
  val isGoalMet = totalEarnings >= targetGoal
  val progress = (totalEarnings / targetGoal).toFloat().coerceIn(0f, 1f)

  Column(
    modifier = modifier
      .fillMaxWidth()
      .fillMaxHeight(),
    verticalArrangement = Arrangement.spacedBy(10.dp)
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically
    ) {
      Text(
        text = "MONETIZATION ESTIMATOR",
        fontSize = 10.sp,
        fontWeight = FontWeight.Bold,
        color = theme.accentTint,
        letterSpacing = 1.sp
      )
      Box(
        modifier = Modifier
          .clip(CircleShape)
          .background((if (isGoalMet) Color(0xFF10B981) else theme.accentTint).copy(alpha = 0.12f))
          .padding(horizontal = 8.dp, vertical = 2.dp)
      ) {
        Text(
          text = if (isGoalMet) "TARGET REACHED" else "TARGET: $20.00 USD",
          color = if (isGoalMet) Color(0xFF10B981) else theme.accentTint,
          fontSize = 8.sp,
          fontWeight = FontWeight.Bold
        )
      }
    }

    // Two side-by-side Bento cards
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .weight(1.3f),
      horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
      // Card 1: Progress Tracker
      Box(
        modifier = Modifier
          .weight(1f)
          .fillMaxHeight()
          .clip(RoundedCornerShape(20.dp))
          .background(theme.btnActionBg.copy(alpha = 0.5f))
          .padding(10.dp)
      ) {
        Column(
          modifier = Modifier.fillMaxSize(),
          verticalArrangement = Arrangement.SpaceBetween
        ) {
          Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
              text = "PROFIT SUMMARY",
              fontSize = 8.sp,
              fontWeight = FontWeight.Bold,
              color = theme.displayText.copy(alpha = 0.5f)
            )
            Text(
              text = String.format("$%.2f", totalEarnings),
              fontSize = 20.sp,
              fontWeight = FontWeight.Black,
              color = theme.displayText
            )
          }

          Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Canvas(
              modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
            ) {
              drawRoundRect(
                color = theme.displayText.copy(alpha = 0.08f),
                size = this.size,
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(3.dp.toPx())
              )
              drawRoundRect(
                color = if (isGoalMet) Color(0xFF10B981) else theme.accentTint,
                size = this.size.copy(width = this.size.width * progress),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(3.dp.toPx())
              )
            }
            Text(
              text = if (isGoalMet) "🎉 $20 USD achieved!" else String.format("%.0f%% to $20 USD goal", progress * 100f),
              fontSize = 8.sp,
              fontWeight = FontWeight.Bold,
              color = if (isGoalMet) Color(0xFF10B981) else theme.displayText.copy(alpha = 0.6f)
            )
          }
        }
      }

      // Card 2: Configuration Variables Slider Container
      Box(
        modifier = Modifier
          .weight(1.1f)
          .fillMaxHeight()
          .clip(RoundedCornerShape(20.dp))
          .background(theme.background.copy(alpha = 0.45f))
          .padding(10.dp)
      ) {
        Column(
          modifier = Modifier.fillMaxSize(),
          verticalArrangement = Arrangement.SpaceBetween
        ) {
          // Input 1: Downloads Price
          Column {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween
            ) {
              Text(
                text = "Downloads",
                fontSize = 8.sp,
                fontWeight = FontWeight.Bold,
                color = theme.displayText.copy(alpha = 0.6f)
              )
              Text(
                text = "${paidDownloads.toInt()} @ $${downloadPrice}",
                fontSize = 8.sp,
                fontWeight = FontWeight.Bold,
                color = theme.accentTint
              )
            }
            Slider(
              value = paidDownloads,
              onValueChange = { paidDownloads = it },
              valueRange = 0f..50f,
              steps = 49,
              colors = SliderDefaults.colors(
                thumbColor = theme.accentTint,
                activeTrackColor = theme.accentTint,
                inactiveTrackColor = theme.displayText.copy(alpha = 0.06f)
              ),
              modifier = Modifier.height(20.dp)
            )
          }

          // Input 2: Ad Impressions
          Column {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween
            ) {
              Text(
                text = "Ad Views",
                fontSize = 8.sp,
                fontWeight = FontWeight.Bold,
                color = theme.displayText.copy(alpha = 0.6f)
              )
              Text(
                text = "${adImpressions.toInt()} @ $${ecpm}",
                fontSize = 8.sp,
                fontWeight = FontWeight.Bold,
                color = theme.accentTint
              )
            }
            Slider(
              value = adImpressions,
              onValueChange = { adImpressions = it },
              valueRange = 0f..20000f,
              steps = 20,
              colors = SliderDefaults.colors(
                thumbColor = theme.accentTint,
                activeTrackColor = theme.accentTint,
                inactiveTrackColor = theme.displayText.copy(alpha = 0.06f)
              ),
              modifier = Modifier.height(20.dp)
            )
          }
        }
      }
    }

    // Preset Segment Chips Row
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .weight(1f),
      horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
      val presets = listOf(
        Triple("Goal $20 Plan", 12f, 1.99f),
        Triple("Hybrid 50/50", 6f, 1.99f),
        Triple("Pure Ads", 0f, 0f)
      )

      presets.forEach { preset ->
        Box(
          modifier = Modifier
            .weight(1f)
            .fillMaxHeight()
            .clip(RoundedCornerShape(14.dp))
            .background(theme.background.copy(alpha = 0.6f))
            .clickable {
              paidDownloads = preset.second
              downloadPrice = preset.third
              if (preset.first == "Pure Ads") {
                adImpressions = 10000f
                ecpm = 2.00f
              } else if (preset.first == "Hybrid 50/50") {
                adImpressions = 4000f
                ecpm = 2.50f
              } else {
                adImpressions = 0f
              }
            }
            .padding(6.dp),
          contentAlignment = Alignment.Center
        ) {
          Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
              text = preset.first,
              fontSize = 8.sp,
              fontWeight = FontWeight.Bold,
              color = theme.accentTint,
              textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
              text = when (preset.first) {
                "Pure Ads" -> "10k Views"
                "Hybrid 50/50" -> "6 Dl + 4k Ads"
                else -> "12 Downloads"
              },
              fontSize = 7.sp,
              color = theme.displayText.copy(alpha = 0.6f),
              textAlign = TextAlign.Center
            )
          }
        }
      }
    }

    // Action button to pipe earnings back into calculator
    Button(
      onClick = {
        onExportValue(finalEarningsStr)
      },
      colors = ButtonDefaults.buttonColors(containerColor = theme.accentTint),
      shape = RoundedCornerShape(16.dp),
      modifier = Modifier
        .fillMaxWidth()
        .height(42.dp)
        .testTag("btn_export_earnings")
    ) {
      Text(
        text = "Use $$finalEarningsStr USD in Calculator",
        color = theme.btnEqualText,
        fontSize = 11.sp,
        fontWeight = FontWeight.Bold
      )
    }
  }
}

@Composable
fun CalculatorApp(viewModel: CalculatorViewModel = viewModel()) {
  val state by viewModel.uiState.collectAsState()
  
  when (val activeState = state) {
    is CalculatorUiState.Active -> {
      val theme = viewModel.themes[activeState.currentThemeIndex]
      val backgroundGradientColor by animateColorAsState(theme.background, label = "bg")
      val displayBgColor by animateColorAsState(theme.displayBg, label = "displayBg")

      var keypadMode by remember { mutableStateOf(if (activeState.isScientificOpen) KeypadMode.SCIENTIFIC else KeypadMode.STANDARD) }

      // Keep modes synchronized when user triggers changes via scientific grid buttons
      LaunchedEffect(activeState.isScientificOpen) {
        if (activeState.isScientificOpen) {
          keypadMode = KeypadMode.SCIENTIFIC
        } else if (keypadMode == KeypadMode.SCIENTIFIC) {
          keypadMode = KeypadMode.STANDARD
        }
      }

      val onModeChange = { mode: KeypadMode ->
        keypadMode = mode
        when (mode) {
          KeypadMode.STANDARD -> {
            if (activeState.isScientificOpen) {
              viewModel.onAction(CalculatorAction.ToggleScientific)
            }
          }
          KeypadMode.SCIENTIFIC -> {
            if (!activeState.isScientificOpen) {
              viewModel.onAction(CalculatorAction.ToggleScientific)
            }
          }
          KeypadMode.INCOME -> {
            if (activeState.isScientificOpen) {
              viewModel.onAction(CalculatorAction.ToggleScientific)
            }
          }
        }
      }
      
      Scaffold(
        modifier = Modifier
          .fillMaxSize()
          .testTag("calculator_main_scaffold"),
        contentWindowInsets = WindowInsets.safeDrawing
      ) { innerPadding ->
        Box(
          modifier = Modifier
            .fillMaxSize()
            .padding(innerPadding)
            .drawBehind {
              // Create a beautiful atmospheric ambient glow behind the calculator
              drawRect(
                brush = Brush.verticalGradient(
                  colors = listOf(
                    backgroundGradientColor,
                    backgroundGradientColor.copy(alpha = 0.85f),
                    backgroundGradientColor.copy(alpha = 0.95f)
                  )
                )
              )
              // Draw ambient warm/neon circles in the background
              drawCircle(
                color = theme.accentTint.copy(alpha = 0.12f),
                radius = size.width * 0.6f,
                center = Offset(size.width * 0.8f, size.height * 0.15f)
              )
              drawCircle(
                color = theme.btnActionBg.copy(alpha = 0.08f),
                radius = size.width * 0.5f,
                center = Offset(size.width * 0.1f, size.height * 0.75f)
              )
            }
        ) {
          Column(
            modifier = Modifier.fillMaxSize()
          ) {
            Column(
              modifier = Modifier
                .fillMaxWidth()
                .padding(start = 20.dp, end = 20.dp, top = 16.dp)
            ) {
              // Header actions: Branding, Deg/Rad switch, Theme cycle, History toggle
              HeaderBar(
                isDeg = activeState.isDeg,
                themeName = theme.name,
                accentColor = theme.accentTint,
                textColor = theme.displayText,
                onToggleDegRad = { viewModel.onAction(CalculatorAction.ToggleDegRad) },
                onCycleTheme = { viewModel.onAction(CalculatorAction.CycleTheme) },
                onToggleHistory = { viewModel.onAction(CalculatorAction.ToggleHistory) }
              )

              Spacer(modifier = Modifier.height(16.dp))

              // Display Pane (Equation & result)
              DisplayPane(
                equation = activeState.equation,
                result = activeState.result,
                livePreview = activeState.livePreview,
                bgColor = displayBgColor,
                textColor = theme.displayText,
                previewColor = theme.displayPreviewText,
                accentColor = theme.accentTint
              )
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Lower panel containing scientific panel and keypad enclosed in a beautiful Bento sheet surface
            Box(
              modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
            ) {
              Surface(
                modifier = Modifier.fillMaxSize(),
                shape = RoundedCornerShape(topStart = 42.dp, topEnd = 42.dp),
                color = theme.displayBg,
                tonalElevation = 8.dp,
                shadowElevation = 12.dp
              ) {
                Column(
                  modifier = Modifier
                    .fillMaxSize()
                    .padding(start = 20.dp, end = 20.dp, top = 20.dp, bottom = 12.dp),
                  verticalArrangement = Arrangement.Bottom
                ) {
                  // Keypad mode switcher inside the bento lower sheet
                  KeypadModeSwitcher(
                    activeMode = keypadMode,
                    onModeChange = onModeChange,
                    theme = theme
                  )

                  Spacer(modifier = Modifier.height(14.dp))

                  if (keypadMode == KeypadMode.INCOME) {
                    IncomeEstimatorView(
                      theme = theme,
                      modifier = Modifier.weight(1f),
                      onExportValue = { finalVal ->
                        viewModel.onAction(CalculatorAction.Clear)
                        finalVal.forEach { char ->
                          viewModel.onAction(CalculatorAction.Digit(char.toString()))
                        }
                      }
                    )
                  } else {
                    // Inline Scientific keyboard (expanded section) wrapped in a Box to use BoxScope's AnimatedVisibility
                    Box(modifier = Modifier.fillMaxWidth()) {
                      androidx.compose.animation.AnimatedVisibility(
                        visible = activeState.isScientificOpen,
                        enter = fadeIn() + slideInVertically(animationSpec = spring(stiffness = 500f)) { -it / 2 },
                        exit = fadeOut() + slideOutVertically(animationSpec = spring(stiffness = 500f)) { -it / 2 }
                      ) {
                        ScientificKeysGrid(
                          theme = theme,
                          onKeyTap = { action -> viewModel.onAction(action) }
                        )
                      }
                    }

                    if (activeState.isScientificOpen) {
                      Spacer(modifier = Modifier.height(12.dp))
                    }

                    // Standard Core Keypad
                    StandardKeypad(
                      theme = theme,
                      isScientificOpen = activeState.isScientificOpen,
                      modifier = Modifier.weight(1f),
                      onKeyTap = { action -> viewModel.onAction(action) }
                    )
                  }

                  // Center aesthetic handle line at the bottom
                  Spacer(modifier = Modifier.height(14.dp))
                  Box(
                    modifier = Modifier
                      .align(Alignment.CenterHorizontally)
                      .width(48.dp)
                      .height(5.dp)
                      .clip(CircleShape)
                      .background(theme.displayText.copy(alpha = 0.12f))
                  )
                }
              }

              // Overlapping History Panel sliding overlay
              androidx.compose.animation.AnimatedVisibility(
                visible = activeState.isHistoryOpen,
                enter = fadeIn() + slideInVertically { it },
                exit = fadeOut() + slideOutVertically { it },
                modifier = Modifier.fillMaxSize()
              ) {
                HistoryPanel(
                  theme = theme,
                  historyItems = activeState.historyList,
                  onClose = { viewModel.onAction(CalculatorAction.ToggleHistory) },
                  onClear = { viewModel.onAction(CalculatorAction.ClearHistory) },
                  onSelectExpression = { item -> viewModel.onAction(CalculatorAction.SelectHistoryExpression(item)) },
                  onSelectResult = { item -> viewModel.onAction(CalculatorAction.SelectHistoryResult(item)) }
                )
              }
            }
          }
        }
      }
    }
  }
}

@Composable
fun HeaderBar(
  isDeg: Boolean,
  themeName: String,
  accentColor: Color,
  textColor: Color,
  onToggleDegRad: () -> Unit,
  onCycleTheme: () -> Unit,
  onToggleHistory: () -> Unit
) {
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .padding(vertical = 4.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.SpaceBetween
  ) {
    // Branding
    Column {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
      ) {
        Text(
          text = "CALC 2026",
          color = textColor,
          fontSize = 18.sp,
          fontWeight = FontWeight.Black,
          style = MaterialTheme.typography.titleLarge,
          letterSpacing = 1.sp
        )
        Box(
          modifier = Modifier
            .clip(CircleShape)
            .background(accentColor.copy(alpha = 0.1f))
            .padding(horizontal = 8.dp, vertical = 2.dp),
          contentAlignment = Alignment.Center
        ) {
          Text(
            text = "SCIENTIFIC 2.6",
            color = accentColor,
            fontSize = 9.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.5.sp
          )
        }
      }
      Text(
        text = themeName,
        color = textColor.copy(alpha = 0.5f),
        fontSize = 10.sp,
        fontWeight = FontWeight.Medium
      )
    }

    // Controls
    Row(
      horizontalArrangement = Arrangement.spacedBy(8.dp),
      verticalAlignment = Alignment.CenterVertically
    ) {
      // Deg/Rad Switch Button
      Box(
        modifier = Modifier
          .clip(RoundedCornerShape(12.dp))
          .background(accentColor.copy(alpha = 0.12f))
          .clickable { onToggleDegRad() }
          .padding(horizontal = 12.dp, vertical = 6.dp)
          .testTag("btn_degrad"),
        contentAlignment = Alignment.Center
      ) {
        Text(
          text = if (isDeg) "DEG" else "RAD",
          color = accentColor,
          fontSize = 12.sp,
          fontWeight = FontWeight.Bold
        )
      }

      // Theme Cycle Button with Custom Canvas Icon
      IconButton(
        onClick = onCycleTheme,
        modifier = Modifier
          .clip(CircleShape)
          .background(textColor.copy(alpha = 0.06f))
          .size(36.dp)
          .testTag("btn_theme")
      ) {
        PaletteGlowIcon(tint = textColor)
      }

      // History Button with Custom Canvas Icon
      IconButton(
        onClick = onToggleHistory,
        modifier = Modifier
          .clip(CircleShape)
          .background(textColor.copy(alpha = 0.06f))
          .size(36.dp)
          .testTag("btn_history")
      ) {
        HistoryTapeIcon(tint = textColor)
      }
    }
  }
}

// Custom paint brush palette Canvas Icon for 2026 vibe and 0 unresolved libraries
@Composable
fun PaletteGlowIcon(tint: Color) {
  Canvas(modifier = Modifier.size(18.dp)) {
    val r = size.minDimension / 2f
    drawCircle(
      color = tint.copy(alpha = 0.85f),
      radius = r,
      center = center,
      style = androidx.compose.ui.graphics.drawscope.Stroke(width = 1.5.dp.toPx())
    )
    // Draw 3 primary design highlights
    drawCircle(color = Color(0xFFFF5252), radius = 2.dp.toPx(), center = Offset(center.x - 3.dp.toPx(), center.y - 3.dp.toPx()))
    drawCircle(color = Color(0xFF40C4FF), radius = 2.dp.toPx(), center = Offset(center.x + 3.dp.toPx(), center.y - 2.dp.toPx()))
    drawCircle(color = Color(0xFFE040FB), radius = 2.dp.toPx(), center = Offset(center.x, center.y + 3.dp.toPx()))
  }
}

// Custom clock tape Canvas Icon for 0 unresolved libraries
@Composable
fun HistoryTapeIcon(tint: Color) {
  Canvas(modifier = Modifier.size(18.dp)) {
    val r = size.minDimension / 2f
    drawCircle(
      color = tint,
      radius = r,
      center = center,
      style = androidx.compose.ui.graphics.drawscope.Stroke(width = 1.8.dp.toPx())
    )
    // Clock hands
    drawLine(
      color = tint,
      start = center,
      end = Offset(center.x, center.y - 4.5.dp.toPx()),
      strokeWidth = 1.8.dp.toPx()
    )
    drawLine(
      color = tint,
      start = center,
      end = Offset(center.x + 3.5.dp.toPx(), center.y + 1.dp.toPx()),
      strokeWidth = 1.8.dp.toPx()
    )
  }
}

// Custom clean Arrow Back Canvas Icon representing 2026 aesthetic and zero dependencies
@Composable
fun BackArrowVectorIcon(tint: Color) {
  Canvas(modifier = Modifier.size(16.dp)) {
    val w = size.width
    val h = size.height
    drawLine(
      color = tint,
      start = Offset(w * 0.15f, h * 0.5f),
      end = Offset(w * 0.85f, h * 0.5f),
      strokeWidth = 2.dp.toPx()
    )
    drawLine(
      color = tint,
      start = Offset(w * 0.15f, h * 0.5f),
      end = Offset(w * 0.45f, h * 0.2f),
      strokeWidth = 2.dp.toPx()
    )
    drawLine(
      color = tint,
      start = Offset(w * 0.15f, h * 0.5f),
      end = Offset(w * 0.45f, h * 0.8f),
      strokeWidth = 2.dp.toPx()
    )
  }
}

@Composable
fun DisplayPane(
  equation: String,
  result: String,
  livePreview: String,
  bgColor: Color,
  textColor: Color,
  previewColor: Color,
  accentColor: Color
) {
  Box(
    modifier = Modifier
      .fillMaxWidth()
      .height(180.dp)
      .clip(RoundedCornerShape(24.dp))
      .background(bgColor)
      .padding(20.dp)
      .testTag("calculator_display")
  ) {
    Column(
      modifier = Modifier
        .fillMaxSize()
        .align(Alignment.BottomEnd),
      verticalArrangement = Arrangement.SpaceBetween,
      horizontalAlignment = Alignment.End
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Box(
          modifier = Modifier
            .size(width = 24.dp, height = 4.dp)
            .clip(CircleShape)
            .background(accentColor.copy(alpha = 0.5f))
        )
        if (equation.isEmpty() && result.isEmpty()) {
          Text(
            text = "Ready to count",
            color = textColor.copy(alpha = 0.3f),
            fontSize = 11.sp,
            fontFamily = FontFamily.Monospace
          )
        }
      }

      Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.End
      ) {
        val displayExpr = if (equation.isEmpty()) "0" else equation
        val exprFontSize = when {
          displayExpr.length < 12 -> 36.sp
          displayExpr.length < 20 -> 28.sp
          displayExpr.length < 32 -> 22.sp
          else -> 16.sp
        }

        Text(
          text = displayExpr,
          color = if (equation.isEmpty()) textColor.copy(alpha = 0.35f) else textColor,
          fontSize = exprFontSize,
          fontWeight = FontWeight.SemiBold,
          fontFamily = FontFamily.Monospace,
          textAlign = TextAlign.End,
          maxLines = 2,
          overflow = TextOverflow.Ellipsis,
          modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(8.dp))

        val ansText = if (result.isNotEmpty()) result else livePreview
        val ansColor = if (result.isNotEmpty()) accentColor else previewColor.copy(alpha = 0.65f)
        val ansSize = if (result.isNotEmpty()) 42.sp else 20.sp
        val ansWeight = if (result.isNotEmpty()) FontWeight.Bold else FontWeight.Normal

        if (ansText.isNotEmpty()) {
          Text(
            text = ansText,
            color = ansColor,
            fontSize = ansSize,
            fontWeight = ansWeight,
            fontFamily = FontFamily.Monospace,
            textAlign = TextAlign.End,
            maxLines = 1,
            modifier = Modifier
              .fillMaxWidth()
              .testTag("display_result")
          )
        }
      }
    }
  }
}

@Composable
fun ScientificKeysGrid(
  theme: CalcTheme,
  onKeyTap: (CalculatorAction) -> Unit
) {
  val scientificKeys = listOf(
    "sin" to CalculatorAction.Function("sin"),
    "cos" to CalculatorAction.Function("cos"),
    "tan" to CalculatorAction.Function("tan"),
    "asin" to CalculatorAction.Function("asin"),
    "acos" to CalculatorAction.Function("acos"),
    "atan" to CalculatorAction.Function("atan"),
    "ln" to CalculatorAction.Function("ln"),
    "log" to CalculatorAction.Function("log"),
    "√" to CalculatorAction.Function("sqrt"),
    "^" to CalculatorAction.Power,
    "π" to CalculatorAction.ConstantPi,
    "e" to CalculatorAction.ConstantE,
    "!" to CalculatorAction.Factorial,
    "%" to CalculatorAction.Percentage
  )

  Column(
    modifier = Modifier
      .fillMaxWidth()
      .clip(RoundedCornerShape(24.dp))
      .background(theme.btnActionBg.copy(alpha = 0.4f))
      .padding(10.dp)
  ) {
    Text(
      text = "SCIENTIFIC FUNCTIONS",
      fontSize = 9.sp,
      fontWeight = FontWeight.Bold,
      color = theme.accentTint,
      letterSpacing = 1.sp,
      modifier = Modifier.padding(bottom = 6.dp, start = 4.dp)
    )
    
    LazyVerticalGrid(
      columns = GridCells.Fixed(5),
      horizontalArrangement = Arrangement.spacedBy(6.dp),
      verticalArrangement = Arrangement.spacedBy(6.dp),
      modifier = Modifier.height(115.dp)
    ) {
      items(scientificKeys) { (label, action) ->
        Box(
          modifier = Modifier
            .fillMaxWidth()
            .height(34.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(theme.btnOperatorBg.copy(alpha = 0.85f))
            .clickable { onKeyTap(action) }
            .testTag("btn_${label.replace("√", "sqrt")}"),
          contentAlignment = Alignment.Center
        ) {
          Text(
            text = label,
            color = theme.btnOperatorText,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.Monospace
          )
        }
      }
    }
  }
}

@Composable
fun StandardKeypad(
  theme: CalcTheme,
  isScientificOpen: Boolean,
  modifier: Modifier = Modifier,
  onKeyTap: (CalculatorAction) -> Unit
) {
  Column(
    modifier = modifier.fillMaxWidth(),
    verticalArrangement = Arrangement.spacedBy(10.dp)
  ) {
    // Row 1: Clear, Open, Close, Divide
    Row(
      modifier = Modifier.weight(1f),
      horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
      ButtonKey("C", theme.btnActionBg, theme.btnActionText, Modifier.weight(1f), "btn_clear") { onKeyTap(CalculatorAction.Clear) }
      ButtonKey("(", theme.btnActionBg, theme.btnActionText, Modifier.weight(1f), "btn_paren_open") { onKeyTap(CalculatorAction.ParenthesisOpen) }
      ButtonKey(")", theme.btnActionBg, theme.btnActionText, Modifier.weight(1f), "btn_paren_close") { onKeyTap(CalculatorAction.ParenthesisClose) }
      ButtonKey("÷", theme.btnOperatorBg, theme.btnOperatorText, Modifier.weight(1f), "btn_divide") { onKeyTap(CalculatorAction.Operator("÷")) }
    }

    // Row 2: 7, 8, 9, Multiply
    Row(
      modifier = Modifier.weight(1f),
      horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
      ButtonKey("7", theme.btnNumberBg, theme.btnNumberText, Modifier.weight(1f), "btn_7") { onKeyTap(CalculatorAction.Digit("7")) }
      ButtonKey("8", theme.btnNumberBg, theme.btnNumberText, Modifier.weight(1f), "btn_8") { onKeyTap(CalculatorAction.Digit("8")) }
      ButtonKey("9", theme.btnNumberBg, theme.btnNumberText, Modifier.weight(1f), "btn_9") { onKeyTap(CalculatorAction.Digit("9")) }
      ButtonKey("×", theme.btnOperatorBg, theme.btnOperatorText, Modifier.weight(1f), "btn_multiply") { onKeyTap(CalculatorAction.Operator("×")) }
    }

    // Row 3: 4, 5, 6, Subtract
    Row(
      modifier = Modifier.weight(1f),
      horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
      ButtonKey("4", theme.btnNumberBg, theme.btnNumberText, Modifier.weight(1f), "btn_4") { onKeyTap(CalculatorAction.Digit("4")) }
      ButtonKey("5", theme.btnNumberBg, theme.btnNumberText, Modifier.weight(1f), "btn_5") { onKeyTap(CalculatorAction.Digit("5")) }
      ButtonKey("6", theme.btnNumberBg, theme.btnNumberText, Modifier.weight(1f), "btn_6") { onKeyTap(CalculatorAction.Digit("6")) }
      ButtonKey("–", theme.btnOperatorBg, theme.btnOperatorText, Modifier.weight(1f), "btn_minus") { onKeyTap(CalculatorAction.Operator("-")) }
    }

    // Row 4: 1, 2, 3, Add
    Row(
      modifier = Modifier.weight(1f),
      horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
      ButtonKey("1", theme.btnNumberBg, theme.btnNumberText, Modifier.weight(1f), "btn_1") { onKeyTap(CalculatorAction.Digit("1")) }
      ButtonKey("2", theme.btnNumberBg, theme.btnNumberText, Modifier.weight(1f), "btn_2") { onKeyTap(CalculatorAction.Digit("2")) }
      ButtonKey("3", theme.btnNumberBg, theme.btnNumberText, Modifier.weight(1f), "btn_3") { onKeyTap(CalculatorAction.Digit("3")) }
      ButtonKey("+", theme.btnOperatorBg, theme.btnOperatorText, Modifier.weight(1f), "btn_plus") { onKeyTap(CalculatorAction.Operator("+")) }
    }

    // Row 5: Toggle-Scientific, 0, ., Equals
    Row(
      modifier = Modifier.weight(1f),
      horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
      Box(
        modifier = Modifier
          .weight(1.2f)
          .fillMaxHeight()
          .clip(RoundedCornerShape(28.dp))
          .background(if (isScientificOpen) theme.accentTint else theme.btnActionBg)
          .clickable { onKeyTap(CalculatorAction.ToggleScientific) }
          .testTag("btn_scientific"),
        contentAlignment = Alignment.Center
      ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
          Text(
            text = "f(x)",
            color = if (isScientificOpen) theme.btnEqualText else theme.accentTint,
            fontSize = 15.sp,
            fontWeight = FontWeight.Black
          )
          Text(
            text = if (isScientificOpen) "CLOSE" else "SCI",
            color = (if (isScientificOpen) theme.btnEqualText else theme.btnActionText).copy(alpha = 0.7f),
            fontSize = 8.sp,
            fontWeight = FontWeight.Bold
          )
        }
      }

      ButtonKey("0", theme.btnNumberBg, theme.btnNumberText, Modifier.weight(0.9f), "btn_0") { onKeyTap(CalculatorAction.Digit("0")) }
      
      // Smart Backspace Delete
      Box(
        modifier = Modifier
          .weight(0.9f)
          .fillMaxHeight()
          .clip(RoundedCornerShape(28.dp))
          .background(theme.btnActionBg)
          .clickable { onKeyTap(CalculatorAction.Delete) }
          .testTag("btn_delete"),
        contentAlignment = Alignment.Center
      ) {
        Icon(
          imageVector = Icons.Default.Delete,
          contentDescription = "Backspace Delete",
          tint = theme.btnActionText,
          modifier = Modifier.size(20.dp)
        )
      }

      ButtonKey("=", theme.btnEqualBg, theme.btnEqualText, Modifier.weight(1f), "btn_equal") { onKeyTap(CalculatorAction.Calculate) }
    }
  }
}

@Composable
fun ButtonKey(
  text: String,
  backgroundColor: Color,
  textColor: Color,
  modifier: Modifier = Modifier,
  testTagId: String,
  onClick: () -> Unit
) {
  Box(
    modifier = modifier
      .fillMaxHeight()
      .clip(RoundedCornerShape(28.dp))
      .background(backgroundColor)
      .clickable { onClick() }
      .testTag(testTagId),
    contentAlignment = Alignment.Center
  ) {
    Text(
      text = text,
      color = textColor,
      fontSize = 22.sp,
      fontWeight = FontWeight.Bold,
      fontFamily = FontFamily.Monospace,
      textAlign = TextAlign.Center
    )
  }
}

@Composable
fun HistoryPanel(
  theme: CalcTheme,
  historyItems: List<HistoryItem>,
  onClose: () -> Unit,
  onClear: () -> Unit,
  onSelectExpression: (HistoryItem) -> Unit,
  onSelectResult: (HistoryItem) -> Unit
) {
  Box(
    modifier = Modifier
      .fillMaxSize()
      .clip(RoundedCornerShape(24.dp))
      .background(theme.background)
      .padding(16.dp)
      .testTag("history_panel")
  ) {
    Column(
      modifier = Modifier.fillMaxSize()
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          IconButton(
            onClick = onClose,
            modifier = Modifier
              .size(36.dp)
              .clip(CircleShape)
              .background(theme.displayText.copy(alpha = 0.08f))
              .testTag("btn_close_history")
          ) {
            BackArrowVectorIcon(tint = theme.displayText)
          }
          Text(
            text = "CALCULATION TAPE",
            color = theme.displayText,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.sp
          )
        }

        if (historyItems.isNotEmpty()) {
          TextButton(
            onClick = onClear,
            colors = ButtonDefaults.textButtonColors(contentColor = theme.accentTint),
            modifier = Modifier.testTag("btn_clear_history")
          ) {
            Text(
              text = "Clear All",
              fontSize = 12.sp,
              fontWeight = FontWeight.Bold
            )
          }
        }
      }

      HorizontalDivider(
        color = theme.displayText.copy(alpha = 0.08f),
        modifier = Modifier.padding(vertical = 12.dp)
      )

      if (historyItems.isEmpty()) {
        Box(
          modifier = Modifier
            .weight(1f)
            .fillMaxWidth(),
          contentAlignment = Alignment.Center
        ) {
          Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
          ) {
            HistoryTapeIcon(tint = theme.displayText.copy(alpha = 0.35f))
            Text(
              text = "No calculations recorded yet.",
              color = theme.displayText.copy(alpha = 0.35f),
              fontSize = 13.sp,
              fontWeight = FontWeight.Medium,
              textAlign = TextAlign.Center
            )
          }
        }
      } else {
        LazyColumn(
          modifier = Modifier.weight(1f),
          verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
          items(historyItems, key = { it.id }) { item ->
            Card(
              colors = CardDefaults.cardColors(
                containerColor = theme.displayBg.copy(alpha = 0.5f)
              ),
              shape = RoundedCornerShape(14.dp),
              modifier = Modifier
                .fillMaxWidth()
                .testTag("history_item_${item.id}")
            ) {
              Column(
                modifier = Modifier
                  .fillMaxWidth()
                  .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
              ) {
                Text(
                  text = item.expression,
                  color = theme.displayText.copy(alpha = 0.65f),
                  fontSize = 14.sp,
                  fontFamily = FontFamily.Monospace,
                  textAlign = TextAlign.End,
                  modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onSelectExpression(item) }
                    .padding(vertical = 2.dp)
                )
                Text(
                  text = "= ${item.result}",
                  color = theme.accentTint,
                  fontSize = 18.sp,
                  fontWeight = FontWeight.Bold,
                  fontFamily = FontFamily.Monospace,
                  textAlign = TextAlign.End,
                  modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onSelectResult(item) }
                    .padding(vertical = 2.dp)
                )
                HorizontalDivider(
                  color = theme.displayText.copy(alpha = 0.05f),
                  modifier = Modifier.padding(top = 4.dp)
                )
                Text(
                  text = "Tap Expression to reuse • Tap Result to use value",
                  color = theme.displayText.copy(alpha = 0.3f),
                  fontSize = 8.sp,
                  fontWeight = FontWeight.Bold,
                  textAlign = TextAlign.Center,
                  modifier = Modifier.fillMaxWidth()
                )
              }
            }
          }
        }
      }
    }
  }
}
