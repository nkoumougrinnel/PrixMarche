package cm.supptic.prixmarche.data;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "prixmarche.db";
    private static final int DATABASE_VERSION = 1;

    // Tables
    public static final String TABLE_PRIX = "prix";
    public static final String TABLE_PREVISION = "prevision";
    public static final String TABLE_SEUIL = "seuil";
    public static final String TABLE_RELEVE_EN_ATTENTE = "releve_en_attente";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        // Table prix
        db.execSQL("CREATE TABLE " + TABLE_PRIX + " (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "semaine TEXT, " +
                "produit TEXT, " +
                "marche TEXT, " +
                "prix_fcfa INTEGER, " +
                "unite TEXT, " +
                "source TEXT)");

        // Table prevision
        db.execSQL("CREATE TABLE " + TABLE_PREVISION + " (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "produit TEXT, " +
                "marche TEXT, " +
                "semaine_cible TEXT, " +
                "prix_prevu INTEGER, " +
                "mae INTEGER, " +
                "tendance TEXT)");

        // Table seuil (Alertes)
        db.execSQL("CREATE TABLE " + TABLE_SEUIL + " (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "produit TEXT, " +
                "marche TEXT, " +
                "sens TEXT, " + // 'hausse' ou 'baisse'
                "montant INTEGER, " +
                "actif INTEGER)"); // 1 = actif, 0 = inactif

        // Table releve_en_attente (Mode hors ligne)
        db.execSQL("CREATE TABLE " + TABLE_RELEVE_EN_ATTENTE + " (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "semaine TEXT, " +
                "produit TEXT, " +
                "marche TEXT, " +
                "prix_fcfa INTEGER, " +
                "unite TEXT, " +
                "auteur TEXT, " +
                "date_saisie TEXT)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_PRIX);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_PREVISION);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_SEUIL);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_RELEVE_EN_ATTENTE);
        onCreate(db);
    }

    // Gestion des relevés en attente (Hors ligne)
    public long insertReleveEnAttente(String semaine, String produit, String marche, int prixFcfa, String unite, String auteur, String dateSaisie) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("semaine", semaine);
        values.put("produit", produit);
        values.put("marche", marche);
        values.put("prix_fcfa", prixFcfa);
        values.put("unite", unite);
        values.put("auteur", auteur);
        values.put("date_saisie", dateSaisie);
        return db.insert(TABLE_RELEVE_EN_ATTENTE, null, values);
    }

    public Cursor getRelevesEnAttente() {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT * FROM " + TABLE_RELEVE_EN_ATTENTE, null);
    }

    public void deleteReleveEnAttente(long id) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_RELEVE_EN_ATTENTE, "id = ?", new String[]{String.valueOf(id)});
    }

    // Gestion des seuils d'alerte
    public long insertSeuil(String produit, String marche, String sens, int montant) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("produit", produit);
        values.put("marche", marche);
        values.put("sens", sens);
        values.put("montant", montant);
        values.put("actif", 1);
        return db.insert(TABLE_SEUIL, null, values);
    }

    public Cursor getSeuilsActifs() {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT * FROM " + TABLE_SEUIL + " WHERE actif = 1", null);
    }
}
