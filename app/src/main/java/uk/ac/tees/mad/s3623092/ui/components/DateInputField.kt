package uk.ac.tees.mad.s3623092.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import uk.ac.tees.mad.s3623092.ui.theme.TravelPackTheme
import uk.ac.tees.mad.s3623092.util.TripDateUtils

@Composable
fun DateInputField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    var textFieldValue by remember {
        mutableStateOf(
            TextFieldValue(
                text = value,
                selection = TextRange(value.length)
            )
        )
    }

    LaunchedEffect(value) {
        if (textFieldValue.text != value) {
            textFieldValue = TextFieldValue(
                text = value,
                selection = TextRange(value.length)
            )
        }
    }

    val isComplete = value.length == 10

    val hasError =
        isComplete &&
                !TripDateUtils.isValidUserDate(value)

    val supportingMessage =
        if (hasError) {
            "Enter a valid date in DD/MM/YYYY format."
        } else {
            "Format: DD/MM/YYYY"
        }

    OutlinedTextField(
        value = textFieldValue,
        onValueChange = { newValue ->
            val formattedValue =
                formatDateInput(newValue)

            textFieldValue = formattedValue

            if (formattedValue.text != value) {
                onValueChange(formattedValue.text)
            }
        },
        label = {
            Text(text = label)
        },
        placeholder = {
            Text(text = TripDateUtils.DATE_HINT)
        },
        supportingText = {
            Text(text = supportingMessage)
        },
        isError = hasError,
        enabled = enabled,
        singleLine = true,
        modifier = modifier.fillMaxWidth(),
        keyboardOptions = KeyboardOptions(
            keyboardType = KeyboardType.Number
        )
    )
}

private fun formatDateInput(
    input: TextFieldValue
): TextFieldValue {
    val inputText = input.text
    val cursorPosition = input.selection.start
        .coerceIn(0, inputText.length)

    val digitsOnly = inputText
        .filter { character ->
            character.isDigit()
        }
        .take(8)

    val alreadyFormatted =
        inputText == formatDigits(digitsOnly) &&
                inputText.length <= 10

    if (alreadyFormatted) {
        return input
    }

    val digitsBeforeCursor =
        inputText
            .take(cursorPosition)
            .count { character ->
                character.isDigit()
            }
            .coerceAtMost(digitsOnly.length)

    val formattedText =
        formatDigits(digitsOnly)

    val newCursorPosition =
        cursorPositionForDigits(
            formattedText = formattedText,
            digitCount = digitsBeforeCursor
        )

    return input.copy(
        text = formattedText,
        selection = TextRange(newCursorPosition)
    )
}

private fun formatDigits(
    digits: String
): String {
    return buildString {
        digits.forEachIndexed { index, character ->
            if (index == 2 || index == 4) {
                append("/")
            }

            append(character)
        }
    }
}

private fun cursorPositionForDigits(
    formattedText: String,
    digitCount: Int
): Int {
    if (digitCount <= 0) {
        return 0
    }

    var digitsSeen = 0

    formattedText.forEachIndexed { index, character ->
        if (character.isDigit()) {
            digitsSeen++

            if (digitsSeen == digitCount) {
                return index + 1
            }
        }
    }

    return formattedText.length
}

@Preview(
    showBackground = true,
    widthDp = 380
)
@Composable
private fun DateInputFieldPreview() {
    TravelPackTheme {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            DateInputField(
                label = "Start date",
                value = "10/12/2026",
                onValueChange = {}
            )

            DateInputField(
                label = "End date",
                value = "31/15/2026",
                onValueChange = {}
            )

            DateInputField(
                label = "New date",
                value = "",
                onValueChange = {}
            )
        }
    }
}