package id.najlah.mentaritask;

import android.Manifest;
import android.app.AlarmManager;
import android.app.DatePickerDialog;
import android.app.PendingIntent;
import android.app.TimePickerDialog;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class TugasActivity extends AppCompatActivity {

    private static final int REQUEST_POST_NOTIFICATIONS = 201;

    private EditText etJudulTugas;
    private Spinner spMataKuliah;
    private TextView tvDeadlineTerpilih;
    private ListView lvTugas;

    private DatabaseHelper dbHelper;
    private Calendar deadlineCal;
    private boolean deadlineSudahDipilih = false;

    private List<String> namaMkList;
    private ArrayAdapter<String> mkSpinnerAdapter;

    private List<TugasItem> tugasItems;
    private List<String> tugasDisplayList;
    private ArrayAdapter<String> tugasListAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_tugas);

        dbHelper = new DatabaseHelper(this);
        deadlineCal = Calendar.getInstance();

        etJudulTugas = findViewById(R.id.etJudulTugas);
        spMataKuliah = findViewById(R.id.spMataKuliah);
        tvDeadlineTerpilih = findViewById(R.id.tvDeadlineTerpilih);
        lvTugas = findViewById(R.id.lvTugas);

        Button btnPilihTanggal = findViewById(R.id.btnPilihTanggal);
        Button btnPilihJam = findViewById(R.id.btnPilihJam);
        Button btnSimpanTugas = findViewById(R.id.btnSimpanTugas);

        mintaIzinNotifikasiJikaPerlu();
        siapkanSpinnerMataKuliah();
        siapkanListTugas();

        btnPilihTanggal.setOnClickListener(v -> tampilkanDatePicker());
        btnPilihJam.setOnClickListener(v -> tampilkanTimePicker());
        btnSimpanTugas.setOnClickListener(v -> simpanTugasDanAlarm());

        lvTugas.setOnItemClickListener((parent, view, position, id) -> {
            TugasItem item = tugasItems.get(position);
            boolean statusBaru = !item.isSelesai();
            dbHelper.updateStatusTugas(item.getId(), statusBaru);
            muatDaftarTugas();
            Toast.makeText(this,
                    statusBaru ? "Ditandai SELESAI" : "Ditandai BELUM SELESAI",
                    Toast.LENGTH_SHORT).show();
        });

        lvTugas.setOnItemLongClickListener((parent, view, position, id) -> {
            TugasItem item = tugasItems.get(position);
            new AlertDialog.Builder(this)
                    .setTitle("Hapus Tugas")
                    .setMessage("Hapus tugas \"" + item.getJudul() + "\"?")
                    .setPositiveButton("Hapus", (dialog, which) -> {
                        batalkanAlarm(item.getId());
                        dbHelper.hapusTugas(item.getId());
                        muatDaftarTugas();
                        Toast.makeText(this, "Tugas dihapus", Toast.LENGTH_SHORT).show();
                    })
                    .setNegativeButton("Batal", null)
                    .show();
            return true;
        });
    }

    private void mintaIzinNotifikasiJikaPerlu() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                    != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this,
                        new String[]{Manifest.permission.POST_NOTIFICATIONS},
                        REQUEST_POST_NOTIFICATIONS);
            }
        }
    }

    private void siapkanSpinnerMataKuliah() {
        namaMkList = new ArrayList<>();
        List<String> dariDb = dbHelper.ambilNamaMataKuliahSaja();
        if (dariDb.isEmpty()) {
            namaMkList.add("Umum (Tambah MK di menu Kelola Mata Kuliah)");
        } else {
            namaMkList.addAll(dariDb);
        }
        mkSpinnerAdapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, namaMkList);
        mkSpinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spMataKuliah.setAdapter(mkSpinnerAdapter);
    }

    private void siapkanListTugas() {
        tugasItems = new ArrayList<>();
        tugasDisplayList = new ArrayList<>();
        tugasListAdapter = new ArrayAdapter<>(this,
                android.R.layout.simple_list_item_1, tugasDisplayList);
        lvTugas.setAdapter(tugasListAdapter);
        muatDaftarTugas();
    }

    private void tampilkanDatePicker() {
        DatePickerDialog dialog = new DatePickerDialog(
                this,
                (view, year, month, dayOfMonth) -> {
                    deadlineCal.set(Calendar.YEAR, year);
                    deadlineCal.set(Calendar.MONTH, month);
                    deadlineCal.set(Calendar.DAY_OF_MONTH, dayOfMonth);
                    deadlineSudahDipilih = true;
                    perbaruiLabelDeadline();
                },
                deadlineCal.get(Calendar.YEAR),
                deadlineCal.get(Calendar.MONTH),
                deadlineCal.get(Calendar.DAY_OF_MONTH)
        );
        dialog.show();
    }

    private void tampilkanTimePicker() {
        TimePickerDialog dialog = new TimePickerDialog(
                this,
                (view, hourOfDay, minute) -> {
                    deadlineCal.set(Calendar.HOUR_OF_DAY, hourOfDay);
                    deadlineCal.set(Calendar.MINUTE, minute);
                    deadlineCal.set(Calendar.SECOND, 0);
                    deadlineSudahDipilih = true;
                    perbaruiLabelDeadline();
                },
                deadlineCal.get(Calendar.HOUR_OF_DAY),
                deadlineCal.get(Calendar.MINUTE),
                true
        );
        dialog.show();
    }

    private void perbaruiLabelDeadline() {
        SimpleDateFormat sdf = new SimpleDateFormat("dd MMM yyyy, HH:mm", new Locale("id", "ID"));
        tvDeadlineTerpilih.setText("Deadline: " + sdf.format(deadlineCal.getTime()));
    }

    private void simpanTugasDanAlarm() {
        String judul = etJudulTugas.getText().toString().trim();
        if (judul.isEmpty()) {
            Toast.makeText(this, "Judul tugas wajib diisi", Toast.LENGTH_SHORT).show();
            return;
        }

        if (!deadlineSudahDipilih) {
            deadlineCal.setTimeInMillis(System.currentTimeMillis() + 3600_000L);
        }

        String mkTerpilih = spMataKuliah.getSelectedItem() != null
                ? spMataKuliah.getSelectedItem().toString()
                : "Umum";

        long deadlineMillis = deadlineCal.getTimeInMillis();
        long rowId = dbHelper.tambahTugas(judul, mkTerpilih, deadlineMillis, false);

        if (rowId != -1) {
            int alarmId = (int) rowId;
            jadwalkanAlarm(alarmId, judul, mkTerpilih, deadlineMillis);

            etJudulTugas.setText("");
            deadlineSudahDipilih = false;
            tvDeadlineTerpilih.setText("Deadline belum dipilih");
            muatDaftarTugas();
            Toast.makeText(this, "Tugas disimpan & alarm dijadwalkan", Toast.LENGTH_SHORT).show();
        }
    }

    private void jadwalkanAlarm(int alarmId, String judulTugas, String mataKuliah, long waktuMillis) {
        AlarmManager alarmManager = (AlarmManager) getSystemService(Context.ALARM_SERVICE);
        if (alarmManager == null) return;

        Intent intent = new Intent(this, AlarmReceiver.class);
        intent.putExtra("judul_tugas", judulTugas);
        intent.putExtra("mata_kuliah", mataKuliah);
        intent.putExtra("notif_id", alarmId);

        PendingIntent pendingIntent = PendingIntent.getBroadcast(
                this,
                alarmId,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        long triggerAt = Math.max(waktuMillis, System.currentTimeMillis() + 5000L);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && !alarmManager.canScheduleExactAlarms()) {
            alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pendingIntent);
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pendingIntent);
        } else {
            alarmManager.setExact(AlarmManager.RTC_WAKEUP, triggerAt, pendingIntent);
        }
    }

    private void batalkanAlarm(int alarmId) {
        AlarmManager alarmManager = (AlarmManager) getSystemService(Context.ALARM_SERVICE);
        if (alarmManager == null) return;

        Intent intent = new Intent(this, AlarmReceiver.class);
        PendingIntent pendingIntent = PendingIntent.getBroadcast(
                this,
                alarmId,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );
        alarmManager.cancel(pendingIntent);
    }

    private void muatDaftarTugas() {
        tugasItems.clear();
        tugasDisplayList.clear();

        tugasItems.addAll(dbHelper.ambilSemuaTugas());
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm", new Locale("id", "ID"));

        for (TugasItem item : tugasItems) {
            String statusLabel = item.isSelesai() ? "[SELESAI]" : "[BELUM SELESAI]";
            String tgl = sdf.format(new Date(item.getDeadlineMillis()));
            tugasDisplayList.add(statusLabel + " " + item.getJudul()
                    + "\nMK: " + item.getMataKuliah() + " • Deadline: " + tgl);
        }

        tugasListAdapter.notifyDataSetChanged();
    }
}