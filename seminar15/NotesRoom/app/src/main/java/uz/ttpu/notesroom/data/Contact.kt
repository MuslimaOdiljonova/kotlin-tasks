package uz.ttpu.notesroom.data

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.PrimaryKey

data class Address(
    val street: String,
    val city: String
)

@Entity(tableName = "contact")
data class Contact(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    @Embedded val homeAddress: Address,
    // Without the prefix both addresses want columns "street" and "city"
    @Embedded(prefix = "work_") val workAddress: Address
)
