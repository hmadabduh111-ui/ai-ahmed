package com.electromind.ai.data

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteException
import android.database.sqlite.SQLiteOpenHelper

enum class KbCategory(val key: String, val labelEn: String, val labelAr: String) {
    PASSIVE("passive", "Passives (R/C/L)", "المقاومات والمكثفات والملفات"),
    SEMICONDUCTORS("semiconductors", "Diodes & Transistors", "الدايودات والترانزستورات"),
    ICS("ics", "Integrated Circuits (IC)", "الدوائر المتكاملة IC"),
    POWER_BATTERY("power_battery", "Batteries & Charging", "البطاريات ودوائر الشحن"),
    FUNDAMENTALS("fundamentals", "Electrical Basics", "أساسيات الكهرباء"),
    FAULTS("faults", "Common Device Faults", "الأعطال الشائعة"),
    MEASUREMENTS("measurements", "Measurement Interpretation", "فهم نتائج القياسات")
}

data class KnowledgeArticle(
    val id: Long = 0L,
    val slug: String,
    val category: KbCategory,
    val titleEn: String,
    val titleAr: String,
    val summaryEn: String,
    val summaryAr: String,
    val detailsEn: String,
    val detailsAr: String,
    val diagnosticsEn: String,
    val diagnosticsAr: String,
    val keywords: String
)

data class ChatSession(
    val id: Long,
    val title: String,
    val createdAt: Long,
    val updatedAt: Long,
    val messageCount: Int = 0
)

