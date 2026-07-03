package com.example.pratica5.database;
import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "CheckinLocais.db";
    private static final int DATABASE_VERSION = 1;

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String createTableCategoria = "CREATE TABLE Categoria (idCategoria INTEGER PRIMARY KEY AUTOINCREMENT, nome TEXT NOT NULL);";
        String createTableCheckin = "CREATE TABLE Checkin (Local TEXT PRIMARY KEY, qtdVisitas INTEGER NOT NULL, cat INTEGER NOT NULL, latitude TEXT NOT NULL, longitude TEXT NOT NULL, CONSTRAINT fkey0 FOREIGN KEY (cat) REFERENCES Categoria (idCategoria));";

        db.execSQL(createTableCategoria);
        db.execSQL(createTableCheckin);

        // categorias padrão
        db.execSQL("INSERT INTO Categoria (nome) VALUES ('Restaurante');");
        db.execSQL("INSERT INTO Categoria (nome) VALUES ('Bar');");
        db.execSQL("INSERT INTO Categoria (nome) VALUES ('Cinema');");
        db.execSQL("INSERT INTO Categoria (nome) VALUES ('Universidade');");
        db.execSQL("INSERT INTO Categoria (nome) VALUES ('Estádio');");
        db.execSQL("INSERT INTO Categoria (nome) VALUES ('Parque');");
        db.execSQL("INSERT INTO Categoria (nome) VALUES ('Outros');");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS Checkin");
        db.execSQL("DROP TABLE IF EXISTS Categoria");
        onCreate(db);
    }

    public void inserirOuAtualizarCheckin(String local, int catId, String lat, String lng) {
        SQLiteDatabase db = this.getWritableDatabase();

        // verifica se o local ja existe no banco
        Cursor cursor = db.rawQuery("SELECT qtdVisitas FROM Checkin WHERE Local = ?", new String[]{local});

        if (cursor.moveToFirst()) {
            // ja existe, atualiza apenas a quantidade de visitas
            int visitasAtuais = cursor.getInt(0);
            ContentValues values = new ContentValues();
            values.put("qtdVisitas", visitasAtuais + 1);
            db.update("Checkin", values, "Local = ?", new String[]{local});
        } else {
            // senão existe, cria um novo registro com qtdVisitas = 1
            ContentValues values = new ContentValues();
            values.put("Local", local);
            values.put("qtdVisitas", 1);
            values.put("cat", catId);
            values.put("latitude", lat);
            values.put("longitude", lng);
            db.insert("Checkin", null, values);
        }
        cursor.close();
    }

    public Cursor buscarCategorias() {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT idCategoria as _id, nome FROM Categoria ORDER BY idCategoria ASC", null);
    }

    public Cursor buscarTodosCheckins() {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT c.Local, c.qtdVisitas, c.latitude, c.longitude, cat.nome AS nomeCategoria " +
                "FROM Checkin c INNER JOIN Categoria cat ON c.cat = cat.idCategoria", null);
    }

    public Cursor buscarRelatorioMaisVisitados() {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT Local, qtdVisitas FROM Checkin ORDER BY qtdVisitas DESC", null);
    }

    public void deletarCheckin(String local) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete("Checkin", "Local = ?", new String[]{local});
    }
}