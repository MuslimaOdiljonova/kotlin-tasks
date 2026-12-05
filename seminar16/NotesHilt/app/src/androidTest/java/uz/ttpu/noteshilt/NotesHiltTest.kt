package uz.ttpu.noteshilt

import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import uz.ttpu.noteshilt.data.GitHubService
import uz.ttpu.noteshilt.data.NoteRepository
import javax.inject.Inject

@HiltAndroidTest
class NotesHiltTest {

    @get:Rule(order = 0)
    val hiltRule = HiltAndroidRule(this)

    @get:Rule(order = 1)
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Inject lateinit var repository: NoteRepository
    @Inject lateinit var api: GitHubService
    @Inject lateinit var server: MockWebServer

    @Before
    fun setUp() {
        hiltRule.inject()
    }

    @Test
    fun repositoryStartsEmpty() = runBlocking {
        assertEquals(0, repository.observeAll().first().size)
    }

    @Test
    fun addNoteThroughUi() {
        composeRule.onNodeWithText("New note").performTextInput("Buy milk")
        composeRule.onNodeWithText("Add").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Buy milk").assertExists()
    }

    @Test
    fun fakeServerAnswers() = runBlocking {
        server.enqueue(MockResponse().setBody("""[{"id":1,"login":"test","avatar_url":null}]"""))
        assertEquals("test", api.users(5)[0].login)
    }
}
