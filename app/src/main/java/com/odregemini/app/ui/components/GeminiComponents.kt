package com.odregemini.app.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.odregemini.app.ui.theme.GeminiBlue
import com.odregemini.app.ui.theme.GeminiGradientBrush
import com.odregemini.app.ui.theme.GeminiPink
import com.odregemini.app.ui.theme.GeminiPurple

@Composable
fun GeminiSparkleIcon(
    size: Dp = 28.dp,
    spinning: Boolean = false
) {
    val transition = rememberInfiniteTransition(label = "sparkle_spin")
    val angle by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2400, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "angle"
    )

    Canvas(modifier = Modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val cx = w / 2f
        val cy = h / 2f
        val path = Path().apply {
            moveTo(cx, 0f)
            cubicTo(cx * 1.04f, cy * 0.86f, w * 0.57f, cy * 0.96f, w, cy)
            cubicTo(w * 0.57f, cy * 1.04f, cx * 1.04f, h * 0.57f, cx, h)
            cubicTo(cx * 0.96f, h * 0.57f, w * 0.43f, cy * 1.04f, 0f, cy)
            cubicTo(w * 0.43f, cy * 0.96f, cx * 0.96f, cy * 0.86f, cx, 0f)
            close()
        }
        rotate(degrees = if (spinning) angle else 0f) {
            drawPath(path = path, brush = GeminiGradientBrush)
        }
    }
}

data class PromptSuggestion(
    val title: String,
    val prompt: String,
    val icon: ImageVector,
    val tint: Color
)

