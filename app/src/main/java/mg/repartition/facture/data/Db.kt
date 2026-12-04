package mg.repartition.facture.data

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Delete
import androidx.room.Entity
import androidx.room.Index
import androidx.room.Insert
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

/** Une facture. isDraft = true : facture en cours ; false : archive de l'historique. */
@Entity(tableName = "bills")
data class BillEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val month: String,
    /** Montants stockés en texte pour conserver la précision exacte (BigDecimal). */
    val total: String,
    val fixedFee: String,
    val createdAt: Long,
    val isDraft: Boolean
)

@Entity(tableName = "persons", indices = [Index("billId")])
data class PersonEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val billId: Long,
    val name: String,
    val devices: Int
)

data class BillData(val bill: BillEntity, val persons: List<PersonEntity>)

@Dao
abstract class AppDao {
    @Query("SELECT * FROM bills WHERE isDraft = 1 LIMIT 1")
    abstract fun observeDraft(): Flow<BillEntity?>

    @Query("SELECT * FROM bills WHERE isDraft = 1 LIMIT 1")
    abstract suspend fun getDraft(): BillEntity?

    @Query("SELECT * FROM bills WHERE id = :id")
    abstract fun observeBill(id: Long): Flow<BillEntity?>

    @Query("SELECT * FROM bills WHERE id = :id")
    abstract suspend fun getBill(id: Long): BillEntity?

    @Query("SELECT * FROM bills WHERE isDraft = 0 ORDER BY createdAt DESC")
    abstract fun observeHistory(): Flow<List<BillEntity>>

    @Query("SELECT * FROM persons WHERE billId = :billId ORDER BY id")
    abstract fun observePersons(billId: Long): Flow<List<PersonEntity>>

    @Query("SELECT * FROM persons WHERE billId = :billId ORDER BY id")
    abstract suspend fun getPersons(billId: Long): List<PersonEntity>

    @Insert
    abstract suspend fun insertBill(bill: BillEntity): Long

    @Update
    abstract suspend fun updateBill(bill: BillEntity)

    @Insert
    abstract suspend fun insertPerson(person: PersonEntity): Long

    @Insert
    abstract suspend fun insertPersons(persons: List<PersonEntity>)

    @Update
    abstract suspend fun updatePerson(person: PersonEntity)

    @Delete
    abstract suspend fun deletePerson(person: PersonEntity)

    @Query("DELETE FROM persons WHERE billId = :billId")
    abstract suspend fun deletePersonsOf(billId: Long)

    @Query("DELETE FROM bills WHERE id = :id")
    abstract suspend fun deleteBill(id: Long)

    @Transaction
    open suspend fun deleteBillFully(id: Long) {
        deletePersonsOf(id)
        deleteBill(id)
    }

    /** Copie indépendante de la facture en cours vers l'historique. */
    @Transaction
    open suspend fun snapshot(draft: BillEntity, persons: List<PersonEntity>) {
        val newId = insertBill(
            draft.copy(id = 0, isDraft = false, createdAt = System.currentTimeMillis())
        )
        insertPersons(persons.map { it.copy(id = 0, billId = newId) })
    }
}

@Database(entities = [BillEntity::class, PersonEntity::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun dao(): AppDao

    companion object {
        @Volatile
        private var instance: AppDatabase? = null

        fun get(context: Context): AppDatabase = instance ?: synchronized(this) {
            instance ?: Room.databaseBuilder(
                context.applicationContext,
                AppDatabase::class.java,
                "facture.db"
            ).build().also { instance = it }
        }
    }
}
