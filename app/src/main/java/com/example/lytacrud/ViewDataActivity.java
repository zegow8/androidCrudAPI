package com.example.lytacrud;

import android.database.Cursor;
import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class ViewDataActivity extends AppCompatActivity {
    private TextView tvNama, tvEmail, tvAlamat, tvJenisKelamin, tvTanggalLahir,
            tvNomorHp, tvNamaOrangTua, tvAgama, tvCitaCita, tvHobi;

    private DatabaseHelper databaseHelper;
    private int dataId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_view_data);

        dataId = getIntent().getIntExtra("DATA_ID", -1);
        databaseHelper = new DatabaseHelper(this);

        initViews();
        loadData();
    }

    private void initViews() {
        tvNama = findViewById(R.id.tvNama);
        tvEmail = findViewById(R.id.tvEmail);
        tvAlamat = findViewById(R.id.tvAlamat);
        tvJenisKelamin = findViewById(R.id.tvJenisKelamin);
        tvTanggalLahir = findViewById(R.id.tvTanggalLahir);
        tvNomorHp = findViewById(R.id.tvNomorHp);
        tvNamaOrangTua = findViewById(R.id.tvNamaOrangTua);
        tvAgama = findViewById(R.id.tvAgama);
        tvCitaCita = findViewById(R.id.tvCitaCita);
        tvHobi = findViewById(R.id.tvHobi);
    }

    private void loadData() {
        Cursor cursor = databaseHelper.getDataById(dataId);

        if (cursor != null && cursor.moveToFirst()) {
            tvNama.setText(cursor.getString(cursor.getColumnIndexOrThrow("nama")));
            tvEmail.setText(cursor.getString(cursor.getColumnIndexOrThrow("email")));
            tvAlamat.setText(cursor.getString(cursor.getColumnIndexOrThrow("alamat")));
            tvJenisKelamin.setText(cursor.getString(cursor.getColumnIndexOrThrow("jenis_kelamin")));
            tvTanggalLahir.setText(cursor.getString(cursor.getColumnIndexOrThrow("tanggal_lahir")));
            tvNomorHp.setText(cursor.getString(cursor.getColumnIndexOrThrow("nomor_hp")));
            tvNamaOrangTua.setText(cursor.getString(cursor.getColumnIndexOrThrow("nama_orang_tua")));
            tvAgama.setText(cursor.getString(cursor.getColumnIndexOrThrow("agama")));
            tvCitaCita.setText(cursor.getString(cursor.getColumnIndexOrThrow("cita_cita")));
            tvHobi.setText(cursor.getString(cursor.getColumnIndexOrThrow("hobi")));

            cursor.close();
        }
    }
}