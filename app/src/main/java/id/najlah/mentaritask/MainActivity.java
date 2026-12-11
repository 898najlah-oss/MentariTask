package id.najlah.mentaritask;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    public static final String PREF_MAHASISWA = "MentariTaskMahasiswaPref";

    private TextView tvMahasiswaInfo;
    private TextView tvRekapSingkat;
    private DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        dbHelper = new DatabaseHelper(this);
        tvMahasiswaInfo = findViewById(R.id.tvMahasiswaInfo);
        tvRekapSingkat = findViewById(R.id.tvRekapSingkat);

        Button btnIdentitas = findViewById(R.id.btnIdentitas);
        Button btnMataKuliah = findViewById(R.id.btnMataKuliah);
        Button btnTugas = findViewById(R.id.btnTugas);
        Button btnRekap = findViewById(R.id.btnRekap);

        btnIdentitas.setOnClickListener(v ->
                startActivity(new Intent(this, IdentitasActivity.class)));

        btnMataKuliah.setOnClickListener(v ->
                startActivity(new Intent(this, MataKuliahActivity.class)));

        btnTugas.setOnClickListener(v ->
                startActivity(new Intent(this, TugasActivity.class)));

        btnRekap.setOnClickListener(v ->
                startActivity(new Intent(this, RekapActivity.class)));

        muatRingkasanBeranda();
    }

    @Override
    protected void onResume() {
        super.onResume();
        muatRingkasanBeranda();
    }

    private void muatRingkasanBeranda() {
        SharedPreferences prefs = getSharedPreferences(PREF_MAHASISWA, MODE_PRIVATE);
        String nama = prefs.getString("nama", "");
        String nim = prefs.getString("nim", "");
        String prodi = prefs.getString("prodi", "");

        if (nama.isEmpty() && nim.isEmpty()) {
            tvMahasiswaInfo.setText("Mahasiswa UNPAM • Ketuk 'Identitas Mahasiswa' untuk melengkapi");
        } else {
            String info = nama;
            if (!nim.isEmpty()) {
                info += " (" + nim + ")";
            }
            if (!prodi.isEmpty()) {
                info += " • " + prodi;
            }
            tvMahasiswaInfo.setText(info);
        }

        long sekarang = System.currentTimeMillis();
        long tujuhHariLalu = sekarang - (7L * 24 * 60 * 60 * 1000);

        int selesai = 0;
        int belumSelesai = 0;
        for (TugasItem item : dbHelper.ambilSemuaTugas()) {
            if (item.getDeadlineMillis() >= tujuhHariLalu) {
                if (item.isSelesai()) {
                    selesai++;
                } else {
                    belumSelesai++;
                }
            }
        }

        tvRekapSingkat.setText("Rekap Minggu Ini: Selesai " + selesai + " | Belum Selesai " + belumSelesai);
    }
}