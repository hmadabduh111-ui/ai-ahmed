package com.electromind.ai.data

import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteException
import android.database.sqlite.SQLiteOpenHelper

class ElectroMindDatabase(context: Context) :
    SQLiteOpenHelper(context, DB_NAME, null, DB_VERSION) {

    private val appContext: Context = context.applicationContext

    var ftsMode: String = "fts5"
        private set

    override fun onConfigure(db: SQLiteDatabase) {
        super.onConfigure(db)
        db.setForeignKeyConstraintsEnabled(true)
    }

    override fun onCreate(db: SQLiteDatabase) {
        createChatTables(db)
        createKnowledgeTables(db)
        seedFromAssetPacks(db)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        if (oldVersion < 2) {
            // Preserve user chat sessions & chat messages across encyclopedia upgrade
            db.execSQL("DROP TRIGGER IF EXISTS kb_ai")
            db.execSQL("DROP TRIGGER IF EXISTS kb_ad")
            db.execSQL("DROP TRIGGER IF EXISTS kb_au")
            db.execSQL("DROP TABLE IF EXISTS kb_fts")
            db.execSQL("DROP TABLE IF EXISTS kb_articles")
            createKnowledgeTables(db)
            seedFromAssetPacks(db)
        }
    }

    private fun createChatTables(db: SQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS chat_sessions (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                title TEXT NOT NULL,
                created_at INTEGER NOT NULL,
                updated_at INTEGER NOT NULL
            )
            """.trimIndent()
        )

        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS chat_messages (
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
    }

    private fun createKnowledgeTables(db: SQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS kb_articles (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                slug TEXT UNIQUE NOT NULL,
                section TEXT NOT NULL,
                category TEXT NOT NULL,
                title_en TEXT NOT NULL,
                title_ar TEXT NOT NULL,
                symbol_text TEXT NOT NULL DEFAULT '',
                illustration_key TEXT NOT NULL DEFAULT 'ic',
                aliases TEXT NOT NULL DEFAULT '',
                summary_en TEXT NOT NULL,
                summary_ar TEXT NOT NULL,
                principle_en TEXT NOT NULL DEFAULT '',
                principle_ar TEXT NOT NULL DEFAULT '',
                types_en TEXT NOT NULL DEFAULT '',
                types_ar TEXT NOT NULL DEFAULT '',
                pins_en TEXT NOT NULL DEFAULT '',
                pins_ar TEXT NOT NULL DEFAULT '',
                specs_en TEXT NOT NULL DEFAULT '',
                specs_ar TEXT NOT NULL DEFAULT '',
                uses_en TEXT NOT NULL DEFAULT '',
                uses_ar TEXT NOT NULL DEFAULT '',
                faults_en TEXT NOT NULL DEFAULT '',
                faults_ar TEXT NOT NULL DEFAULT '',
                testing_en TEXT NOT NULL DEFAULT '',
                testing_ar TEXT NOT NULL DEFAULT '',
                examples_en TEXT NOT NULL DEFAULT '',
                examples_ar TEXT NOT NULL DEFAULT '',
                similar_en TEXT NOT NULL DEFAULT '',
                similar_ar TEXT NOT NULL DEFAULT '',
                sources TEXT NOT NULL DEFAULT '',
                confidence_note_en TEXT NOT NULL DEFAULT '',
                confidence_note_ar TEXT NOT NULL DEFAULT '',
                is_custom_imported INTEGER NOT NULL DEFAULT 0
            )
            """.trimIndent()
        )

        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS kb_favorites (
                slug TEXT PRIMARY KEY,
                created_at INTEGER NOT NULL
            )
            """.trimIndent()
        )

        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS kb_recent (
                slug TEXT PRIMARY KEY,
                viewed_at INTEGER NOT NULL
            )
            """.trimIndent()
        )

        createFtsTable(db)
    }

    private fun createFtsTable(db: SQLiteDatabase) {
        try {
            db.execSQL(
                """
                CREATE VIRTUAL TABLE kb_fts USING fts5(
                    title_en, title_ar, aliases,
                    summary_en, summary_ar,
                    principle_en, principle_ar,
                    types_en, types_ar,
                    pins_en, pins_ar,
                    specs_en, specs_ar,
                    uses_en, uses_ar,
                    faults_en, faults_ar,
                    testing_en, testing_ar,
                    content='kb_articles',
                    content_rowid='id'
                )
                """.trimIndent()
            )
            db.execSQL(
                """
                CREATE TRIGGER kb_ai AFTER INSERT ON kb_articles BEGIN
                    INSERT INTO kb_fts(
                        rowid, title_en, title_ar, aliases,
                        summary_en, summary_ar, principle_en, principle_ar,
                        types_en, types_ar, pins_en, pins_ar,
                        specs_en, specs_ar, uses_en, uses_ar,
                        faults_en, faults_ar, testing_en, testing_ar
                    )
                    VALUES (
                        new.id, new.title_en, new.title_ar, new.aliases,
                        new.summary_en, new.summary_ar, new.principle_en, new.principle_ar,
                        new.types_en, new.types_ar, new.pins_en, new.pins_ar,
                        new.specs_en, new.specs_ar, new.uses_en, new.uses_ar,
                        new.faults_en, new.faults_ar, new.testing_en, new.testing_ar
                    );
                END
                """.trimIndent()
            )
            db.execSQL(
                """
                CREATE TRIGGER kb_ad AFTER DELETE ON kb_articles BEGIN
                    INSERT INTO kb_fts(
                        kb_fts, rowid, title_en, title_ar, aliases,
                        summary_en, summary_ar, principle_en, principle_ar,
                        types_en, types_ar, pins_en, pins_ar,
                        specs_en, specs_ar, uses_en, uses_ar,
                        faults_en, faults_ar, testing_en, testing_ar
                    )
                    VALUES (
                        'delete', old.id, old.title_en, old.title_ar, old.aliases,
                        old.summary_en, old.summary_ar, old.principle_en, old.principle_ar,
                        old.types_en, old.types_ar, old.pins_en, old.pins_ar,
                        old.specs_en, old.specs_ar, old.uses_en, old.uses_ar,
                        old.faults_en, old.faults_ar, old.testing_en, old.testing_ar
                    );
                END
                """.trimIndent()
            )
            ftsMode = "fts5"
        } catch (_: SQLiteException) {
            try {
                db.execSQL(
                    """
                    CREATE VIRTUAL TABLE kb_fts USING fts4(
                        title_en, title_ar, aliases,
                        summary_en, summary_ar,
                        principle_en, principle_ar,
                        types_en, types_ar,
                        pins_en, pins_ar,
                        specs_en, specs_ar,
                        uses_en, uses_ar,
                        faults_en, faults_ar,
                        testing_en, testing_ar
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TRIGGER kb_ai AFTER INSERT ON kb_articles BEGIN
                        INSERT INTO kb_fts(
                            docid, title_en, title_ar, aliases,
                            summary_en, summary_ar, principle_en, principle_ar,
                            types_en, types_ar, pins_en, pins_ar,
                            specs_en, specs_ar, uses_en, uses_ar,
                            faults_en, faults_ar, testing_en, testing_ar
                        )
                        VALUES (
                            new.id, new.title_en, new.title_ar, new.aliases,
                            new.summary_en, new.summary_ar, new.principle_en, new.principle_ar,
                            new.types_en, new.types_ar, new.pins_en, new.pins_ar,
                            new.specs_en, new.specs_ar, new.uses_en, new.uses_ar,
                            new.faults_en, new.faults_ar, new.testing_en, new.testing_ar
                        );
                    END
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TRIGGER kb_ad AFTER DELETE ON kb_articles BEGIN
                        DELETE FROM kb_fts WHERE docid = old.id;
                    END
                    """.trimIndent()
                )
                ftsMode = "fts4"
            } catch (_: SQLiteException) {
                ftsMode = "like"
            }
        }
    }

    private fun seedFromAssetPacks(db: SQLiteDatabase) {
        val assetFiles = try {
            appContext.assets.list("knowledge_packs")
                ?.filter { it.endsWith(".json", ignoreCase = true) }
                ?.sorted()
                ?: emptyList()
        } catch (_: Throwable) {
            emptyList()
        }

        val allArticles = mutableListOf<KnowledgeArticle>()
        assetFiles.forEach { fileName ->
            val raw = try {
                appContext.assets.open("knowledge_packs/$fileName").bufferedReader(Charsets.UTF_8).use { it.readText() }
            } catch (_: Throwable) {
                ""
            }
            if (raw.isNotBlank()) {
                KnowledgeJsonParser.parseJson(raw, defaultPackName = fileName, isCustomImported = false)
                    .onSuccess { result -> allArticles += result.articles }
            }
        }

        if (allArticles.isNotEmpty()) {
            upsertArticles(db, allArticles)
        }
    }

    fun ensurePackSeeded() {
        if (getArticleCount() == 0) {
            seedFromAssetPacks(writableDatabase)
        }
    }

    fun importKnowledgePackFromJson(rawJson: String, fileName: String = "custom_pack.json"): Result<Int> {
        val parsed = KnowledgeJsonParser.parseJson(
            rawJson = rawJson,
            defaultPackName = fileName,
            isCustomImported = true
        )
        return parsed.map { result ->
            upsertArticles(writableDatabase, result.articles)
            result.articles.size
        }
    }

    private fun upsertArticles(db: SQLiteDatabase, articles: List<KnowledgeArticle>) {
        db.beginTransaction()
        try {
            articles.forEach { article ->
                val cv = ContentValues().apply {
                    put("slug", article.slug)
                    put("section", article.section.key)
                    put("category", article.category.key)
                    put("title_en", article.titleEn)
                    put("title_ar", article.titleAr)
                    put("symbol_text", article.symbolText)
                    put("illustration_key", article.illustrationKey)
                    put("aliases", article.aliases)
                    put("summary_en", article.summaryEn)
                    put("summary_ar", article.summaryAr)
                    put("principle_en", article.principleEn)
                    put("principle_ar", article.principleAr)
                    put("types_en", article.typesEn)
                    put("types_ar", article.typesAr)
                    put("pins_en", article.pinsEn)
                    put("pins_ar", article.pinsAr)
                    put("specs_en", article.specsEn)
                    put("specs_ar", article.specsAr)
                    put("uses_en", article.usesEn)
                    put("uses_ar", article.usesAr)
                    put("faults_en", article.faultsEn)
                    put("faults_ar", article.faultsAr)
                    put("testing_en", article.testingEn)
                    put("testing_ar", article.testingAr)
                    put("examples_en", article.examplesEn)
                    put("examples_ar", article.examplesAr)
                    put("similar_en", article.similarEn)
                    put("similar_ar", article.similarAr)
                    put("sources", article.sources)
                    put("confidence_note_en", article.confidenceNoteEn)
                    put("confidence_note_ar", article.confidenceNoteAr)
                    put("is_custom_imported", if (article.isCustomImported) 1 else 0)
                }
                db.insertWithOnConflict("kb_articles", null, cv, SQLiteDatabase.CONFLICT_REPLACE)
            }
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
    }

    fun getArticleCount(): Int {
        return readableDatabase.rawQuery("SELECT COUNT(*) FROM kb_articles", null).use { c ->
            if (c.moveToFirst()) c.getInt(0) else 0
        }
    }

    fun searchKnowledgeBase(
        query: String,
        section: KbSection? = null,
        category: KbCategory? = null,
        filterMode: LibraryFilterMode = LibraryFilterMode.ALL,
        limit: Int = 60
    ): List<KnowledgeArticle> {
        val db = readableDatabase
        val trimmed = query.trim()

        val baseResults: List<KnowledgeArticle> = if (trimmed.isEmpty()) {
            listArticlesFiltered(db, section, category, filterMode, limit)
        } else {
            val ftsOrLike = searchFtsOrLike(db, trimmed, section, category, limit = 150)
            applyModeFilter(db, ftsOrLike, filterMode).take(limit)
        }

        return baseResults
    }

    fun getAllArticlesForRag(limit: Int = 300): List<KnowledgeArticle> {
        return readableDatabase.rawQuery(
            "SELECT * FROM kb_articles ORDER BY id ASC LIMIT ?",
            arrayOf(limit.toString())
        ).use { readArticlesFromCursor(it) }
    }

    private fun searchFtsOrLike(
        db: SQLiteDatabase,
        trimmed: String,
        section: KbSection?,
        category: KbCategory?,
        limit: Int
    ): List<KnowledgeArticle> {
        val ftsTokens = trimmed
            .replace(Regex("""[^\p{L}\p{N}\s]"""), " ")
            .split(Regex("""\s+"""))
            .filter { it.length >= 2 }
            .take(8)

        if (ftsTokens.isNotEmpty() && ftsMode != "like") {
            val matchQuery = ftsTokens.joinToString(" OR ") { "$it*" }
            val joinCol = if (ftsMode == "fts5") "f.rowid" else "f.docid"
            val whereClauses = mutableListOf("kb_fts MATCH ?")
            val args = mutableListOf(matchQuery)
            if (section != null) {
                whereClauses += "a.section = ?"
                args += section.key
            }
            if (category != null) {
                whereClauses += "a.category = ?"
                args += category.key
            }
            args += limit.toString()

            val sql = """
                SELECT a.* FROM kb_articles a
                JOIN kb_fts f ON a.id = $joinCol
                WHERE ${whereClauses.joinToString(" AND ")}
                LIMIT ?
            """.trimIndent()

            try {
                val ftsResults = db.rawQuery(sql, args.toTypedArray()).use { readArticlesFromCursor(it) }
                if (ftsResults.isNotEmpty()) {
                    return ftsResults
                }
            } catch (_: SQLiteException) {
                // Fall back to LIKE below
            }
        }

        val like = "%$trimmed%"
        val likeWhere = """
            (title_en LIKE ? OR title_ar LIKE ? OR aliases LIKE ? OR
             summary_en LIKE ? OR summary_ar LIKE ? OR
             principle_en LIKE ? OR principle_ar LIKE ? OR
             faults_en LIKE ? OR faults_ar LIKE ? OR
             testing_en LIKE ? OR testing_ar LIKE ?)
        """.trimIndent()

        val clauses = mutableListOf(likeWhere)
        val args = mutableListOf(like, like, like, like, like, like, like, like, like, like, like)
        if (section != null) {
            clauses += "section = ?"
            args += section.key
        }
        if (category != null) {
            clauses += "category = ?"
            args += category.key
        }
        args += limit.toString()

        val sql = "SELECT * FROM kb_articles WHERE ${clauses.joinToString(" AND ")} ORDER BY id ASC LIMIT ?"
        return db.rawQuery(sql, args.toTypedArray()).use { readArticlesFromCursor(it) }
    }

    private fun listArticlesFiltered(
        db: SQLiteDatabase,
        section: KbSection?,
        category: KbCategory?,
        filterMode: LibraryFilterMode,
        limit: Int
    ): List<KnowledgeArticle> {
        val clauses = mutableListOf<String>()
        val args = mutableListOf<String>()

        if (section != null) {
            clauses += "a.section = ?"
            args += section.key
        }
        if (category != null) {
            clauses += "a.category = ?"
            args += category.key
        }

        val sql = when (filterMode) {
            LibraryFilterMode.ALL -> {
                val where = if (clauses.isEmpty()) "" else "WHERE ${clauses.joinToString(" AND ")}"
                "SELECT a.* FROM kb_articles a $where ORDER BY a.id ASC LIMIT ?"
            }
            LibraryFilterMode.FAVORITES -> {
                val where = if (clauses.isEmpty()) "" else "WHERE ${clauses.joinToString(" AND ")}"
                """
                SELECT a.* FROM kb_articles a
                INNER JOIN kb_favorites fav ON a.slug = fav.slug
                $where
                ORDER BY fav.created_at DESC
                LIMIT ?
                """.trimIndent()
            }
            LibraryFilterMode.RECENT -> {
                val where = if (clauses.isEmpty()) "" else "WHERE ${clauses.joinToString(" AND ")}"
                """
                SELECT a.* FROM kb_articles a
                INNER JOIN kb_recent rec ON a.slug = rec.slug
                $where
                ORDER BY rec.viewed_at DESC
                LIMIT ?
                """.trimIndent()
            }
        }

        args += limit.toString()
        return db.rawQuery(sql, args.toTypedArray()).use { readArticlesFromCursor(it) }
    }

    private fun applyModeFilter(
        db: SQLiteDatabase,
        articles: List<KnowledgeArticle>,
        filterMode: LibraryFilterMode
    ): List<KnowledgeArticle> {
        return when (filterMode) {
            LibraryFilterMode.ALL -> articles
            LibraryFilterMode.FAVORITES -> {
                val favs = getFavoriteSlugsInternal(db)
                articles.filter { it.slug in favs }
            }
            LibraryFilterMode.RECENT -> {
                val recents = getRecentSlugsInternal(db, 100).toSet()
                articles.filter { it.slug in recents }
            }
        }
    }

    fun toggleFavorite(slug: String): Boolean {
        val db = writableDatabase
        val exists = db.rawQuery("SELECT 1 FROM kb_favorites WHERE slug = ?", arrayOf(slug)).use {
            it.moveToFirst()
        }
        return if (exists) {
            db.delete("kb_favorites", "slug = ?", arrayOf(slug))
            false
        } else {
            val cv = ContentValues().apply {
                put("slug", slug)
                put("created_at", System.currentTimeMillis())
            }
            db.insertWithOnConflict("kb_favorites", null, cv, SQLiteDatabase.CONFLICT_REPLACE)
            true
        }
    }

    fun getFavoriteSlugs(): Set<String> = getFavoriteSlugsInternal(readableDatabase)

    private fun getFavoriteSlugsInternal(db: SQLiteDatabase): Set<String> {
        val set = linkedSetOf<String>()
        db.rawQuery("SELECT slug FROM kb_favorites ORDER BY created_at DESC", null).use { c ->
            while (c.moveToNext()) set += c.getString(0)
        }
        return set
    }

    fun recordRecentView(slug: String) {
        val cv = ContentValues().apply {
            put("slug", slug)
            put("viewed_at", System.currentTimeMillis())
        }
        writableDatabase.insertWithOnConflict("kb_recent", null, cv, SQLiteDatabase.CONFLICT_REPLACE)
    }

    fun getRecentSlugs(limit: Int = 30): List<String> = getRecentSlugsInternal(readableDatabase, limit)

    private fun getRecentSlugsInternal(db: SQLiteDatabase, limit: Int): List<String> {
        val list = mutableListOf<String>()
        db.rawQuery(
            "SELECT slug FROM kb_recent ORDER BY viewed_at DESC LIMIT ?",
            arrayOf(limit.toString())
        ).use { c ->
            while (c.moveToNext()) list += c.getString(0)
        }
        return list
    }

    private fun readArticlesFromCursor(cursor: Cursor): List<KnowledgeArticle> {
        val list = mutableListOf<KnowledgeArticle>()
        while (cursor.moveToNext()) {
            val sectionKey = cursor.getString(cursor.getColumnIndexOrThrow("section"))
            val catKey = cursor.getString(cursor.getColumnIndexOrThrow("category"))
            list += KnowledgeArticle(
                id = cursor.getLong(cursor.getColumnIndexOrThrow("id")),
                slug = cursor.getString(cursor.getColumnIndexOrThrow("slug")),
                section = KbSection.fromKey(sectionKey),
                category = KbCategory.fromKey(catKey),
                titleEn = cursor.getString(cursor.getColumnIndexOrThrow("title_en")),
                titleAr = cursor.getString(cursor.getColumnIndexOrThrow("title_ar")),
                symbolText = cursor.getString(cursor.getColumnIndexOrThrow("symbol_text")),
                illustrationKey = cursor.getString(cursor.getColumnIndexOrThrow("illustration_key")),
                aliases = cursor.getString(cursor.getColumnIndexOrThrow("aliases")),
                summaryEn = cursor.getString(cursor.getColumnIndexOrThrow("summary_en")),
                summaryAr = cursor.getString(cursor.getColumnIndexOrThrow("summary_ar")),
                principleEn = cursor.getString(cursor.getColumnIndexOrThrow("principle_en")),
                principleAr = cursor.getString(cursor.getColumnIndexOrThrow("principle_ar")),
                typesEn = cursor.getString(cursor.getColumnIndexOrThrow("types_en")),
                typesAr = cursor.getString(cursor.getColumnIndexOrThrow("types_ar")),
                pinsEn = cursor.getString(cursor.getColumnIndexOrThrow("pins_en")),
                pinsAr = cursor.getString(cursor.getColumnIndexOrThrow("pins_ar")),
                specsEn = cursor.getString(cursor.getColumnIndexOrThrow("specs_en")),
                specsAr = cursor.getString(cursor.getColumnIndexOrThrow("specs_ar")),
                usesEn = cursor.getString(cursor.getColumnIndexOrThrow("uses_en")),
                usesAr = cursor.getString(cursor.getColumnIndexOrThrow("uses_ar")),
                faultsEn = cursor.getString(cursor.getColumnIndexOrThrow("faults_en")),
                faultsAr = cursor.getString(cursor.getColumnIndexOrThrow("faults_ar")),
                testingEn = cursor.getString(cursor.getColumnIndexOrThrow("testing_en")),
                testingAr = cursor.getString(cursor.getColumnIndexOrThrow("testing_ar")),
                examplesEn = cursor.getString(cursor.getColumnIndexOrThrow("examples_en")),
                examplesAr = cursor.getString(cursor.getColumnIndexOrThrow("examples_ar")),
                similarEn = cursor.getString(cursor.getColumnIndexOrThrow("similar_en")),
                similarAr = cursor.getString(cursor.getColumnIndexOrThrow("similar_ar")),
                sources = cursor.getString(cursor.getColumnIndexOrThrow("sources")),
                confidenceNoteEn = cursor.getString(cursor.getColumnIndexOrThrow("confidence_note_en")),
                confidenceNoteAr = cursor.getString(cursor.getColumnIndexOrThrow("confidence_note_ar")),
                isCustomImported = cursor.getInt(cursor.getColumnIndexOrThrow("is_custom_imported")) == 1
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
        private const val DB_VERSION = 2
    }
}