@Composable
fun GeminiGreetingView(
    hasApiKey: Boolean,
    onSelectPrompt: (String) -> Unit,
    onOpenApiKeySetup: () -> Unit,
    modifier: Modifier = Modifier
) {
    val suggestions = listOf(
        PromptSuggestion(
            title = "Bantu saya menulis",
            prompt = "Buatkan email profesional untuk melamar pekerjaan sebagai Android Developer.",
            icon = Icons.Rounded.Edit,
            tint = GeminiBlue
        ),
        PromptSuggestion(
            title = "Jelaskan konsep",
            prompt = "Jelaskan cara kerja kecerdasan buatan generatif dengan bahasa sederhana.",
            icon = Icons.Rounded.Lightbulb,
            tint = GeminiPurple
        ),
        PromptSuggestion(
            title = "Bantu coding",
            prompt = "Berikan contoh kode Kotlin sederhana untuk HTTP GET menggunakan OkHttp.",
            icon = Icons.Rounded.Code,
            tint = GeminiPink
        ),
        PromptSuggestion(
            title = "Rencana perjalanan",
            prompt = "Buat itinerary liburan 3 hari di Yogyakarta yang hemat biaya.",
            icon = Icons.Rounded.Explore,
            tint = Color(0xFF4FD1C5)
        )
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Halo",
            style = TextStyle(
                brush = GeminiGradientBrush,
                fontSize = 44.sp,
                fontWeight = FontWeight.SemiBold
            )
        )
        Text(
            text = "Ada yang bisa saya bantu hari ini?",
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontSize = 26.sp,
            fontWeight = FontWeight.Normal,
            lineHeight = 32.sp
        )

        if (!hasApiKey) {
            Spacer(modifier = Modifier.height(18.dp))
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onOpenApiKeySetup),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                border = BorderStroke(1.dp, GeminiBlue.copy(alpha = 0.5f))
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = GeminiBlue)
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            "Masukkan Gemini API Key",
                            color = MaterialTheme.colorScheme.onSurface,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 14.sp
                        )
                        Text(
                            "Ketuk di sini untuk menempel API Key dari Google AI Studio",
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 12.sp
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(26.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            suggestions.forEach { item ->
                Surface(
                    modifier = Modifier
                        .width(154.dp)
                        .height(132.dp)
                        .clickable { onSelectPrompt(item.prompt) },
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = item.title,
                            color = MaterialTheme.colorScheme.onSurface,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium
                        )
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.surface),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = item.icon,
                                contentDescription = item.title,
                                tint = item.tint,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun GeminiPromptBar(
    inputText: String,
    onInputChange: (String) -> Unit,
    isStreaming: Boolean,
    hasAttachment: Boolean,
    onAttachClick: () -> Unit,
    onMicClick: () -> Unit,
    onLiveClick: () -> Unit,
    onSendOrStopClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 8.dp),
        shape = RoundedCornerShape(28.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 2.dp
    ) {
        Column(modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                IconButton(onClick = onAttachClick) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = "Tambah Foto",
                        tint = if (hasAttachment) GeminiBlue else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .padding(vertical = 8.dp, horizontal = 4.dp),
                    contentAlignment = Alignment.CenterStart
                ) {
                    if (inputText.isEmpty()) {
                        Text(
                            text = "Tanya Gemini",
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 16.sp
                        )
                    }
                    BasicTextField(
                        value = inputText,
                        onValueChange = onInputChange,
                        textStyle = TextStyle(
                            color = MaterialTheme.colorScheme.onSurface,
                            fontSize = 16.sp
                        ),
                        cursorBrush = SolidColor(GeminiBlue),
                        maxLines = 5,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                IconButton(onClick = onMicClick) {
                    Icon(
                        imageVector = Icons.Rounded.Mic,
                        contentDescription = "Input Suara",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                if (inputText.isBlank() && !hasAttachment && !isStreaming) {
                    IconButton(
                        onClick = onLiveClick,
                        modifier = Modifier
                            .padding(end = 2.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.GraphicEq,
                            contentDescription = "Gemini Live",
                            tint = GeminiBlue
                        )
                    }
                } else {
                    IconButton(
                        onClick = onSendOrStopClick,
                        modifier = Modifier
                            .padding(end = 2.dp)
                            .clip(CircleShape)
                            .background(
                                if (isStreaming) MaterialTheme.colorScheme.error.copy(alpha = 0.2f)
                                else MaterialTheme.colorScheme.primary
                            )
                    ) {
                        Icon(
                            imageVector = if (isStreaming) Icons.Rounded.Stop else Icons.AutoMirrored.Rounded.Send,
                            contentDescription = if (isStreaming) "Hentikan" else "Kirim",
                            tint = if (isStreaming) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onPrimary
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun GeminiMarkdownText(
    markdown: String,
    modifier: Modifier = Modifier
) {
    val clipboard = LocalClipboardManager.current
    val blocks = splitMarkdownBlocks(markdown)

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        blocks.forEach { block ->
            when (block) {
                is MdBlock.Code -> {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = Color(0xFF0D0F12),
                        border = BorderStroke(1.dp, Color(0xFF2B2E33)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(Color(0xFF1A1D22))
                                    .padding(horizontal = 12.dp, vertical = 6.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = block.language.ifBlank { "code" },
                                    color = Color(0xFFA8C7FA),
                                    fontSize = 11.sp,
                                    fontFamily = FontFamily.Monospace
                                )
                                Row(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .clickable { clipboard.setText(AnnotatedString(block.code)) }
                                        .padding(horizontal = 6.dp, vertical = 2.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        Icons.Rounded.ContentCopy,
                                        contentDescription = "Salin Kode",
                                        tint = Color(0xFFC4C7C5),
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Salin", color = Color(0xFFC4C7C5), fontSize = 11.sp)
                                }
                            }
                            Text(
                                text = block.code,
                                color = Color(0xFFE3E3E3),
                                fontFamily = FontFamily.Monospace,
                                fontSize = 12.5.sp,
                                lineHeight = 18.sp,
                                modifier = Modifier
                                    .horizontalScroll(rememberScrollState())
                                    .padding(12.dp)
                            )
                        }
                    }
                }
                is MdBlock.Prose -> {
                    val lines = block.text.lines()
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        lines.forEach { rawLine ->
                            val trimmed = rawLine.trimStart()
                            when {
                                trimmed.startsWith("### ") -> Text(
                                    text = parseInlineMarkdown(trimmed.removePrefix("### ")),
                                    color = MaterialTheme.colorScheme.onSurface,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                trimmed.startsWith("## ") -> Text(
                                    text = parseInlineMarkdown(trimmed.removePrefix("## ")),
                                    color = MaterialTheme.colorScheme.onSurface,
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                trimmed.startsWith("# ") -> Text(
                                    text = parseInlineMarkdown(trimmed.removePrefix("# ")),
                                    color = MaterialTheme.colorScheme.onSurface,
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                trimmed.startsWith("- ") || trimmed.startsWith("* ") -> Row {
                                    Text("•  ", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                                    Text(
                                        text = parseInlineMarkdown(trimmed.drop(2)),
                                        color = MaterialTheme.colorScheme.onSurface,
                                        fontSize = 15.sp,
                                        lineHeight = 22.sp
                                    )
                                }
                                else -> Text(
                                    text = parseInlineMarkdown(rawLine),
                                    color = MaterialTheme.colorScheme.onSurface,
                                    fontSize = 15.sp,
                                    lineHeight = 22.sp
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

private sealed interface MdBlock {
    data class Prose(val text: String) : MdBlock
    data class Code(val language: String, val code: String) : MdBlock
}

private fun splitMarkdownBlocks(raw: String): List<MdBlock> {
    val result = mutableListOf<MdBlock>()
    val regex = Regex("```([a-zA-Z0-9_+-]*)\\n([\\s\\S]*?)```")
    var lastIndex = 0
    for (match in regex.findAll(raw)) {
        if (match.range.first > lastIndex) {
            val prose = raw.substring(lastIndex, match.range.first).trim()
            if (prose.isNotEmpty()) result.add(MdBlock.Prose(prose))
        }
        val lang = match.groupValues[1]
        val code = match.groupValues[2].trimEnd()
        result.add(MdBlock.Code(lang, code))
        lastIndex = match.range.last + 1
    }
    if (lastIndex < raw.length) {
        val tail = raw.substring(lastIndex).trim()
        if (tail.isNotEmpty()) result.add(MdBlock.Prose(tail))
    }
    if (result.isEmpty() && raw.isNotBlank()) {
        result.add(MdBlock.Prose(raw))
    }
    return result
}

private fun parseInlineMarkdown(line: String): AnnotatedString {
    return buildAnnotatedString {
        var i = 0
        while (i < line.length) {
            when {
                line.startsWith("**", i) -> {
                    val end = line.indexOf("**", i + 2)
                    if (end != -1) {
                        withStyle(SpanStyle(fontWeight = FontWeight.Bold)) {
                            append(line.substring(i + 2, end))
                        }
                        i = end + 2
                    } else {
                        append(line[i])
                        i++
                    }
                }
                line.startsWith("`", i) -> {
                    val end = line.indexOf("`", i + 1)
                    if (end != -1) {
                        withStyle(
                            SpanStyle(
                                fontFamily = FontFamily.Monospace,
                                background = Color(0x334285F4)
                            )
                        ) {
                            append(line.substring(i + 1, end))
                        }
                        i = end + 1
                    } else {
                        append(line[i])
                        i++
                    }
                }
                line.startsWith("*", i) && !line.startsWith("**", i) -> {
                    val end = line.indexOf("*", i + 1)
                    if (end != -1) {
                        withStyle(SpanStyle(fontStyle = FontStyle.Italic)) {
                            append(line.substring(i + 1, end))
                        }
                        i = end + 1
                    } else {
                        append(line[i])
                        i++
                    }
                }
                else -> {
                    append(line[i])
                    i++
                }
            }
        }
    }
}
