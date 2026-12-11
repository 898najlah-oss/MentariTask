package id.najlah.mentaritask;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.List;

public class MataKuliahActivity extends AppCompatActivity {

    private EditText etNamaMk, etKodeMk, etDosenMk;
    private ListView lvMataKuliah;
    private DatabaseHelper dbHelper;
    private ArrayList<String> mkList;
    private ArrayAdapter<String> mkAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_mata_kuliah);

        dbHelper = new DatabaseHelper(this);
        etNamaMk = findViewById(R.id.etNamaMk);
        etKodeMk = findViewById(R.id.etKodeMk);
        etDosenMk = findViewById(R.id.etDosenMk);
        lvMataKuliah = findViewById(R.id.lvMataKuliah);
        Button btnTambah = findViewById(R.id.btnTambahMk);

        mkList = new ArrayList<>();
        mkAdapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, mkList);
        lvMataKuliah.setAdapter(mkAdapter);

        muatMataKuliah();

        btnTambah.setOnClickListener(v -> tambahMk());

        lvMataKuliah.setOnItemLongClickListener((parent, view, position, id) -> {
            String itemTerpilih = mkList.get(position);
            String namaMk = itemTerpilih.split(" \\[| - ")[0].trim();
            new AlertDialog.Builder(this)
                    .setTitle("Hapus Mata Kuliah")
                    .setMessage("Hapus \"" + namaMk + "\"?")
                    .setPositiveButton("Hapus", (dialog, which) -> {
                        dbHelper.hapusMataKuliahBerdasarkanNama(namaMk);
                        muatMataKuliah();
                        Toast.makeText(this, "Mata kuliah dihapus", Toast.LENGTH_SHORT).show();
                    })
                    .setNegativeButton("Batal", null)
                    .show();
            return true;
        });
    }

    private void tambahMk() {
        String nama = etNamaMk.getText().toString().trim();
        String kode = etKodeMk.getText().toString().trim();
        String dosen = etDosenMk.getText().toString().trim();

        if (nama.isEmpty()) {
            Toast.makeText(this, "Nama mata kuliah wajib diisi", Toast.LENGTH_SHORT).show();
            return;
        }

        long id = dbHelper.tambahMataKuliah(nama, kode, dosen);
        if (id != -1) {
            etNamaMk.setText("");
            etKodeMk.setText("");
            etDosenMk.setText("");
            muatMataKuliah();
            Toast.makeText(this, "Mata kuliah ditambahkan", Toast.LENGTH_SHORT).show();
        }
    }

    private void muatMataKuliah() {
        mkList.clear();
        List<String> data = dbHelper.ambilSemuaMataKuliahLabel();
        mkList.addAll(data);
        mkAdapter.notifyDataSetChanged();
    }
}