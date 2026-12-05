package uz.ttpu.notesroom.data

import kotlinx.coroutines.flow.Flow
import uz.ttpu.notesroom.network.GitHubService

// Offline-first: the screen reads only from Room.
class UserRepository(
    private val api: GitHubService,
    private val dao: UserDao
) {
    val users: Flow<List<UserEntity>> = dao.observeAll()

    // Returns true if the refresh worked. On an error the cache is not touched.
    suspend fun refresh(): Boolean =
        try {
            val fresh = api.users(5).map { UserEntity(it.id, it.login, it.avatarUrl) }
            dao.replaceAll(fresh)
            true
        } catch (e: Exception) {
            false
        }
}
