package com.example.storagelab // keep your existing package name

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import android.os.Bundle
import android.util.Log
import androidx.appcompat.app.AppCompatActivity
import com.example.storagelab.databinding.ActivityTask5Binding

class Task5Activity : AppCompatActivity() {

    private lateinit var b: ActivityTask5Binding
    private lateinit var dbHelper: NotesDbHelper

    private fun show(msg: String) {
        b.tvOutput.append(msg + "\n")
        Log.d("LAB", msg)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        b = ActivityTask5Binding.inflate(layoutInflater)
        setContentView(b.root)

        dbHelper = NotesDbHelper(this)

        // 1. CREATE (Insert row)
        b.btnInsert.setOnClickListener {
            val title = b.etTitle.text.toString().ifBlank { "Untitled" }
            val content = b.etContent.text.toString()

            val db = dbHelper.writableDatabase
            val values = ContentValues().apply {
                put("title", title)
                put("content", content)
            }
            val newId = db.insert("notes", null, values)
            show("Inserted row ID = $newId")
            b.etTitle.text.clear()
            b.etContent.text.clear()
        }

        // 2. READ (Query all rows)
        b.btnViewAll.setOnClickListener {
            b.tvOutput.text = ""
            val db = dbHelper.readableDatabase
            db.rawQuery("SELECT * FROM notes ORDER BY id ASC", null).use { cursor ->
                if (cursor.count == 0) {
                    show("Database is empty.")
                } else {
                    while (cursor.moveToNext()) {
                        val id = cursor.getInt(0)
                        val title = cursor.getString(1)
                        val content = cursor.getString(2)
                        show("[$id] $title: $content")
                    }
                }
            }
        }

        // 3. UPDATE (Update row by ID)
        b.btnUpdate.setOnClickListener {
            val id = b.etId.text.toString()
            if (id.isBlank()) {
                show("Enter an ID to update")
                return@setOnClickListener
            }
            val db = dbHelper.writableDatabase
            val values = ContentValues().apply {
                put("title", b.etTitle.text.toString())
                put("content", b.etContent.text.toString())
            }
            val rows = db.update("notes", values, "id = ?", arrayOf(id))
            show("Updated $rows row(s) for ID = $id")
        }

        // 4. DELETE (Delete row by ID)
        b.btnDelete.setOnClickListener {
            val id = b.etId.text.toString()
            if (id.isBlank()) {
                show("Enter an ID to delete")
                return@setOnClickListener
            }
            val db = dbHelper.writableDatabase
            val rows = db.delete("notes", "id = ?", arrayOf(id))
            show("Deleted $rows row(s) for ID = $id")
        }
    }
}

class NotesDbHelper(context: Context) : SQLiteOpenHelper(context, "notes_lab.db", null, 1) {
    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE notes (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                title TEXT NOT NULL,
                content TEXT
            )
            """.trimIndent()
        )
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS notes")
        onCreate(db)
    }
}