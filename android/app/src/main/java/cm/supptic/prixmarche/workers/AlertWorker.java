package cm.supptic.prixmarche.workers;

import android.content.Context;
import android.database.Cursor;

import androidx.annotation.NonNull;
import androidx.work.Worker;
import androidx.work.WorkerParameters;

import cm.supptic.prixmarche.data.DatabaseHelper;
import cm.supptic.prixmarche.utils.NotificationHelper;

public class AlertWorker extends Worker {

    public AlertWorker(@NonNull Context context, @NonNull WorkerParameters workerParams) {
        super(context, workerParams);
    }

    @NonNull
    @Override
    public Result doWork() {
        DatabaseHelper dbHelper = new DatabaseHelper(getApplicationContext());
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

                    // Vérification du prix actuel (simulée ou récupérée depuis la base locale)
                    // Si le seuil est franchi, on déclenche une notification locale
                    boolean seuilFranchi = false; // Logique de vérification

                    if (seuilFranchi) {
                        NotificationHelper.showNotification(
                                getApplicationContext(),
                                "Alerte PrixMarché : " + produit,
                                "Le prix sur le marché de " + marche + " a atteint " + montant + " FCFA (" + sens + ")."
                        );
                    }
                } while (cursor.moveToNext());
            }
            return Result.success();
        } catch (Exception e) {
            return Result.failure();
        } finally {
            if (cursor != null) {
                cursor.close();
            }
        }
    }
}
