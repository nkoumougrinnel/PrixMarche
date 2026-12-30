package cm.supptic.prixmarche;

import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

import cm.supptic.prixmarche.data.DatabaseHelper;

public class MainActivity extends AppCompatActivity {

    private Spinner spinnerMarche, spinnerUnite;
    private EditText editPrix;
    private Button btnEnregistrer;
    private DatabaseHelper databaseHelper;

    private String selectedProduitId = "tomate";
    private final String[] marchesNoms = {"Mokolo", "Mfoundi", "Essos"};
    private final String[] marchesIds = {"mokolo", "mfoundi", "essos"};
    private final String[] unites = {"le kg", "le litre", "le régime"};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_saisie);

        databaseHelper = new DatabaseHelper(this);

        spinnerMarche = findViewById(R.id.spinnerMarche);
        spinnerUnite = findViewById(R.id.spinnerUnite);
        editPrix = findViewById(R.id.editPrix);
        btnEnregistrer = findViewById(R.id.btnEnregistrer);

        ArrayAdapter<String> adapterMarche = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, marchesNoms);
        adapterMarche.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerMarche.setAdapter(adapterMarche);

        ArrayAdapter<String> adapterUnite = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, unites);
        adapterUnite.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerUnite.setAdapter(adapterUnite);

        btnEnregistrer.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String prixStr = editPrix.getText().toString().trim();

                if (prixStr.isEmpty()) {
                    Toast.makeText(MainActivity.this, "Veuillez entrer un prix", Toast.LENGTH_SHORT).show();
                    return;
                }

                int marcheIndex = spinnerMarche.getSelectedItemPosition();
                String marcheId = marchesIds[marcheIndex];
                int prixFcfa = Integer.parseInt(prixStr);
                String unite = spinnerUnite.getSelectedItem().toString();

                String semaine = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());
                String dateSaisie = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(new Date());

                long result = databaseHelper.insertReleveEnAttente(
                        semaine,
                        selectedProduitId,
                        marcheId,
                        prixFcfa,
                        unite,
                        "Yaya",
                        dateSaisie
                );

                if (result != -1) {
                    Toast.makeText(MainActivity.this, "Relevé enregistré hors ligne avec succès !", Toast.LENGTH_LONG).show();
                    editPrix.setText("");
                } else {
                    Toast.makeText(MainActivity.this, "Erreur lors de l'enregistrement", Toast.LENGTH_SHORT).show();
                }
            }
        });
    }
}
