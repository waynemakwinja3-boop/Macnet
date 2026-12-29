package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Pause
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.SkipNext
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.BitwiseOp
import com.example.data.CpuSimState
import com.example.data.CurriculumRepository
import com.example.data.LogicGateType
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.LocalMacNetColors
import kotlin.math.ln
import kotlin.math.max

@Composable
fun SystemsLabScreen(
    selectedTabIndex: Int,
    onSelectTab: (Int) -> Unit,
    cpuState: CpuSimState,
    cpuAutoRunning: Boolean,
    onStepCpu: () -> Unit,
    onToggleAutoCpu: () -> Unit,
    onResetCpu: () -> Unit,
    onAskGemini: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val tabs = listOf("CPU Sim", "Binary & Bits", "Logic Gates", "Big-O")

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 760.dp),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "INTERACTIVE HARDWARE LAB",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "Systems Lab",
                        style = MaterialTheme.typography.headlineLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "Experiment directly with instructions, bits, gates, and algorithm growth.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    tabs.forEachIndexed { idx, label ->
                        FilterChip(
                            selected = selectedTabIndex == idx,
                            onClick = { onSelectTab(idx) },
                            label = { Text(label) },
                            modifier = Modifier.testTag("systems_tab_$idx")
                        )
                    }
                }
            }

            item {
                when (selectedTabIndex) {
                    0 -> CpuSimulatorSection(
                        state = cpuState,
                        isAutoRunning = cpuAutoRunning,
                        onStep = onStepCpu,
                        onToggleAuto = onToggleAutoCpu,
                        onReset = onResetCpu,
                        onAskGemini = onAskGemini
                    )
                    1 -> BinaryBitwiseSection(onAskGemini = onAskGemini)
                    2 -> LogicGatesSection(onAskGemini = onAskGemini)
                    else -> BigOVisualizerSection(onAskGemini = onAskGemini)
                }
            }

            item { Spacer(modifier = Modifier.height(12.dp)) }
        }
    }
}

@Composable
private fun CpuSimulatorSection(
    state: CpuSimState,
    isAutoRunning: Boolean,
    onStep: () -> Unit,
    onToggleAuto: () -> Unit,
    onReset: () -> Unit,
    onAskGemini: (String) -> Unit
) {
    val extra = LocalMacNetColors.current
    val program = CurriculumRepository.cpuDemoProgram
    val stages = listOf("FETCH", "DECODE", "EXECUTE", "WRITEBACK")

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        // Pipeline Stage Strip
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, extra.borderSubtle)
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Pipeline Stage", style = MaterialTheme.typography.titleSmall)
                    Text(
                        text = "CYCLE ${state.cycleCount}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.tertiary
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    stages.forEach { st ->
                        val active = state.stage == st
                        val bg by animateColorAsState(
                            targetValue = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                            label = "stage_bg"
                        )
                        val fg by animateColorAsState(
                            targetValue = if (active) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                            label = "stage_fg"
                        )
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .background(bg)
                                .padding(vertical = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = st.take(5),
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = fg
                            )
                        }
                    }
                }
                Text(
                    text = state.lastAction,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }

        // Control Buttons
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = onStep,
                modifier = Modifier
                    .weight(1f)
                    .testTag("cpu_step_button"),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Outlined.SkipNext, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Step")
            }
            OutlinedButton(
                onClick = onToggleAuto,
                modifier = Modifier
                    .weight(1f)
                    .testTag("cpu_run_button"),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(
                    imageVector = if (isAutoRunning) Icons.Outlined.Pause else Icons.Outlined.PlayArrow,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(if (isAutoRunning) "Pause" else "Run")
            }
            OutlinedButton(
                onClick = onReset,
                modifier = Modifier.testTag("cpu_reset_button"),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Outlined.Refresh, contentDescription = "Reset CPU", modifier = Modifier.size(18.dp))
            }
        }

        // Registers & RAM Snapshot
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = extra.codeBackground,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "CPU REGISTERS & IR",
                    style = MaterialTheme.typography.labelSmall,
                    color = extra.codeKeyword
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    RegisterChip("PC", "0x${(state.pc * 4).toString(16).uppercase().padStart(2, '0')}", Modifier.weight(1f))
                    RegisterChip("IR", state.ir, Modifier.weight(2f))
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    RegisterChip("R1", state.r1.toString(), Modifier.weight(1f))
                    RegisterChip("R2", state.r2.toString(), Modifier.weight(1f))
                    RegisterChip("R3", state.r3.toString(), Modifier.weight(1f))
                    RegisterChip("R4", state.r4.toString(), Modifier.weight(1f))
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    RegisterChip("RAM[0x10]", state.memory10.toString(), Modifier.weight(1f), highlight = state.memory10 > 0)
                    RegisterChip("ZERO FLAG", if (state.zeroFlag) "1" else "0", Modifier.weight(1f))
                }
            }
        }

        // Instruction Memory Listing
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, extra.borderSubtle)
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text("Program in Memory", style = MaterialTheme.typography.titleSmall)
                program.forEachIndexed { idx, instr ->
                    val isCurrent = idx == state.pc && state.stage != "HALTED"
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (isCurrent) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f)
                        else Color.Transparent,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = instr.address,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.tertiary
                            )
                            Text(
                                text = instr.assembly,
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = if (isCurrent) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.width(105.dp)
                            )
                            Text(
                                text = instr.description,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }

        GeminiLabButton(
            text = "Explain Current CPU Step with Gemini",
            onClick = {
                onAskGemini("I'm stepping through a miniature CPU simulator. Current stage: ${state.stage}, IR: '${state.ir}', R1=${state.r1}, R2=${state.r2}, R3=${state.r3}, R4=${state.r4}, RAM[0x10]=${state.memory10}. Explain what real CPU hardware units activate during this exact step.")
            }
        )
    }
}

