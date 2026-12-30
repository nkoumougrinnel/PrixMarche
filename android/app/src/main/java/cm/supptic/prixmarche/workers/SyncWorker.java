package cm.supptic.prixmarche.workers;

import android.content.Context;
import android.database.Cursor;

import cm.supptic.prixmarche.data.DatabaseHelper;

public class SyncWorker {

    public static void syncPendingRecords(Context context) {
        DatabaseHelper dbHelper = new DatabaseHelper(context);
        Cursor cursor = dbHelper.getRelevesEnAttente();

        try {
            if (cursor != null && cursor.moveToFirst()) {
                int idIndex = cursor.getColumnIndex("id");
                int produitIndex = cursor.getColumnIndex("produit");
                int marcheIndex = cursor.getColumnIndex("marche");
                int prixIndex = cursor.getColumnIndex("prix_fcfa");

                do {
                    long id = cursor.getLong(idIndex);
                    String produit = cursor.getString(produitIndex);
                    String marche = cursor.getString(marcheIndex);
                    int prix = cursor.getInt(prixIndex);

                    // Simulation d'envoi réseau des relevés en attente (Mode hors ligne)
                    boolean sentSuccessfully = true; 

                    if (sentSuccessfully) {
                        dbHelper.deleteReleveEnAttente(id);
                    }
                } while (cursor.moveToNext());
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if (cursor != null) {
                cursor.close();
            }
        }
    }
}
