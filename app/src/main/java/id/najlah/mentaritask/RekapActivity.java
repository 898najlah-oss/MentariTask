package id.najlah.mentaritask;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class RekapActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_rekap);

        TextView tvRingkasan = findViewById(R.id.tvRingkasanRekap);
        ListView lvRekap = findViewById(R.id.lvRekapTugas);

        DatabaseHelper dbHelper = new DatabaseHelper(this);
        List<TugasItem> semuaTugas = dbHelper.ambilSemuaTugas();

        long sekarang = System.currentTimeMillis();
        long tujuhHariLalu = sekarang - (7L * 24 * 60 * 60 * 1000);

        int selesai = 0;
        int belumSelesai = 0;
        List<String> barisRekap = new ArrayList<>();
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM HH:mm", new Locale("id", "ID"));

        for (TugasItem item : semuaTugas) {
            if (item.getDeadlineMillis() >= tujuhHariLalu) {
                if (item.isSelesai()) {
                    selesai++;
                } else {
                    belumSelesai++;
                }
                String status = item.isSelesai() ? "Selesai" : "Belum Selesai";
                barisRekap.add(status + " - " + item.getJudul()
                        + " (" + item.getMataKuliah() + ", " + sdf.format(new Date(item.getDeadlineMillis())) + ")");
            }
        }

        int total = selesai + belumSelesai;
        tvRingkasan.setText("Selesai: " + selesai + " | Belum Selesai: " + belumSelesai + " | Total: " + total);

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this, android.R.layout.simple_list_item_1, barisRekap);
        lvRekap.setAdapter(adapter);
    }
}