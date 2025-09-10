package com.example.lytacrud;

import android.app.DatePickerDialog;
import android.database.Cursor;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

public class EditDataActivity extends AppCompatActivity {
    private EditText etNama, etEmail, etAlamat, etTanggalLahir, etNomorHp, etNamaOrangTua, etCitaCita, etHobi;
    private RadioGroup rgJenisKelamin;
    private Spinner spAgama;
    private Button btnUpdate;
    private Calendar calendar;
    private DatabaseHelper databaseHelper;
    private int dataId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_data);

        dataId = getIntent().getIntExtra("DATA_ID", -1);
        databaseHelper = new DatabaseHelper(this);

        initViews();
        setupSpinner();
        setupDatePicker();
        loadData();

        btnUpdate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                updateData();
            }
        });
    }

    private void initViews() {
        etNama = findViewById(R.id.etNama);
        etEmail = findViewById(R.id.etEmail);
        etAlamat = findViewById(R.id.etAlamat);
        rgJenisKelamin = findViewById(R.id.rgJenisKelamin);
        etTanggalLahir = findViewById(R.id.etTanggalLahir);
        etNomorHp = findViewById(R.id.etNomorHp);
        etNamaOrangTua = findViewById(R.id.etNamaOrangTua);
        spAgama = findViewById(R.id.spAgama);
        etCitaCita = findViewById(R.id.etCitaCita);
        etHobi = findViewById(R.id.etHobi);
        btnUpdate = findViewById(R.id.btnUpdate);
    }

    private void setupSpinner() {
        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(this,
                R.array.agama_list, android.R.layout.simple_spinner_item);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spAgama.setAdapter(adapter);
    }

    private void setupDatePicker() {
        calendar = Calendar.getInstance();

        final DatePickerDialog.OnDateSetListener date = new DatePickerDialog.OnDateSetListener() {
            @Override
            public void onDateSet(DatePicker view, int year, int monthOfYear, int dayOfMonth) {
                calendar.set(Calendar.YEAR, year);
                calendar.set(Calendar.MONTH, monthOfYear);
                calendar.set(Calendar.DAY_OF_MONTH, dayOfMonth);
                updateLabel();
            }
        };

        etTanggalLahir.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                new DatePickerDialog(EditDataActivity.this, date,
                        calendar.get(Calendar.YEAR),
                        calendar.get(Calendar.MONTH),
                        calendar.get(Calendar.DAY_OF_MONTH)).show();
            }
        });
    }

    private void updateLabel() {
        String format = "dd/MM/yyyy";
        SimpleDateFormat sdf = new SimpleDateFormat(format, Locale.US);
        etTanggalLahir.setText(sdf.format(calendar.getTime()));
    }

    private void loadData() {
        Cursor cursor = databaseHelper.getDataById(dataId);

        if (cursor != null && cursor.moveToFirst()) {
            etNama.setText(cursor.getString(cursor.getColumnIndexOrThrow("nama")));
            etEmail.setText(cursor.getString(cursor.getColumnIndexOrThrow("email")));
            etAlamat.setText(cursor.getString(cursor.getColumnIndexOrThrow("alamat")));

            String jenisKelamin = cursor.getString(cursor.getColumnIndexOrThrow("jenis_kelamin"));
            if (jenisKelamin.equals("Laki-laki")) {
                rgJenisKelamin.check(R.id.rbLaki);
            } else {
                rgJenisKelamin.check(R.id.rbPerempuan);
            }

            etTanggalLahir.setText(cursor.getString(cursor.getColumnIndexOrThrow("tanggal_lahir")));
            etNomorHp.setText(cursor.getString(cursor.getColumnIndexOrThrow("nomor_hp")));
            etNamaOrangTua.setText(cursor.getString(cursor.getColumnIndexOrThrow("nama_orang_tua")));

            String agama = cursor.getString(cursor.getColumnIndexOrThrow("agama"));
            for (int i = 0; i < spAgama.getCount(); i++) {
                if (spAgama.getItemAtPosition(i).toString().equals(agama)) {
                    spAgama.setSelection(i);
                    break;
                }
            }

            etCitaCita.setText(cursor.getString(cursor.getColumnIndexOrThrow("cita_cita")));
            etHobi.setText(cursor.getString(cursor.getColumnIndexOrThrow("hobi")));

            cursor.close();
        }
    }

    private void updateData() {
        String nama = etNama.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String alamat = etAlamat.getText().toString().trim();

        int selectedId = rgJenisKelamin.getCheckedRadioButtonId();
        RadioButton radioButton = findViewById(selectedId);
        String jenisKelamin = radioButton != null ? radioButton.getText().toString() : "";

        String tanggalLahir = etTanggalLahir.getText().toString().trim();
        String nomorHp = etNomorHp.getText().toString().trim();
        String namaOrangTua = etNamaOrangTua.getText().toString().trim();
        String agama = spAgama.getSelectedItem().toString();
        String citaCita = etCitaCita.getText().toString().trim();
        String hobi = etHobi.getText().toString().trim();

        // Validasi
        if (nama.isEmpty() || email.isEmpty() || alamat.isEmpty() || jenisKelamin.isEmpty() ||
                tanggalLahir.isEmpty() || nomorHp.isEmpty() || namaOrangTua.isEmpty() ||
                agama.isEmpty() || citaCita.isEmpty() || hobi.isEmpty()) {
            Toast.makeText(this, "Semua field harus diisi", Toast.LENGTH_SHORT).show();
            return;
        }

        if (databaseHelper.updateData(dataId, nama, email, alamat, jenisKelamin, tanggalLahir,
                nomorHp, namaOrangTua, agama, citaCita, hobi)) {
            Toast.makeText(this, "Data berhasil diupdate", Toast.LENGTH_SHORT).show();
            finish();
        } else {
            Toast.makeText(this, "Gagal mengupdate data", Toast.LENGTH_SHORT).show();
        }
    }
}