package com.example.pratica5;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.location.Location;
import android.os.Bundle;
import android.os.Looper;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.SimpleCursorAdapter;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationCallback;
import com.google.android.gms.location.LocationRequest;
import com.google.android.gms.location.LocationResult;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.location.Priority;

import com.example.pratica5.database.DatabaseHelper;

import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {
    private AutoCompleteTextView autoCompleteLocal;
    private Spinner spinnerCategoria;
    private TextView tvLatitude, tvLongitude;
    private Button btnCheckin;

    private DatabaseHelper dbHelper;
    private FusedLocationProviderClient fusedLocationClient;
    private LocationCallback locationCallback;

    private static final int LOCATION_PERMISSION_REQUEST_CODE = 1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        if(getSupportActionBar() != null) {
            getSupportActionBar().setTitle("CheckInLocais");
        }

        autoCompleteLocal = findViewById(R.id.autoCompleteLocal);
        spinnerCategoria = findViewById(R.id.spinnerCategoria);
        tvLatitude = findViewById(R.id.tvLatitude);
        tvLongitude = findViewById(R.id.tvLongitude);
        btnCheckin = findViewById(R.id.btnCheckin);

        dbHelper = new DatabaseHelper(this);
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);

        carregarCategorias();
        carregarHistoricoLocais();
        configurarLocalizacao();

        btnCheckin.setOnClickListener(v -> realizarCheckin());
    }

    private void carregarCategorias() {
        Cursor cursor = dbHelper.buscarCategorias();
        String[] from = new String[]{"nome"};
        int[] to = new int[]{android.R.id.text1};

        SimpleCursorAdapter adapter = new SimpleCursorAdapter(this, android.R.layout.simple_spinner_item, cursor, from, to, 0);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerCategoria.setAdapter(adapter);
    }

    private void carregarHistoricoLocais() {
        Cursor cursor = dbHelper.buscarTodosCheckins();
        ArrayList<String> locais = new ArrayList<>();
        if(cursor.moveToFirst()) {
            do {
                locais.add(cursor.getString(cursor.getColumnIndexOrThrow("Local")));
            } while(cursor.moveToNext());
        }
        cursor.close();

        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, locais);
        autoCompleteLocal.setAdapter(adapter);
    }

    private void configurarLocalizacao() {
        locationCallback = new LocationCallback() {
            @Override
            public void onLocationResult(@NonNull LocationResult locationResult) {
                for(Location location : locationResult.getLocations()) {
                    tvLatitude.setText(String.valueOf(location.getLatitude()));
                    tvLongitude.setText(String.valueOf(location.getLongitude()));
                }
            }
        };

        if(ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.ACCESS_FINE_LOCATION}, LOCATION_PERMISSION_REQUEST_CODE);
        } else {
            iniciarAtualizacoesLocalizacao();
        }
    }

    private void iniciarAtualizacoesLocalizacao() {
        LocationRequest locationRequest = new LocationRequest.Builder(Priority.PRIORITY_HIGH_ACCURACY, 5000).setMinUpdateIntervalMillis(2000).build();
        if(ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
            fusedLocationClient.requestLocationUpdates(locationRequest, locationCallback, Looper.getMainLooper());
        }
    }

    private void realizarCheckin() {
        String local = autoCompleteLocal.getText().toString().trim();
        String lat = tvLatitude.getText().toString();
        String lng = tvLongitude.getText().toString();

        if(local.isEmpty() || lat.isEmpty() || lng.isEmpty()) {
            Toast.makeText(this, "Preencha o local e aguarde a localização.", Toast.LENGTH_SHORT).show();
            return;
        }

        Cursor cursor = (Cursor) spinnerCategoria.getSelectedItem();
        int catId = cursor.getInt(cursor.getColumnIndexOrThrow("_id"));

        dbHelper.inserirOuAtualizarCheckin(local, catId, lat, lng);
        Toast.makeText(this, "Check-in realizado!", Toast.LENGTH_SHORT).show();

        finish();
        startActivity(getIntent());
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if(requestCode == LOCATION_PERMISSION_REQUEST_CODE) {
            if(grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                iniciarAtualizacoesLocalizacao();
            } else {
                Toast.makeText(this, "Permissão de localização negada. O app não poderá obter sua posição.", Toast.LENGTH_LONG).show();
                btnCheckin.setEnabled(false);
                tvLatitude.setText("--");
                tvLongitude.setText("--");
            }
        }
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_principal, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        if(id == R.id.menu_mapa) {
            if(tvLatitude.getText().toString().isEmpty()) {
                Toast.makeText(this, "Aguarde a localização para abrir o mapa.", Toast.LENGTH_SHORT).show();
                return true;
            }
            Intent intent = new Intent(this, MapaActivity.class);
            intent.putExtra("LATITUDE", tvLatitude.getText().toString());
            intent.putExtra("LONGITUDE", tvLongitude.getText().toString());
            startActivity(intent);
            return true;
        } else if(id == R.id.menu_gestao) {
            startActivity(new Intent(this, GestaoActivity.class));
            return true;
        } else if(id == R.id.menu_relatorio) {
            startActivity(new Intent(this, RelatorioActivity.class));
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if(fusedLocationClient != null && locationCallback != null) {
            fusedLocationClient.removeLocationUpdates(locationCallback);
        }
    }

}