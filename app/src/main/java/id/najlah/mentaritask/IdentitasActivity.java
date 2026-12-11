package id.najlah.mentaritask;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class IdentitasActivity extends AppCompatActivity {

    private EditText etNama, etNim, etProdi, etSemester;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_identitas);

        etNama = findViewById(R.id.etNama);
        etNim = findViewById(R.id.etNim);
        etProdi = findViewById(R.id.etProdi);
        etSemester = findViewById(R.id.etSemester);
        Button btnSimpan = findViewById(R.id.btnSimpanIdentitas);

        muatDataTersimpan();

        btnSimpan.setOnClickListener(v -> simpanData());
    }

    private void muatDataTersimpan() {
        SharedPreferences prefs = getSharedPreferences(MainActivity.PREF_MAHASISWA, MODE_PRIVATE);
        etNama.setText(prefs.getString("nama", ""));
        etNim.setText(prefs.getString("nim", ""));
        etProdi.setText(prefs.getString("prodi", ""));
        etSemester.setText(prefs.getString("semester", ""));
    }

    private void simpanData() {
        String nama = etNama.getText().toString().trim();
        String nim = etNim.getText().toString().trim();
        String prodi = etProdi.getText().toString().trim();
        String semester = etSemester.getText().toString().trim();

        if (nama.isEmpty() || nim.isEmpty()) {
            Toast.makeText(this, "Nama dan NIM wajib diisi", Toast.LENGTH_SHORT).show();
            return;
        }

        SharedPreferences prefs = getSharedPreferences(MainActivity.PREF_MAHASISWA, MODE_PRIVATE);
        prefs.edit()
                .putString("nama", nama)
                .putString("nim", nim)
                .putString("prodi", prodi)
                .putString("semester", semester)
                .apply();

        Toast.makeText(this, "Identitas mahasiswa berhasil disimpan", Toast.LENGTH_SHORT).show();
        finish();
    }
}