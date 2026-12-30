package cm.supptic.prixmarche.workers;

import android.content.Context;
import android.database.Cursor;

import cm.supptic.prixmarche.data.DatabaseHelper;
import cm.supptic.prixmarche.utils.NotificationHelper;

public class AlertWorker {

    public static void checkAlerts(Context context) {
        DatabaseHelper dbHelper = new DatabaseHelper(context);
        Cursor cursor = dbHelper.getSeuilsActifs();

        try {
            if (cursor != null && cursor.moveToFirst()) {
                int produitIndex = cursor.getColumnIndex("produit");
                int marcheIndex = cursor.getColumnIndex("marche");
                int sensIndex = cursor.getColumnIndex("sens");
                int montantIndex = cursor.getColumnIndex("montant");

                do {
                    String produit = cursor.getString(produitIndex);
                    String marche = cursor.getString(marcheIndex);
                    String sens = cursor.getString(sensIndex);
                    int montant = cursor.getInt(montantIndex);

                    // Logique de vérification des seuils
                    boolean seuilFranchi = false; 

                    if (seuilFranchi) {
                        NotificationHelper.showNotification(
                                context,
                                "Alerte PrixMarché : " + produit,
                                "Le prix sur le marché de " + marche + " a atteint " + montant + " FCFA (" + sens + ")."
                        );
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