@Composable
private fun RegisterChip(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    highlight: Boolean = false
) {
    val extra = LocalMacNetColors.current
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(10.dp),
        color = if (highlight) extra.emeraldGlow else Color(0xFF131C2B),
        border = BorderStroke(
            1.dp,
            if (highlight) MaterialTheme.colorScheme.secondary else Color(0xFF23324B)
        )
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = Color(0xFF8FA4C2))
            Text(
                text = value,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontFamily = JetBrainsMonoFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp
                ),
                color = if (highlight) extra.codeString else extra.codeDefault,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun BinaryBitwiseSection(onAskGemini: (String) -> Unit) {
    var byteValue by remember { mutableIntStateOf(65) } // 'A'
    var operandB by remember { mutableIntStateOf(0b0010_0000) } // 32 (case toggle bit!)
    var bitwiseOp by remember { mutableStateOf(BitwiseOp.OR) }
    val extra = LocalMacNetColors.current

    val result = when (bitwiseOp) {
        BitwiseOp.AND -> byteValue and operandB
        BitwiseOp.OR -> byteValue or operandB
        BitwiseOp.XOR -> byteValue xor operandB
        BitwiseOp.SHL -> (byteValue shl 1) and 0xFF
        BitwiseOp.SHR -> (byteValue ushr 1) and 0xFF
    }
    val signedValue = if (byteValue >= 128) byteValue - 256 else byteValue
    val asciiPreview = if (byteValue in 32..126) "'${byteValue.toChar()}'" else "Non-printable"

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, extra.borderSubtle)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("Toggle 8-Bit Register A", style = MaterialTheme.typography.titleMedium)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    for (bitPos in 7 downTo 0) {
                        val mask = 1 shl bitPos
                        val isOn = (byteValue and mask) != 0
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .height(62.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { byteValue = byteValue xor mask }
                                .testTag("bit_toggle_$bitPos"),
                            color = if (isOn) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                            border = BorderStroke(1.dp, if (isOn) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline)
                        ) {
                            Column(
                                modifier = Modifier.fillMaxSize(),
                                verticalArrangement = Arrangement.Center,
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = if (isOn) "1" else "0",
                                    style = MaterialTheme.typography.titleLarge.copy(fontFamily = JetBrainsMonoFamily),
                                    color = if (isOn) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = mask.toString(),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (isOn) MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.8f) else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }

                // Multi-Base Live Readout
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    BaseReadout("DEC", "$byteValue", Modifier.weight(1f))
                    BaseReadout("HEX", "0x${byteValue.toString(16).uppercase().padStart(2, '0')}", Modifier.weight(1f))
                    BaseReadout("OCT", "0${byteValue.toString(8)}", Modifier.weight(1f))
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    BaseReadout("SIGNED", "$signedValue", Modifier.weight(1f))
                    BaseReadout("ASCII", asciiPreview, Modifier.weight(1f))
                }
            }
        }

        // Bitwise Operation Playground
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, extra.borderSubtle)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("Bitwise ALU Playground", style = MaterialTheme.typography.titleMedium)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    BitwiseOp.entries.forEach { op ->
                        FilterChip(
                            selected = bitwiseOp == op,
                            onClick = { bitwiseOp = op },
                            label = { Text(op.label) }
                        )
                    }
                }
                if (bitwiseOp != BitwiseOp.SHL && bitwiseOp != BitwiseOp.SHR) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Mask B: $operandB (0b${operandB.toString(2).padStart(8, '0')})",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Slider(
                        value = operandB.toFloat(),
                        onValueChange = { operandB = it.toInt() },
                        valueRange = 0f..255f
                    )
                }
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = extra.codeBackground
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "A  = ${byteValue.toString(2).padStart(8, '0')}  ($byteValue)",
                            style = MaterialTheme.typography.labelMedium,
                            color = extra.codeKeyword
                        )
                        if (bitwiseOp != BitwiseOp.SHL && bitwiseOp != BitwiseOp.SHR) {
                            Text(
                                text = "B  = ${operandB.toString(2).padStart(8, '0')}  ($operandB)",
                                style = MaterialTheme.typography.labelMedium,
                                color = extra.codeNumber
                            )
                        }
                        Text(
                            text = "${bitwiseOp.symbol.padEnd(2)} = ${result.toString(2).padStart(8, '0')}  ($result, 0x${result.toString(16).uppercase().padStart(2, '0')})",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = extra.codeString
                        )
                    }
                }
            }
        }

        GeminiLabButton(
            text = "Explain This Bitwise Operation",
            onClick = {
                onAskGemini("Explain bitwise $byteValue ${bitwiseOp.symbol} $operandB = $result in binary, showing why programmers use this mask trick in real systems (like ASCII case toggling, permissions, or IP subnetting).")
            }
        )
    }
}

