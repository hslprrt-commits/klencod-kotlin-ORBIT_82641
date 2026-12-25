package com.orbit.app.data

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import java.security.SecureRandom
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

 data class User(val id: Long, val username: String, val email: String, val bio: String)
 data class Post(val id: Long, val username: String, val body: String, val createdAt: Long)
 data class Community(val name: String, val description: String, val members: String)

class OrbitDatabase(context: Context) : SQLiteOpenHelper(context, "orbit_core.db", null, 1) {
    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL("CREATE TABLE users(id INTEGER PRIMARY KEY AUTOINCREMENT, username TEXT NOT NULL UNIQUE, email TEXT NOT NULL UNIQUE, salt BLOB NOT NULL, password_hash BLOB NOT NULL, bio TEXT NOT NULL DEFAULT '')")
        db.execSQL("CREATE TABLE posts(id INTEGER PRIMARY KEY AUTOINCREMENT, user_id INTEGER NOT NULL, body TEXT NOT NULL, created_at INTEGER NOT NULL, FOREIGN KEY(user_id) REFERENCES users(id))")
        db.execSQL("CREATE TABLE communities(id INTEGER PRIMARY KEY AUTOINCREMENT, name TEXT NOT NULL UNIQUE, description TEXT NOT NULL, members TEXT NOT NULL)")
        seedCommunities(db)
    }
    private fun seedCommunities(db: SQLiteDatabase) {
        val rows = listOf(
            Triple("المطورون", "مجتمع البرمجة والتقنية وتبادل الخبرات", "1.2K"),
            Triple("الألعاب", "نقاشات الألعاب وصناعة تجارب جديدة", "3.8K"),
            Triple("التصميم", "التصميم والإبداع وصناعة المحتوى", "940"),
            Triple("التعلم", "شارك ما تتعلمه وتعلم من الآخرين", "2.1K")
        )
        rows.forEach { (name, desc, members) ->
            val v = ContentValues().apply { put("name", name); put("description", desc); put("members", members) }
            db.insert("communities", null, v)
        }
    }
    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) { }

    fun register(username: String, email: String, password: String): Result<User> = runCatching {
        require(username.length >= 3) { "اسم المستخدم يجب أن يكون 3 أحرف على الأقل" }
        require(email.contains("@") && email.contains(".")) { "أدخل بريداً إلكترونياً صحيحاً" }
        require(password.length >= 8) { "كلمة المرور يجب أن تكون 8 أحرف على الأقل" }
        val salt = ByteArray(16).also { SecureRandom().nextBytes(it) }
        val hash = hashPassword(password, salt)
        val values = ContentValues().apply { put("username", username.trim()); put("email", email.trim().lowercase()); put("salt", salt); put("password_hash", hash) }
        val id = writableDatabase.insertOrThrow("users", null, values)
        User(id, username.trim(), email.trim().lowercase(), "")
    }

    fun login(email: String, password: String): Result<User> = runCatching {
        val cursor = readableDatabase.rawQuery("SELECT id, username, email, salt, password_hash, bio FROM users WHERE email=?", arrayOf(email.trim().lowercase()))
        cursor.use {
            if (!it.moveToFirst()) error("الحساب غير موجود")
            val salt = it.getBlob(3)
            val expected = it.getBlob(4)
            val actual = hashPassword(password, salt)
            if (!constantTimeEquals(expected, actual)) error("كلمة المرور غير صحيحة")
            User(it.getLong(0), it.getString(1), it.getString(2), it.getString(5))
        }
    }

    fun updateBio(userId: Long, bio: String) {
        val v = ContentValues().apply { put("bio", bio.take(160)) }
        writableDatabase.update("users", v, "id=?", arrayOf(userId.toString()))
    }

    fun createPost(userId: Long, body: String) {
        require(body.isNotBlank()) { "اكتب محتوى المنشور أولاً" }
        require(body.length <= 1000) { "المنشور طويل جداً (الحد 1000 حرف)" }
        val v = ContentValues().apply { put("user_id", userId); put("body", body.trim()); put("created_at", System.currentTimeMillis()) }
        writableDatabase.insertOrThrow("posts", null, v)
    }

    fun getPosts(): List<Post> {
        val result = mutableListOf<Post>()
        val c = readableDatabase.rawQuery("SELECT posts.id, users.username, posts.body, posts.created_at FROM posts JOIN users ON users.id=posts.user_id ORDER BY posts.created_at DESC", null)
        c.use { while (it.moveToNext()) result += Post(it.getLong(0), it.getString(1), it.getString(2), it.getLong(3)) }
        return result
    }

    fun getCommunities(): List<Community> {
        val result = mutableListOf<Community>()
        val c = readableDatabase.rawQuery("SELECT name, description, members FROM communities ORDER BY name", null)
        c.use { while (it.moveToNext()) result += Community(it.getString(0), it.getString(1), it.getString(2)) }
        return result
    }

    private fun hashPassword(password: String, salt: ByteArray): ByteArray {
        val spec = PBEKeySpec(password.toCharArray(), salt, 120_000, 256)
        return try { SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).encoded } finally { spec.clearPassword() }
    }
    private fun constantTimeEquals(a: ByteArray, b: ByteArray): Boolean {
        if (a.size != b.size) return false
        var diff = 0
        for (i in a.indices) diff = diff or (a[i].toInt() xor b[i].toInt())
        return diff == 0
    }
}
