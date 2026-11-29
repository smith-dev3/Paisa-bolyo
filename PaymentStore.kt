package np.paisabolyo
import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

data class Payment(val id: Long, val source: String, val amount: Double, val created: Long, val demo: Boolean)
class PaymentStore(context: Context) : SQLiteOpenHelper(context, "paisa_bolyo.db", null, 1) {
    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL("CREATE TABLE payments(id INTEGER PRIMARY KEY AUTOINCREMENT, source TEXT, amount REAL, created INTEGER, demo INTEGER, fingerprint TEXT UNIQUE)")
    }
    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {}
    fun add(source: String, amount: Double, demo: Boolean, fingerprint: String = ""): Boolean {
        if (amount <= 0) return false
        val v = ContentValues().apply {
            put("source", source); put("amount", amount); put("created", System.currentTimeMillis())
            put("demo", if (demo) 1 else 0); put("fingerprint", fingerprint.ifBlank { java.util.UUID.randomUUID().toString() })
        }
        return writableDatabase.insertWithOnConflict("payments", null, v, SQLiteDatabase.CONFLICT_IGNORE) != -1L
    }
    fun all(): List<Payment> {
        val out = mutableListOf<Payment>()
        readableDatabase.rawQuery("SELECT id,source,amount,created,demo FROM payments ORDER BY created DESC", null).use { c ->
            while (c.moveToNext()) out.add(Payment(c.getLong(0), c.getString(1), c.getDouble(2), c.getLong(3), c.getInt(4) == 1))
        }
        return out
    }
    fun clearDemo() { writableDatabase.delete("payments", "demo=1", null) }
}
