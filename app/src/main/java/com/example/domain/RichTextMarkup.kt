package com.example.domain

import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextDecoration

enum class FormatAction(val marker: String) {
    BOLD("**"),
    ITALIC("*"),
    UNDERLINE("__")
}

/**
 * Lightweight inline markup engine supporting **bold**, *italic*, and __underline__.
 * Renders natively to Compose AnnotatedString and strips cleanly to plain text for CSV exports.
 */
object RichTextMarkup {

    fun wrapSelection(value: TextFieldValue, action: FormatAction): TextFieldValue {
        val text = value.text
        val start = value.selection.min.coerceIn(0, text.length)
        val end = value.selection.max.coerceIn(0, text.length)
        val marker = action.marker

        if (start == end) {
            val inserted = "$marker$marker"
            val updated = text.substring(0, start) + inserted + text.substring(end)
            val cursor = start + marker.length
            return TextFieldValue(text = updated, selection = TextRange(cursor))
        }

        val selected = text.substring(start, end)
        // Toggle off if already wrapped
        if (selected.startsWith(marker) && selected.endsWith(marker) && selected.length >= marker.length * 2) {
            val unwrapped = selected.removePrefix(marker).removeSuffix(marker)
            val updated = text.substring(0, start) + unwrapped + text.substring(end)
            return TextFieldValue(text = updated, selection = TextRange(start, start + unwrapped.length))
        }

        val wrapped = "$marker$selected$marker"
        val updated = text.substring(0, start) + wrapped + text.substring(end)
        return TextFieldValue(text = updated, selection = TextRange(start, start + wrapped.length))
    }

    fun toAnnotatedString(markup: String): AnnotatedString {
        if (markup.isEmpty()) return AnnotatedString("")
        return buildAnnotatedString {
            var i = 0
            while (i < markup.length) {
                when {
                    markup.startsWith("**", i) -> {
                        val end = markup.indexOf("**", i + 2)
                        if (end > i + 2) {
                            val startIdx = length
                            append(markup.substring(i + 2, end))
                            addStyle(SpanStyle(fontWeight = FontWeight.Bold), startIdx, length)
                            i = end + 2
                        } else {
                            append("**")
                            i += 2
                        }
                    }
                    markup.startsWith("__", i) -> {
                        val end = markup.indexOf("__", i + 2)
                        if (end > i + 2) {
                            val startIdx = length
                            append(markup.substring(i + 2, end))
                            addStyle(SpanStyle(textDecoration = TextDecoration.Underline), startIdx, length)
                            i = end + 2
                        } else {
                            append("__")
                            i += 2
                        }
                    }
                    markup[i] == '*' -> {
                        val end = markup.indexOf('*', i + 1)
                        if (end > i + 1) {
                            val startIdx = length
                            append(markup.substring(i + 1, end))
                            addStyle(SpanStyle(fontStyle = FontStyle.Italic), startIdx, length)
                            i = end + 1
                        } else {
                            append('*')
                            i += 1
                        }
                    }
                    else -> {
                        append(markup[i])
                        i++
                    }
                }
            }
        }
    }

    fun toPlainText(markup: String): String {
        return markup
            .replace("**", "")
            .replace("__", "")
            .replace(Regex("(?<!\\*)\\*(?!\\*)"), "")
            .trim()
    }
}
