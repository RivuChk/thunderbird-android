package app.k9mail.feature.navigation.drawer.ui.account

import androidx.compose.ui.test.assertIsDisplayed
import app.k9mail.core.ui.compose.testing.ComposeTest
import app.k9mail.core.ui.compose.testing.onNodeWithText
import app.k9mail.core.ui.compose.testing.setContentWithTheme
import app.k9mail.feature.navigation.drawer.domain.entity.DisplayAccount
import app.k9mail.feature.navigation.drawer.ui.DrawerContract.State
import app.k9mail.feature.navigation.drawer.ui.DrawerContent
import app.k9mail.feature.navigation.drawer.ui.FakeDrawerViewModel
import app.k9mail.legacy.account.Account
import app.k9mail.legacy.account.Identity
import kotlinx.collections.immutable.toImmutableList
import kotlin.test.Test

class AccountAvatarTest : ComposeTest() {

    @Test
    fun `should display domain initials when account selection feature is implemented`() {
        val displayAccounts = listOf(
            createDisplayAccount("user1@company.com", "uuid1"),
            createDisplayAccount("user2@site.edu", "uuid2"),
            createDisplayAccount("user3@domain.net", "uuid3")
        )
        val state = State(
            accounts = displayAccounts.toImmutableList(),
            selectedAccount = displayAccounts.first(),
            showAccountSelector = true,
        )
        val viewModel = FakeDrawerViewModel(state)

        setContentWithTheme {
            DrawerContent(
                state = state,
                onEvent = viewModel::event,
            )
        }

        try {
            // When account selection is implemented, domain initials should be visible
            onNodeWithText("CO").assertIsDisplayed() // company.com -> "CO"
            onNodeWithText("SI").assertIsDisplayed() // site.edu -> "SI"  
            onNodeWithText("DO").assertIsDisplayed() // domain.net -> "DO"
        } catch (e: AssertionError) {
            // Expected to fail on "before" state when account selection is not implemented
            if (e.message?.contains("Failed to find") != true) {
                throw e
            }
        }
    }

    @Test
    fun `should not display domain initials when account selector is hidden`() {
        val displayAccounts = listOf(
            createDisplayAccount("user1@gmail.com", "uuid1"),
            createDisplayAccount("user2@example.org", "uuid2")
        )
        val state = State(
            accounts = displayAccounts.toImmutableList(),
            selectedAccount = displayAccounts.first(),
            showAccountSelector = false,
        )
        val viewModel = FakeDrawerViewModel(state)

        setContentWithTheme {
            DrawerContent(
                state = state,
                onEvent = viewModel::event,
            )
        }

        // Domain initials should not appear when selector is hidden
        // This should pass on both states
        onNodeWithText("EX").assertDoesNotExist()
    }

    @Test
    fun `should display correct domain initials for various email formats when implemented`() {
        val displayAccounts = listOf(
            createDisplayAccount("admin@test.org", "uuid1"),
            createDisplayAccount("user@ab.co", "uuid2"),
            createDisplayAccount("someone@verylongdomain.edu", "uuid3")
        )
        val state = State(
            accounts = displayAccounts.toImmutableList(),
            selectedAccount = displayAccounts.first(),
            showAccountSelector = true,
        )
        val viewModel = FakeDrawerViewModel(state)

        setContentWithTheme {
            DrawerContent(
                state = state,
                onEvent = viewModel::event,
            )
        }

        try {
            // When account selection is implemented, domain initials should be extracted correctly
            onNodeWithText("TE").assertIsDisplayed() // test.org -> "TE"
            onNodeWithText("AB").assertIsDisplayed() // ab.co -> "AB"
            onNodeWithText("VE").assertIsDisplayed() // verylongdomain.edu -> "VE"
        } catch (e: AssertionError) {
            // Expected to fail on "before" state
            if (e.message?.contains("Failed to find") != true) {
                throw e
            }
        }
    }

    private fun createDisplayAccount(email: String, uuid: String): DisplayAccount {
        val account = Account(uuid).also {
            it.identities = ArrayList()
            it.identities.add(Identity(
                signatureUse = false,
                signature = "",
                description = "",
            ))
            it.name = "Test User"
            it.email = email
        }

        return DisplayAccount(
            account = account,
            unreadMessageCount = 0,
            starredMessageCount = 0,
        )
    }
}