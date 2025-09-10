package com.example.lytacrud;

import android.content.DialogInterface;
import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ListView;
import android.widget.SimpleCursorAdapter;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {
    private ListView listView;
    private TextView tvEmpty;
    private DatabaseHelper databaseHelper;
    private SimpleCursorAdapter adapter;
    private int userId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Get userId from
        userId = getIntent().getIntExtra("USER_ID", -1);

        databaseHelper = new DatabaseHelper(this);
        listView = findViewById(R.id.listView);
        tvEmpty = findViewById(R.id.tvEmpty);

        // Setup list view
        setupListView();

        // Setup click listener for items
        listView.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                Cursor cursor = (Cursor) adapter.getItem(position);
                int dataId = cursor.getInt(cursor.getColumnIndexOrThrow("data_id"));
                String nama = cursor.getString(cursor.getColumnIndexOrThrow("nama"));

                // Show options dialog
                showOptionsDialog(dataId, nama);
            }
        });
    }

    private void setupListView() {
        Cursor cursor = databaseHelper.getAllData(userId);

        String[] from = new String[]{"nama", "email", "alamat"};
        int[] to = new int[]{R.id.tvNama, R.id.tvEmail, R.id.tvAlamat};

        adapter = new SimpleCursorAdapter(this, R.layout.list_item, cursor, from, to, 0);
        listView.setAdapter(adapter);

        // Show empty view if no data
        if (cursor.getCount() == 0) {
            tvEmpty.setVisibility(View.VISIBLE);
            listView.setVisibility(View.GONE);
        } else {
            tvEmpty.setVisibility(View.GONE);
            listView.setVisibility(View.VISIBLE);
        }
    }

    private void showOptionsDialog(final int dataId, String nama) {
        final CharSequence[] options = {"Lihat", "Edit", "Hapus"};

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Pilih Aksi untuk " + nama);
        builder.setItems(options, new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                if (which == 0) {
                    // Lihat
                    Intent intent = new Intent(MainActivity.this, ViewDataActivity.class);
                    intent.putExtra("DATA_ID", dataId);
                    startActivity(intent);
                } else if (which == 1) {
                    // Edit
                    Intent intent = new Intent(MainActivity.this, EditDataActivity.class);
                    intent.putExtra("DATA_ID", dataId);
                    startActivity(intent);
                } else if (which == 2) {
                    // Hapus
                    showDeleteConfirmation(dataId);
                }
            }
        });
        builder.show();
    }

    private void showDeleteConfirmation(final int dataId) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Konfirmasi Hapus");
        builder.setMessage("Apakah Anda yakin ingin menghapus data ini?");
        builder.setPositiveButton("Ya", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                if (databaseHelper.deleteData(dataId)) {
                    Toast.makeText(MainActivity.this, "Data berhasil dihapus", Toast.LENGTH_SHORT).show();
                    refreshData();
                } else {
                    Toast.makeText(MainActivity.this, "Gagal menghapus data", Toast.LENGTH_SHORT).show();
                }
            }
        });
        builder.setNegativeButton("Tidak", null);
        builder.show();
    }

    @Override
    protected void onResume() {
        super.onResume();
        refreshData();
    }

    private void refreshData() {
        Cursor newCursor = databaseHelper.getAllData(userId);
        adapter.changeCursor(newCursor);
        adapter.notifyDataSetChanged();

        if (newCursor.getCount() == 0) {
            tvEmpty.setVisibility(View.VISIBLE);
            listView.setVisibility(View.GONE);
        } else {
            tvEmpty.setVisibility(View.GONE);
            listView.setVisibility(View.VISIBLE);
        }
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.main_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();

        if (id == R.id.menu_add) {
            Intent intent = new Intent(this, CreateDataActivity.class);
            intent.putExtra("USER_ID", userId);
            startActivity(intent);
            return true;
        } else if (id == R.id.menu_logout) {
            finish();
            return true;
        }

        return super.onOptionsItemSelected(item);
    }
}