package com.nisrina.mahasiswaprovider

import android.content.*
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import android.net.Uri

class MahasiswaProvider : ContentProvider() {

    companion object {
        const val AUTHORITY = "com.nisrina.mahasiswaprovider"
        val CONTENT_URI: Uri = Uri.parse("content://$AUTHORITY/mahasiswa")

        private const val MAHASISWA = 1
        private const val MAHASISWA_ID = 2
        private val sUriMatcher = UriMatcher(UriMatcher.NO_MATCH).apply {
            addURI(AUTHORITY, "mahasiswa", MAHASISWA)
            addURI(AUTHORITY, "mahasiswa/#", MAHASISWA_ID)
        }
    }

    private lateinit var db: SQLiteDatabase

    override fun onCreate(): Boolean {
        val helper = DatabaseHelper(context!!)
        db = helper.writableDatabase
        return true
    }

    override fun query(uri: Uri, projection: Array<out String>?, selection: String?, selectionArgs: Array<out String>?, sortOrder: String?): Cursor? {
        val cursor: Cursor = when (sUriMatcher.match(uri)) {
            MAHASISWA -> db.query("mahasiswa", projection, selection, selectionArgs, null, null, sortOrder)
            MAHASISWA_ID -> {
                val id = uri.lastPathSegment
                db.query("mahasiswa", projection, "id=?", arrayOf(id), null, null, sortOrder)
            }
            else -> throw IllegalArgumentException("Unknown URI: $uri")
        }
        cursor.setNotificationUri(context?.contentResolver, uri)
        return cursor
    }

    override fun insert(uri: Uri, values: ContentValues?): Uri? {
        val id = db.insert("mahasiswa", null, values)
        if (id > 0) {
            context?.contentResolver?.notifyChange(uri, null)
            return ContentUris.withAppendedId(CONTENT_URI, id)
        }
        return null
    }

    override fun delete(uri: Uri, selection: String?, selectionArgs: Array<out String>?): Int {
        val count = db.delete("mahasiswa", selection, selectionArgs)
        if (count > 0) {
            context?.contentResolver?.notifyChange(uri, null)
        }
        return count
    }

    override fun update(uri: Uri, values: ContentValues?, selection: String?, selectionArgs: Array<out String>?): Int {
        val count = db.update("mahasiswa", values, selection, selectionArgs)
        if (count > 0) {
            context?.contentResolver?.notifyChange(uri, null)
        }
        return count
    }

    override fun getType(uri: Uri): String? {
        return when (sUriMatcher.match(uri)) {
            MAHASISWA -> "vnd.android.cursor.dir/$AUTHORITY.mahasiswa"
            MAHASISWA_ID -> "vnd.android.cursor.item/$AUTHORITY.mahasiswa"
            else -> null
        }
    }
}