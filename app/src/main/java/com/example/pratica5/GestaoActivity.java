package com.example.pratica5;

import android.database.Cursor;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.pratica5.database.DatabaseHelper;

public class GestaoActivity extends AppCompatActivity {
    private LinearLayout layoutConteudo, layoutDeletar;
    private DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_gestao);

        if(getSupportActionBar() != null) {
            getSupportActionBar().setTitle("GestaoCheckin");
        }

        layoutConteudo = findViewById(R.id.layoutConteudo);
        layoutDeletar = findViewById(R.id.layoutDeletar);
        dbHelper = new DatabaseHelper(this);
        carregarListaGestao();
    }

    private void carregarListaGestao() {
        layoutConteudo.removeAllViews();
        layoutDeletar.removeAllViews();

        Cursor cursor = dbHelper.buscarTodosCheckins();

        if(cursor.moveToFirst()) {
            do {
                String local = cursor.getString(cursor.getColumnIndexOrThrow("Local"));

                TextView tvLocal = new TextView(this);
                tvLocal.setText(local);
                tvLocal.setTextColor(getResources().getColor(android.R.color.white));
                tvLocal.setTextSize(16f);

                LinearLayout.LayoutParams paramsText = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 120);
                tvLocal.setLayoutParams(paramsText);
                tvLocal.setGravity(android.view.Gravity.CENTER_VERTICAL);

                layoutConteudo.addView(tvLocal);

                // cria o ImageButton para deletar
                ImageButton btnDeletar = new ImageButton(this);
                btnDeletar.setImageResource(android.R.drawable.ic_delete);
                btnDeletar.setTag(local);

                LinearLayout.LayoutParams paramsBtn = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, 120);
                btnDeletar.setLayoutParams(paramsBtn);
                btnDeletar.setBackgroundColor(android.graphics.Color.TRANSPARENT);

                btnDeletar.setOnClickListener(this::confirmarExclusao);

                layoutDeletar.addView(btnDeletar);
            } while(cursor.moveToNext());
        }
        cursor.close();
    }

    private void confirmarExclusao(View view) {
        String localParaDeletar = (String) view.getTag();

        new AlertDialog.Builder(this).setTitle("Exclusão").setMessage("Tem certeza que deseja excluir " + localParaDeletar + "?")
                .setPositiveButton("SIM", (dialog, which) -> {
                    dbHelper.deletarCheckin(localParaDeletar);
                    Toast.makeText(GestaoActivity.this, "Check-in excluído!", Toast.LENGTH_SHORT).show();

                    finish();
                    startActivity(getIntent());
                }).setNegativeButton("NÃO", null).show();
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_gestao, menu);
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