package com.example.storagelab // keep your existing package name

import android.content.Context
import android.os.Bundle
import android.util.Log
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.room.*
import com.example.storagelab.databinding.ActivityTask6Binding
import kotlinx.coroutines.launch

// 1. Entity (Table)
@Entity(tableName = "todo_items")
data class TodoItem(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val task: String,
    val createdAt: Long = System.currentTimeMillis()
)

// 2. DAO (Data Access Object)
@Dao
interface TodoDao {
    @Insert
    suspend fun insert(item: TodoItem)

    @Query("SELECT * FROM todo_items ORDER BY id ASC")
    suspend fun getAll(): List<TodoItem>

    @Query("DELETE FROM todo_items")
    suspend fun deleteAll()
}

// 3. Database
@Database(entities = [TodoItem::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun todoDao(): TodoDao

    companion object {
        @Volatile private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "room_lab.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}

// 4. Activity
class Task6Activity : AppCompatActivity() {

    private lateinit var b: ActivityTask6Binding

    private fun show(msg: String) {
        b.tvOutput.append(msg + "\n")
        Log.d("LAB", msg)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        b = ActivityTask6Binding.inflate(layoutInflater)
        setContentView(b.root)

        val dao = AppDatabase.getInstance(this).todoDao()

        b.btnAddRoom.setOnClickListener {
            val text = b.etTaskName.text.toString().ifBlank { "Sample Task" }
            lifecycleScope.launch {
                dao.insert(TodoItem(task = text))
                show("Inserted into Room: $text")
                b.etTaskName.text.clear()
            }
        }

        b.btnLoadRoom.setOnClickListener {
            lifecycleScope.launch {
                b.tvOutput.text = ""
                val items = dao.getAll()
                if (items.isEmpty()) {
                    show("Room database is empty.")
                } else {
                    items.forEach { show("[${it.id}] ${it.task}") }
                }
            }
        }

        b.btnClearRoom.setOnClickListener {
            lifecycleScope.launch {
                dao.deleteAll()
                show("Deleted all rows from Room.")
            }
        }
    }
}