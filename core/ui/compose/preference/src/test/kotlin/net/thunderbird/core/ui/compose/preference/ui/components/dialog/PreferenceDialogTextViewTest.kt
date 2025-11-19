package net.thunderbird.core.ui.compose.preference.ui.components.dialog

import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import app.k9mail.core.ui.compose.testing.ComposeTest
import app.k9mail.core.ui.compose.testing.setContentWithTheme
import assertk.assertThat
import assertk.assertions.isEqualTo
import net.thunderbird.core.ui.compose.preference.api.PreferenceSetting
import org.junit.Test

class PreferenceDialogTextViewTest : ComposeTest() {

    @Test
    fun textInput_preservesCursorPosition_whenTypingAtEnd() = runComposeTest {
        // Given a preference dialog with initial text
        val initialText = "Initial"
        val preference = PreferenceSetting.Text(
            id = "test_key",
            title = { "Test Title" },
            value = initialText
        )

        var resultText = ""

        // When the dialog is displayed
        setContentWithTheme {
            PreferenceDialogTextView(
                preference = preference,
                onConfirmClick = { pref -> resultText = (pref as PreferenceSetting.Text).value },
                onDismissClick = {},
                onDismissRequest = {}
            )
        }

        // And we type additional text (should append at end if cursor positioned correctly)
        val additionalText = " Added"
        onNodeWithText("Test Title").assertExists() // Dialog is displayed

        // Simulate typing (this will work differently based on cursor position)
        // In "before" state: cursor position not controlled → may not append correctly
        // In "after" state: cursor at end → appends correctly
        onNodeWithText(initialText).performTextInput(additionalText)
        onNodeWithText("Accept").performClick()

        // Then result should be appended text if cursor was positioned at end
        assertThat(resultText).isEqualTo("$initialText$additionalText")
    }

    @Test
    fun textInput_handlesLineBreaksCorrectly_whenSingleLine() = runComposeTest {
        // Given a preference dialog
        val preference = PreferenceSetting.Text(
            id = "test_key",
            title = { "Test Title" },
            value = "Initial"
        )

        var resultText = ""

        // When the dialog is displayed
        setContentWithTheme {
            PreferenceDialogTextView(
                preference = preference,
                onConfirmClick = { pref -> resultText = (pref as PreferenceSetting.Text).value },
                onDismissClick = {},
                onDismissRequest = {}
            )
        }

        // And we try to input text with line breaks
        val textWithLineBreaks = "Text\nWith\rLineBreaks"

        // Find the text field and input text with line breaks
        onNodeWithText("Initial").performTextInput(textWithLineBreaks)
        onNodeWithText("Accept").performClick()

        // Then line breaks should be stripped (requires TextFieldValue implementation)
        // This will fail in "before" state because stripTextFieldValueLineBreaks is not applied
        assertThat(resultText).isEqualTo("InitialTextWithLineBreaks")
    }

}