@Composable
private fun BaseReadout(label: String, value: String, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(10.dp),
        color = MaterialTheme.colorScheme.surfaceVariant
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(
                text = value,
                style = MaterialTheme.typography.titleSmall.copy(fontFamily = JetBrainsMonoFamily),
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
private fun LogicGatesSection(onAskGemini: (String) -> Unit) {
    var selectedGate by remember { mutableStateOf(LogicGateType.XOR) }
    var inputA by remember { mutableStateOf(true) }
    var inputB by remember { mutableStateOf(false) }
    val output = selectedGate.evaluate(inputA, inputB)
    val extra = LocalMacNetColors.current
    val wireOn = MaterialTheme.colorScheme.secondary
    val wireOff = MaterialTheme.colorScheme.outline
    val gateStroke = MaterialTheme.colorScheme.primary

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            LogicGateType.entries.forEach { gate ->
                FilterChip(
                    selected = selectedGate == gate,
                    onClick = { selectedGate = gate },
                    label = { Text(gate.symbol) }
                )
            }
        }

        // Interactive Gate Schematic Canvas
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, extra.borderSubtle)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(selectedGate.symbol, style = MaterialTheme.typography.headlineSmall)
                        Text(
                            text = "Q = ${selectedGate.formula}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = if (output) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surfaceVariant
                    ) {
                        Text(
                            text = "OUT: ${if (output) "1 (HIGH)" else "0 (LOW)"}",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = if (output) MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }

                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(130.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(extra.codeBackground)
                ) {
                    val w = size.width
                    val h = size.height
                    val midY = h / 2f
                    val gateLeft = w * 0.36f
                    val gateRight = w * 0.64f
                    val topY = h * 0.34f
                    val botY = h * 0.66f

                    // Input Wires
                    if (selectedGate.isUnary) {
                        drawLine(
                            color = if (inputA) wireOn else wireOff,
                            start = Offset(w * 0.1f, midY),
                            end = Offset(gateLeft, midY),
                            strokeWidth = 6f,
                            cap = StrokeCap.Round
                        )
                    } else {
                        drawLine(
                            color = if (inputA) wireOn else wireOff,
                            start = Offset(w * 0.1f, topY),
                            end = Offset(gateLeft, topY),
                            strokeWidth = 6f,
                            cap = StrokeCap.Round
                        )
                        drawLine(
                            color = if (inputB) wireOn else wireOff,
                            start = Offset(w * 0.1f, botY),
                            end = Offset(gateLeft, botY),
                            strokeWidth = 6f,
                            cap = StrokeCap.Round
                        )
                    }

                    // Output Wire
                    drawLine(
                        color = if (output) wireOn else wireOff,
                        start = Offset(gateRight, midY),
                        end = Offset(w * 0.9f, midY),
                        strokeWidth = 6f,
                        cap = StrokeCap.Round
                    )

                    // Gate Body
                    val path = Path().apply {
                        if (selectedGate.isUnary) {
                            moveTo(gateLeft, h * 0.24f)
                            lineTo(gateRight - 14f, midY)
                            lineTo(gateLeft, h * 0.76f)
                            close()
                        } else {
                            moveTo(gateLeft, h * 0.2f)
                            lineTo(gateLeft + (gateRight - gateLeft) * 0.55f, h * 0.2f)
                            quadraticTo(gateRight + 10f, midY, gateLeft + (gateRight - gateLeft) * 0.55f, h * 0.8f)
                            lineTo(gateLeft, h * 0.8f)
                            close()
                        }
                    }
                    drawPath(path = path, color = gateStroke.copy(alpha = 0.2f))
                    drawPath(path = path, color = gateStroke, style = Stroke(width = 5f, join = StrokeJoin.Round))

                    // Inversion Bubble for NAND, NOR, NOT
                    if (selectedGate == LogicGateType.NAND || selectedGate == LogicGateType.NOR || selectedGate == LogicGateType.NOT) {
                        drawCircle(
                            color = gateStroke,
                            radius = 9f,
                            center = Offset(gateRight - 2f, midY),
                            style = Stroke(width = 4f)
                        )
                    }

                    // Node Dots
                    if (selectedGate.isUnary) {
                        drawCircle(if (inputA) wireOn else wireOff, 10f, Offset(w * 0.1f, midY))
                    } else {
                        drawCircle(if (inputA) wireOn else wireOff, 10f, Offset(w * 0.1f, topY))
                        drawCircle(if (inputB) wireOn else wireOff, 10f, Offset(w * 0.1f, botY))
                    }
                    drawCircle(if (output) wireOn else wireOff, 12f, Offset(w * 0.9f, midY))
                }

                // Input Toggle Buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = { inputA = !inputA },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("gate_input_a"),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (inputA) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.surfaceVariant,
                            contentColor = if (inputA) MaterialTheme.colorScheme.onSecondary else MaterialTheme.colorScheme.onSurface
                        ),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Input A: ${if (inputA) "1" else "0"}")
                    }
                    if (!selectedGate.isUnary) {
                        Button(
                            onClick = { inputB = !inputB },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("gate_input_b"),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (inputB) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.surfaceVariant,
                                contentColor = if (inputB) MaterialTheme.colorScheme.onSecondary else MaterialTheme.colorScheme.onSurface
                            ),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("Input B: ${if (inputB) "1" else "0"}")
                        }
                    }
                }

                Text(
                    text = selectedGate.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Truth Table
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, extra.borderSubtle)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text("Live Truth Table", style = MaterialTheme.typography.titleSmall)
                val rows = if (selectedGate.isUnary) {
                    listOf(false to false, true to false)
                } else {
                    listOf(false to false, false to true, true to false, true to true)
                }
                rows.forEach { (a, b) ->
                    val active = if (selectedGate.isUnary) a == inputA else (a == inputA && b == inputB)
                    val out = selectedGate.evaluate(a, b)
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = if (active) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f) else Color.Transparent
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("A = ${if (a) 1 else 0}", style = MaterialTheme.typography.labelMedium, textAlign = TextAlign.Start)
                            if (!selectedGate.isUnary) {
                                Text("B = ${if (b) 1 else 0}", style = MaterialTheme.typography.labelMedium)
                            }
                            Text(
                                text = "Q = ${if (out) 1 else 0}",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = if (out) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }

        GeminiLabButton(
            text = "How Do ${selectedGate.symbol} Gates Build Real CPUs?",
            onClick = {
                onAskGemini("Explain how transistors physically implement a ${selectedGate.symbol} logic gate and give one practical computer hardware or programming use case for ${selectedGate.symbol}.")
            }
        )
    }
}

