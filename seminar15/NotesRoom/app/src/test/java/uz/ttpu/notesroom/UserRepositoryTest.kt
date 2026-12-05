package uz.ttpu.notesroom

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import uz.ttpu.notesroom.data.UserDao
import uz.ttpu.notesroom.data.UserEntity
import uz.ttpu.notesroom.data.UserRepository
import uz.ttpu.notesroom.network.GitHubService

class FakeUserDao : UserDao {
    val table = MutableStateFlow<List<UserEntity>>(emptyList())
    override fun observeAll() = table
    override suspend fun insertAll(users: List<UserEntity>) { table.value = table.value + users }
    override suspend fun clear() { table.value = emptyList() }
}

class UserRepositoryTest {

    private lateinit var server: MockWebServer
    private lateinit var api: GitHubService
    private val dao = FakeUserDao()

    @Before
    fun setUp() {
        server = MockWebServer()
        server.start()
        api = Retrofit.Builder()
            .baseUrl(server.url("/"))
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(GitHubService::class.java)
    }

    @After
    fun tearDown() {
        server.shutdown()
    }

    private val json = """[{"id":1,"login":"mojombo","avatar_url":"a1"},{"id":2,"login":"defunkt","avatar_url":"a2"}]"""

    @Test
    fun firstLaunchFetchesAndStores() = runTest {
        server.enqueue(MockResponse().setBody(json))
        assertTrue(UserRepository(api, dao).refresh())
        assertEquals(listOf("mojombo", "defunkt"), dao.table.value.map { it.login })
    }

    @Test
    fun serverDownShowsCache() = runTest {
        server.enqueue(MockResponse().setBody(json))
        UserRepository(api, dao).refresh()
        server.shutdown()

        // Second launch, server is down
        val repo = UserRepository(api, dao)
        assertFalse(repo.refresh())
        assertEquals(2, repo.users.first().size)
    }

    @Test
    fun error404KeepsCache() = runTest {
        server.enqueue(MockResponse().setBody(json))
        server.enqueue(MockResponse().setResponseCode(404))
        val repo = UserRepository(api, dao)
        repo.refresh()
        assertFalse(repo.refresh())
        assertEquals(2, dao.table.value.size)
    }
}
