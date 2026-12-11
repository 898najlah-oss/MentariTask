package id.najlah.mentaritask;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DB_NAME = "MentariTask.db";
    private static final int DB_VERSION = 1;

    // Tabel Mata Kuliah
    public static final String TABLE_MK = "mata_kuliah";
    public static final String COL_MK_ID = "id";
    public static final String COL_MK_NAMA = "nama_mk";
    public static final String COL_MK_KODE = "kode_mk";
    public static final String COL_MK_DOSEN = "dosen";

    // Tabel Tugas
    public static final String TABLE_TUGAS = "tugas";
    public static final String COL_TUGAS_ID = "id";
    public static final String COL_TUGAS_JUDUL = "judul";
    public static final String COL_TUGAS_MK = "mata_kuliah";
    public static final String COL_TUGAS_DEADLINE = "deadline_millis";
    public static final String COL_TUGAS_SELESAI = "selesai";

    public DatabaseHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String createMkTable = "CREATE TABLE " + TABLE_MK + " ("
                + COL_MK_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COL_MK_NAMA + " TEXT NOT NULL, "
                + COL_MK_KODE + " TEXT, "
                + COL_MK_DOSEN + " TEXT)";

        String createTugasTable = "CREATE TABLE " + TABLE_TUGAS + " ("
                + COL_TUGAS_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COL_TUGAS_JUDUL + " TEXT NOT NULL, "
                + COL_TUGAS_MK + " TEXT, "
                + COL_TUGAS_DEADLINE + " INTEGER, "
                + COL_TUGAS_SELESAI + " INTEGER DEFAULT 0)";

        db.execSQL(createMkTable);
        db.execSQL(createTugasTable);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_TUGAS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_MK);
        onCreate(db);
    }

    // --- CRUD MATA KULIAH ---
    public long tambahMataKuliah(String namaMk, String kodeMk, String dosen) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_MK_NAMA, namaMk);
        values.put(COL_MK_KODE, kodeMk);
        values.put(COL_MK_DOSEN, dosen);
        return db.insert(TABLE_MK, null, values);
    }

    public List<String> ambilSemuaMataKuliahLabel() {
        List<String> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT " + COL_MK_NAMA + ", " + COL_MK_KODE + ", " + COL_MK_DOSEN
                + " FROM " + TABLE_MK + " ORDER BY " + COL_MK_ID + " DESC", null);
        if (cursor.moveToFirst()) {
            do {
                String nama = cursor.getString(0);
                String kode = cursor.getString(1);
                String dosen = cursor.getString(2);
                StringBuilder label = new StringBuilder(nama);
                if (kode != null && !kode.isEmpty()) {
                    label.append(" [").append(kode).append("]");
                }
                if (dosen != null && !dosen.isEmpty()) {
                    label.append(" - ").append(dosen);
                }
                list.add(label.toString());
            } while (cursor.moveToNext());
        }
        cursor.close();
        return list;
    }

    public List<String> ambilNamaMataKuliahSaja() {
        List<String> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT " + COL_MK_NAMA + " FROM " + TABLE_MK
                + " ORDER BY " + COL_MK_NAMA + " ASC", null);
        if (cursor.moveToFirst()) {
            do {
                list.add(cursor.getString(0));
            } while (cursor.moveToNext());
        }
        cursor.close();
        return list;
    }

    public int hapusMataKuliahBerdasarkanNama(String namaMk) {
        SQLiteDatabase db = this.getWritableDatabase();
        return db.delete(TABLE_MK, COL_MK_NAMA + " = ?", new String[]{namaMk});
    }

    // --- CRUD TUGAS ---
    public long tambahTugas(String judul, String mataKuliah, long deadlineMillis, boolean selesai) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_TUGAS_JUDUL, judul);
        values.put(COL_TUGAS_MK, mataKuliah);
        values.put(COL_TUGAS_DEADLINE, deadlineMillis);
        values.put(COL_TUGAS_SELESAI, selesai ? 1 : 0);
        return db.insert(TABLE_TUGAS, null, values);
    }

    public List<TugasItem> ambilSemuaTugas() {
        List<TugasItem> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT " + COL_TUGAS_ID + ", " + COL_TUGAS_JUDUL + ", "
                + COL_TUGAS_MK + ", " + COL_TUGAS_DEADLINE + ", " + COL_TUGAS_SELESAI
                + " FROM " + TABLE_TUGAS + " ORDER BY " + COL_TUGAS_DEADLINE + " ASC", null);
        if (cursor.moveToFirst()) {
            do {
                int id = cursor.getInt(0);
                String judul = cursor.getString(1);
                String mk = cursor.getString(2);
                long deadline = cursor.getLong(3);
                boolean selesai = cursor.getInt(4) == 1;
                list.add(new TugasItem(id, judul, mk, deadline, selesai));
            } while (cursor.moveToNext());
        }
        cursor.close();
        return list;
    }

    public void updateStatusTugas(int id, boolean selesai) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_TUGAS_SELESAI, selesai ? 1 : 0);
        db.update(TABLE_TUGAS, values, COL_TUGAS_ID + " = ?", new String[]{String.valueOf(id)});
    }

    public void hapusTugas(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_TUGAS, COL_TUGAS_ID + " = ?", new String[]{String.valueOf(id)});
    }
}