data class ChatMessage(
    val id: Long = 0L,
    val sessionId: Long,
    val role: String, // "user" or "assistant"
    val content: String,
    val references: List<String> = emptyList(),
    val isSafetyWarning: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

class ElectroMindDatabase(context: Context) :
    SQLiteOpenHelper(context, DB_NAME, null, DB_VERSION) {

    var ftsMode: String = "fts5"
        private set

    override fun onConfigure(db: SQLiteDatabase) {
        super.onConfigure(db)
        db.setForeignKeyConstraintsEnabled(true)
    }

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE chat_sessions (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                title TEXT NOT NULL,
                created_at INTEGER NOT NULL,
                updated_at INTEGER NOT NULL
            )
            """.trimIndent()
        )

        db.execSQL(
            """
            CREATE TABLE chat_messages (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                session_id INTEGER NOT NULL,
                role TEXT NOT NULL,
                content TEXT NOT NULL,
                references_text TEXT NOT NULL DEFAULT '',
                is_safety_warning INTEGER NOT NULL DEFAULT 0,
                created_at INTEGER NOT NULL,
                FOREIGN KEY(session_id) REFERENCES chat_sessions(id) ON DELETE CASCADE
            )
            """.trimIndent()
        )

        db.execSQL(
            """
            CREATE TABLE kb_articles (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                slug TEXT UNIQUE NOT NULL,
                category TEXT NOT NULL,
                title_en TEXT NOT NULL,
                title_ar TEXT NOT NULL,
                summary_en TEXT NOT NULL,
                summary_ar TEXT NOT NULL,
                details_en TEXT NOT NULL,
                details_ar TEXT NOT NULL,
                diagnostics_en TEXT NOT NULL,
                diagnostics_ar TEXT NOT NULL,
                keywords TEXT NOT NULL
            )
            """.trimIndent()
        )

        createFtsTable(db)
        seedArticles(db, KnowledgeSeedData.articles)
    }

    private fun createFtsTable(db: SQLiteDatabase) {
        try {
            db.execSQL(
                """
                CREATE VIRTUAL TABLE kb_fts USING fts5(
                    title_en, title_ar, summary_en, summary_ar,
                    details_en, details_ar, diagnostics_en, diagnostics_ar, keywords,
                    content='kb_articles',
                    content_rowid='id'
                )
                """.trimIndent()
            )
            db.execSQL(
                """
                CREATE TRIGGER kb_ai AFTER INSERT ON kb_articles BEGIN
                    INSERT INTO kb_fts(rowid, title_en, title_ar, summary_en, summary_ar, details_en, details_ar, diagnostics_en, diagnostics_ar, keywords)
                    VALUES (new.id, new.title_en, new.title_ar, new.summary_en, new.summary_ar, new.details_en, new.details_ar, new.diagnostics_en, new.diagnostics_ar, new.keywords);
                END
                """.trimIndent()
            )
            db.execSQL(
                """
                CREATE TRIGGER kb_ad AFTER DELETE ON kb_articles BEGIN
                    INSERT INTO kb_fts(kb_fts, rowid, title_en, title_ar, summary_en, summary_ar, details_en, details_ar, diagnostics_en, diagnostics_ar, keywords)
                    VALUES ('delete', old.id, old.title_en, old.title_ar, old.summary_en, old.summary_ar, old.details_en, old.details_ar, old.diagnostics_en, old.diagnostics_ar, old.keywords);
                END
                """.trimIndent()
            )
            ftsMode = "fts5"
        } catch (_: SQLiteException) {
            try {
                db.execSQL(
                    """
                    CREATE VIRTUAL TABLE kb_fts USING fts4(
                        content='kb_articles',
                        title_en, title_ar, summary_en, summary_ar,
                        details_en, details_ar, diagnostics_en, diagnostics_ar, keywords
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TRIGGER kb_ai AFTER INSERT ON kb_articles BEGIN
                        INSERT INTO kb_fts(docid, title_en, title_ar, summary_en, summary_ar, details_en, details_ar, diagnostics_en, diagnostics_ar, keywords)
                        VALUES (new.id, new.title_en, new.title_ar, new.summary_en, new.summary_ar, new.details_en, new.details_ar, new.diagnostics_en, new.diagnostics_ar, new.keywords);
                    END
                    """.trimIndent()
                )
                ftsMode = "fts4"
            } catch (_: SQLiteException) {
                ftsMode = "like"
            }
        }
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS kb_fts")
        db.execSQL("DROP TABLE IF EXISTS kb_articles")
        db.execSQL("DROP TABLE IF EXISTS chat_messages")
        db.execSQL("DROP TABLE IF EXISTS chat_sessions")
        onCreate(db)
    }

    private fun seedArticles(db: SQLiteDatabase, articles: List<KnowledgeArticle>) {
        db.beginTransaction()
        try {
            articles.forEach { article ->
                val cv = ContentValues().apply {
                    put("slug", article.slug)
                    put("category", article.category.key)
                    put("title_en", article.titleEn)
                    put("title_ar", article.titleAr)
                    put("summary_en", article.summaryEn)
                    put("summary_ar", article.summaryAr)
                    put("details_en", article.detailsEn)
                    put("details_ar", article.detailsAr)
                    put("diagnostics_en", article.diagnosticsEn)
                    put("diagnostics_ar", article.diagnosticsAr)
                    put("keywords", article.keywords)
                }
                db.insertWithOnConflict("kb_articles", null, cv, SQLiteDatabase.CONFLICT_REPLACE)
            }
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
    }

    fun searchKnowledgeBase(query: String, category: KbCategory? = null, limit: Int = 30): List<KnowledgeArticle> {
        val db = readableDatabase
        val trimmed = query.trim()
        if (trimmed.isEmpty()) {
            return listArticlesByCategory(db, category, limit)
        }

        // Sanitize user tokens for safe FTS MATCH query
        val ftsTokens = trimmed
            .replace(Regex("""[^\p{L}\p{N}\s]"""), " ")
            .split(Regex("""\s+"""))
            .filter { it.length >= 2 }
            .take(6)

        if (ftsTokens.isNotEmpty()) {
            val matchQuery = ftsTokens.joinToString(" OR ") { "$it*" }
            try {
                val sql = if (category != null) {
                    """
                    SELECT a.* FROM kb_articles a
                    JOIN kb_fts f ON a.id = f.rowid
                    WHERE kb_fts MATCH ? AND a.category = ?
                    LIMIT ?
                    """.trimIndent()
                } else {
                    """
                    SELECT a.* FROM kb_articles a
                    JOIN kb_fts f ON a.id = f.rowid
                    WHERE kb_fts MATCH ?
                    LIMIT ?
                    """.trimIndent()
                }
                val args = if (category != null) {
                    arrayOf(matchQuery, category.key, limit.toString())
                } else {
                    arrayOf(matchQuery, limit.toString())
                }
                val ftsResults = db.rawQuery(sql, args).use { cursor ->
                    readArticlesFromCursor(cursor)
                }
                if (ftsResults.isNotEmpty()) {
                    return ftsResults
                }
            } catch (_: SQLiteException) {
                // Fall back to LIKE query below
            }
        }

        // Fallback LIKE search (also supports single characters or symbols like 5V / IC)
        val like = "%$trimmed%"
        val sql = buildString {
            append("SELECT * FROM kb_articles WHERE (title_en LIKE ? OR title_ar LIKE ? OR summary_en LIKE ? OR summary_ar LIKE ? OR details_en LIKE ? OR details_ar LIKE ? OR keywords LIKE ?)")
            if (category != null) append(" AND category = ?")
            append(" LIMIT ?")
        }
        val args = if (category != null) {
            arrayOf(like, like, like, like, like, like, like, category.key, limit.toString())
        } else {
            arrayOf(like, like, like, like, like, like, like, limit.toString())
        }
        return db.rawQuery(sql, args).use { cursor ->
            readArticlesFromCursor(cursor)
        }
    }

    private fun listArticlesByCategory(db: SQLiteDatabase, category: KbCategory?, limit: Int): List<KnowledgeArticle> {
        val sql = if (category != null) {
            "SELECT * FROM kb_articles WHERE category = ? ORDER BY id ASC LIMIT ?"
        } else {
            "SELECT * FROM kb_articles ORDER BY id ASC LIMIT ?"
        }
        val args = if (category != null) arrayOf(category.key, limit.toString()) else arrayOf(limit.toString())
        return db.rawQuery(sql, args).use { readArticlesFromCursor(it) }
    }

    private fun readArticlesFromCursor(cursor: android.database.Cursor): List<KnowledgeArticle> {
        val list = mutableListOf<KnowledgeArticle>()
        while (cursor.moveToNext()) {
            val catKey = cursor.getString(cursor.getColumnIndexOrThrow("category"))
            val cat = KbCategory.entries.firstOrNull { it.key == catKey } ?: KbCategory.FUNDAMENTALS
            list += KnowledgeArticle(
                id = cursor.getLong(cursor.getColumnIndexOrThrow("id")),
                slug = cursor.getString(cursor.getColumnIndexOrThrow("slug")),
                category = cat,
                titleEn = cursor.getString(cursor.getColumnIndexOrThrow("title_en")),
                titleAr = cursor.getString(cursor.getColumnIndexOrThrow("title_ar")),
                summaryEn = cursor.getString(cursor.getColumnIndexOrThrow("summary_en")),
                summaryAr = cursor.getString(cursor.getColumnIndexOrThrow("summary_ar")),
                detailsEn = cursor.getString(cursor.getColumnIndexOrThrow("details_en")),
                detailsAr = cursor.getString(cursor.getColumnIndexOrThrow("details_ar")),
                diagnosticsEn = cursor.getString(cursor.getColumnIndexOrThrow("diagnostics_en")),
                diagnosticsAr = cursor.getString(cursor.getColumnIndexOrThrow("diagnostics_ar")),
                keywords = cursor.getString(cursor.getColumnIndexOrThrow("keywords"))
            )
        }
        return list
    }

    fun createSession(title: String): Long {
        val now = System.currentTimeMillis()
        val cv = ContentValues().apply {
            put("title", title.take(80))
            put("created_at", now)
            put("updated_at", now)
        }
        return writableDatabase.insert("chat_sessions", null, cv)
    }

    fun updateSessionTitle(sessionId: Long, title: String) {
        val cv = ContentValues().apply {
            put("title", title.take(80))
            put("updated_at", System.currentTimeMillis())
        }
        writableDatabase.update("chat_sessions", cv, "id = ?", arrayOf(sessionId.toString()))
    }

    fun insertMessage(message: ChatMessage): Long {
        val db = writableDatabase
        val cv = ContentValues().apply {
            put("session_id", message.sessionId)
            put("role", message.role)
            put("content", message.content)
            put("references_text", message.references.joinToString("|"))
            put("is_safety_warning", if (message.isSafetyWarning) 1 else 0)
            put("created_at", message.createdAt)
        }
        val id = db.insert("chat_messages", null, cv)
        val touch = ContentValues().apply { put("updated_at", message.createdAt) }
        db.update("chat_sessions", touch, "id = ?", arrayOf(message.sessionId.toString()))
        return id
    }

    fun listSessions(searchQuery: String = ""): List<ChatSession> {
        val db = readableDatabase
        val trimmed = searchQuery.trim()
        val sql = if (trimmed.isEmpty()) {
            """
            SELECT s.id, s.title, s.created_at, s.updated_at, COUNT(m.id) AS msg_count
            FROM chat_sessions s
            LEFT JOIN chat_messages m ON s.id = m.session_id
            GROUP BY s.id
            ORDER BY s.updated_at DESC
            """.trimIndent()
        } else {
            """
            SELECT s.id, s.title, s.created_at, s.updated_at, COUNT(m.id) AS msg_count
            FROM chat_sessions s
            LEFT JOIN chat_messages m ON s.id = m.session_id
            WHERE s.title LIKE ? OR m.content LIKE ?
            GROUP BY s.id
            ORDER BY s.updated_at DESC
            """.trimIndent()
        }
        val args = if (trimmed.isEmpty()) null else arrayOf("%$trimmed%", "%$trimmed%")
        val list = mutableListOf<ChatSession>()
        db.rawQuery(sql, args).use { c ->
            while (c.moveToNext()) {
                list += ChatSession(
                    id = c.getLong(0),
                    title = c.getString(1),
                    createdAt = c.getLong(2),
                    updatedAt = c.getLong(3),
                    messageCount = c.getInt(4)
                )
            }
        }
        return list
    }

    fun getMessagesForSession(sessionId: Long): List<ChatMessage> {
        val db = readableDatabase
        val list = mutableListOf<ChatMessage>()
        db.rawQuery(
            "SELECT * FROM chat_messages WHERE session_id = ? ORDER BY created_at ASC, id ASC",
            arrayOf(sessionId.toString())
        ).use { c ->
            while (c.moveToNext()) {
                val refsRaw = c.getString(c.getColumnIndexOrThrow("references_text"))
                val refs = if (refsRaw.isBlank()) emptyList() else refsRaw.split("|")
                list += ChatMessage(
                    id = c.getLong(c.getColumnIndexOrThrow("id")),
                    sessionId = c.getLong(c.getColumnIndexOrThrow("session_id")),
                    role = c.getString(c.getColumnIndexOrThrow("role")),
                    content = c.getString(c.getColumnIndexOrThrow("content")),
                    references = refs,
                    isSafetyWarning = c.getInt(c.getColumnIndexOrThrow("is_safety_warning")) == 1,
                    createdAt = c.getLong(c.getColumnIndexOrThrow("created_at"))
                )
            }
        }
        return list
    }

    fun deleteSession(sessionId: Long) {
        writableDatabase.delete("chat_sessions", "id = ?", arrayOf(sessionId.toString()))
    }

    companion object {
        private const val DB_NAME = "electromind_local.db"
        private const val DB_VERSION = 1
    }
}
