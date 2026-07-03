package com.example.pratica5;

import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.MarkerOptions;

import com.example.pratica5.database.DatabaseHelper;

public class MapaActivity extends AppCompatActivity implements OnMapReadyCallback {
    private GoogleMap mMap;
    private DatabaseHelper dbHelper;
    private double latAtual, lngAtual;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_mapa);

        if(getSupportActionBar() != null) {
            getSupportActionBar().setTitle("MapaCheckin");
        }

        dbHelper = new DatabaseHelper(this);

        Intent intent = getIntent();
        if(intent != null && intent.hasExtra("LATITUDE") && intent.hasExtra("LONGITUDE")) {
            latAtual = Double.parseDouble(intent.getStringExtra("LATITUDE"));
            lngAtual = Double.parseDouble(intent.getStringExtra("LONGITUDE"));
        }

        SupportMapFragment mapFragment = (SupportMapFragment) getSupportFragmentManager().findFragmentById(R.id.map);
        if(mapFragment != null) {
            mapFragment.getMapAsync(this);
        }
    }

    @Override
    public void onMapReady(GoogleMap googleMap) {
        mMap = googleMap;
        LatLng posicaoAtual = new LatLng(latAtual, lngAtual);
        mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(posicaoAtual, 15f));

        carregarMarcadores();
    }

    private void carregarMarcadores() {
        Cursor cursor = dbHelper.buscarTodosCheckins();

        if(cursor.moveToFirst()) {
            do {
                String local = cursor.getString(cursor.getColumnIndexOrThrow("Local"));
                int visitas = cursor.getInt(cursor.getColumnIndexOrThrow("qtdVisitas"));
                double lat = cursor.getDouble(cursor.getColumnIndexOrThrow("latitude"));
                double lng = cursor.getDouble(cursor.getColumnIndexOrThrow("longitude"));
                String categoria = cursor.getString(cursor.getColumnIndexOrThrow("nomeCategoria"));

                LatLng posicao = new LatLng(lat, lng);

                String snippetText = "Categoria: " + categoria + " Visitas: " + visitas;
                mMap.addMarker(new MarkerOptions().position(posicao).title(local).snippet(snippetText));
            } while(cursor.moveToNext());
        }
        cursor.close();
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_mapa, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();

        if(id == R.id.menu_voltar) {
            finish();
            return true;
        } else if(id == R.id.menu_gestao) {
            startActivity(new Intent(this, GestaoActivity.class));
            return true;
        } else if(id == R.id.menu_relatorio) {
            startActivity(new Intent(this, RelatorioActivity.class));
            return true;
        } else if(id == R.id.menu_mapa_normal) {
            if(mMap != null) mMap.setMapType(GoogleMap.MAP_TYPE_NORMAL);
            return true;
        } else if(id == R.id.menu_mapa_hibrido) {
            if(mMap != null) mMap.setMapType(GoogleMap.MAP_TYPE_HYBRID);
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}