package uz.ttpu.notesroom.data

import androidx.room.Entity
import androidx.room.PrimaryKey

// Cache for GitHub users (Q29)
@Entity(tableName = "user")
data class UserEntity(
    @PrimaryKey val id: Long,
    val login: String,
    val avatarUrl: String?
)
