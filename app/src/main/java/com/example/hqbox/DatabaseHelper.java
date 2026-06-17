package com.example.hqbox;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DatabaseHelper extends SQLiteOpenHelper {

        private static final String DATABASE_NAME = "Leituras.db";
        private static final int DATABASE_VERSION = 1;
        private static final String TABLE_NAME = "livros_hqs";

        public DatabaseHelper(Context context) {
            super(context, DATABASE_NAME, null, DATABASE_VERSION);
        }

        @Override
        public void onCreate(SQLiteDatabase db) {
            // Criação da tabela (muito parecido com MySQL)
            String createTable = "CREATE TABLE " + TABLE_NAME + " (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "titulo TEXT, " +
                    "tipo TEXT, " + // Livro ou HQ
                    "nota INTEGER, " +
                    "resenha TEXT)";
            db.execSQL(createTable);
        }

        @Override
        public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
            db.execSQL("DROP TABLE IF EXISTS " + TABLE_NAME);
            onCreate(db);
        }

        // Método para inserir uma leitura
        public boolean inserirLeitura(String titulo, String tipo, int nota, String resenha) {
            SQLiteDatabase db = this.getWritableDatabase();
            ContentValues contentValues = new ContentValues();
            contentValues.put("titulo", titulo);
            contentValues.put("tipo", tipo);
            contentValues.put("nota", nota);
            contentValues.put("resenha", resenha);

            long resultado = db.insert(TABLE_NAME, null, contentValues);
            return resultado != -1; // Retorna true se deu certo

        }
    public Cursor obterTodasLeituras() {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT * FROM " + TABLE_NAME + " ORDER BY id DESC", null);
    }
    }