@Composable
private fun BigOVisualizerSection(onAskGemini: (String) -> Unit) {
    var inputSize by remember { mutableIntStateOf(20) }
    val extra = LocalMacNetColors.current
    val cConst = MaterialTheme.colorScheme.secondary
    val cLog = MaterialTheme.colorScheme.primary
    val cLinear = Color(0xFF818CF8)
    val cNLogN = MaterialTheme.colorScheme.tertiary
    val cQuad = MaterialTheme.colorScheme.error

    val n = inputSize.toDouble()
    val logOps = max(1, (ln(n) / ln(2.0)).toInt())
    val nLogNOps = (n * (ln(n) / ln(2.0))).toInt()
    val quadOps = inputSize * inputSize

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, extra.borderSubtle)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("Asymptotic Complexity Growth", style = MaterialTheme.typography.titleMedium)
                Text(
                    text = "Input size n = $inputSize items",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                Slider(
                    value = inputSize.toFloat(),
                    onValueChange = { inputSize = it.toInt().coerceAtLeast(4) },
                    valueRange = 4f..40f
                )

                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(190.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(extra.codeBackground)
                        .padding(14.dp)
                ) {
                    val maxY = (inputSize * inputSize).toFloat().coerceAtLeast(16f)
                    val w = size.width
                    val h = size.height
                    val steps = 32

                    fun drawCurve(color: Color, fn: (Float) -> Float) {
                        val path = Path()
                        for (i in 0..steps) {
                            val t = i.toFloat() / steps
                            val xVal = 1f + t * (inputSize - 1f)
                            val yVal = fn(xVal).coerceIn(0f, maxY)
                            val px = t * w
                            val py = h - (yVal / maxY) * h
                            if (i == 0) path.moveTo(px, py) else path.lineTo(px, py)
                        }
                        drawPath(path, color = color, style = Stroke(width = 5f, cap = StrokeCap.Round))
                    }

                    // Subtle grid lines
                    for (g in 1..3) {
                        val y = h * (g / 4f)
                        drawLine(Color(0xFF1E293B), Offset(0f, y), Offset(w, y), strokeWidth = 2f)
                    }

                    drawCurve(cConst) { 8f }
                    drawCurve(cLog) { (ln(it.toDouble()) / ln(2.0)).toFloat() * 3f }
                    drawCurve(cLinear) { it }
                    drawCurve(cNLogN) { it * (ln(it.toDouble()) / ln(2.0)).toFloat() }
                    drawCurve(cQuad) { it * it }
                }

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    ComplexityRow("O(1)", "HashMap lookup", "~1 op", cConst)
                    ComplexityRow("O(log n)", "Binary search", "~$logOps ops", cLog)
                    ComplexityRow("O(n)", "Single array scan", "$inputSize ops", cLinear)
                    ComplexityRow("O(n log n)", "MergeSort / TimSort", "~$nLogNOps ops", cNLogN)
                    ComplexityRow("O(n²)", "Nested pair loops", "$quadOps ops", cQuad)
                }
            }
        }

        GeminiLabButton(
            text = "Ask Gemini for Big-O Practice Tips",
            onClick = {
                onAskGemini("Give me a crisp mental model for estimating Big-O time and space complexity of loops and recursive functions, with 3 quick code examples.")
            }
        )
    }
}

@Composable
private fun ComplexityRow(label: String, example: String, ops: String, color: Color) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Box(
                modifier = Modifier
                    .size(10.dp)
                    .clip(RoundedCornerShape(3.dp))
                    .background(color)
            )
            Text(label, style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = color)
            Text(example, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Text(ops, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurface)
    }
}

@Composable
private fun GeminiLabButton(text: String, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("lab_ask_gemini_button")
    ) {
        Icon(Icons.Outlined.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
        Spacer(modifier = Modifier.width(8.dp))
        Text(text)
    }
}
