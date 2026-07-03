package com.example.pratica5;

import android.database.Cursor;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.example.pratica5.database.DatabaseHelper;

public class RelatorioActivity extends AppCompatActivity {
    private LinearLayout layoutLocais, layoutVisitas;
    private DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_relatorio);

        if(getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Relatorio");
        }

        layoutLocais = findViewById(R.id.layoutLocais);
        layoutVisitas = findViewById(R.id.layoutVisitas);
        dbHelper = new DatabaseHelper(this);
        carregarRelatorio();
    }

    private void carregarRelatorio() {
        Cursor cursor = dbHelper.buscarRelatorioMaisVisitados();
        if(cursor.moveToFirst()) {
            do {
                String local = cursor.getString(cursor.getColumnIndexOrThrow("Local"));
                int visitas = cursor.getInt(cursor.getColumnIndexOrThrow("qtdVisitas"));

                LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 120);

                TextView tvLocal = new TextView(this);
                tvLocal.setText(local);
                tvLocal.setTextColor(getResources().getColor(android.R.color.white));
                tvLocal.setTextSize(16f);
                tvLocal.setLayoutParams(params);
                tvLocal.setGravity(android.view.Gravity.CENTER_VERTICAL);
                layoutLocais.addView(tvLocal);

                TextView tvVisitas = new TextView(this);
                tvVisitas.setText(String.valueOf(visitas));
                tvVisitas.setTextColor(getResources().getColor(android.R.color.white));
                tvVisitas.setTextSize(16f);

                LinearLayout.LayoutParams paramsVisitas = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, 120);
                tvVisitas.setLayoutParams(paramsVisitas);
                tvVisitas.setGravity(android.view.Gravity.CENTER);
                layoutVisitas.addView(tvVisitas);

            } while(cursor.moveToNext());
        }
        cursor.close();
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_relatorio, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if(item.getItemId() == R.id.menu_voltar) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}