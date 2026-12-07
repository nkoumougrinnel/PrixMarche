package cm.supptic.prixmarche.workers;

import android.content.Context;
import android.database.Cursor;

import androidx.annotation.NonNull;
import androidx.work.Worker;
import androidx.work.WorkerParameters;

import cm.supptic.prixmarche.data.DatabaseHelper;

public class SyncWorker extends Worker {

    public SyncWorker(@NonNull Context context, @NonNull WorkerParameters workerParams) {
        super(context, workerParams);
    }

    @NonNull
    @Override
    public Result doWork() {
        DatabaseHelper dbHelper = new DatabaseHelper(getApplicationContext());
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

                    // Simulation d'envoi réseau vers l'API Flask (/prices)
                    // En production, utiliser Retrofit ici.
                    boolean sentSuccessfully = true; 

                    if (sentSuccessfully) {
                        dbHelper.deleteReleveEnAttente(id);
                    }
                } while (cursor.moveToNext());
            }
            return Result.success();
        } catch (Exception e) {
            return Result.retry();
        } finally {
            if (cursor != null) {
                cursor.close();
            }
        }
    }
}
