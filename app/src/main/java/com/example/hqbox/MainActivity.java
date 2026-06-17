package com.example.hqbox;

import android.database.Cursor;
import android.os.Bundle;
import android.content.SharedPreferences;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    DatabaseHelper myDb;
    EditText editTitulo, editResenha, editNomeUsuario;
    Button btnSalvar, btnSalvarNome;
    TextView textHistorico; // NOVO: Para mostrar as leituras

    public static final String SHARED_PREFS = "sharedPrefs";
    public static final String NOME_USUARIO = "nomeUsuario";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        myDb = new DatabaseHelper(this);

        editTitulo = findViewById(R.id.editTitulo);
        editResenha = findViewById(R.id.editResenha);
        editNomeUsuario = findViewById(R.id.editNomeUsuario);
        btnSalvar = findViewById(R.id.btnSalvar);
        btnSalvarNome = findViewById(R.id.btnSalvarNome);
        textHistorico = findViewById(R.id.textHistorico); // NOVO

        carregarNomeUsuario();
        atualizarListaDeLeituras(); // Carrega os dados ao abrir o app

        // ELEMENTO 1: SharedPreferences
        btnSalvarNome.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                SharedPreferences sharedPreferences = getSharedPreferences(SHARED_PREFS, MODE_PRIVATE);
                SharedPreferences.Editor editor = sharedPreferences.edit();
                editor.putString(NOME_USUARIO, editNomeUsuario.getText().toString());
                editor.apply();
                Toast.makeText(MainActivity.this, "Nome salvo!", Toast.LENGTH_SHORT).show();
            }
        });

        // ELEMENTO 2 e 3: SQLite sendo salvo em uma Thread
        btnSalvar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                final String titulo = editTitulo.getText().toString();
                final String resenha = editResenha.getText().toString();

                if(titulo.isEmpty()) {
                    Toast.makeText(MainActivity.this, "Por favor, insira um título.", Toast.LENGTH_SHORT).show();
                    return;
                }

                new Thread(new Runnable() {
                    @Override
                    public void run() {
                        boolean inserido = myDb.inserirLeitura(titulo, "Livro/HQ", 5, resenha);

                        runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                if (inserido) {
                                    Toast.makeText(MainActivity.this, "Leitura salva com sucesso!", Toast.LENGTH_SHORT).show();
                                    editTitulo.setText("");
                                    editResenha.setText("");
                                    atualizarListaDeLeituras(); // Atualiza a tela após salvar
                                } else {
                                    Toast.makeText(MainActivity.this, "Erro ao salvar", Toast.LENGTH_SHORT).show();
                                }
                            }
                        });
                    }
                }).start();
            }
        });
    }

    private void carregarNomeUsuario() {
        SharedPreferences sharedPreferences = getSharedPreferences(SHARED_PREFS, MODE_PRIVATE);
        String nome = sharedPreferences.getString(NOME_USUARIO, "");
        editNomeUsuario.setText(nome);
    }

    // NOVO: Método para buscar do banco e mostrar na tela
    private void atualizarListaDeLeituras() {
        Cursor res = myDb.obterTodasLeituras();
        if (res.getCount() == 0) {
            textHistorico.setText("Nenhuma leitura registrada ainda. Adicione sua primeira obra acima!");
            return;
        }

        StringBuilder buffer = new StringBuilder();
        while (res.moveToNext()) {
            buffer.append("Título: ").append(res.getString(1)).append("\n");
            buffer.append("Resenha: ").append(res.getString(4)).append("\n");
            buffer.append("----------------------------\n");
        }
        textHistorico.setText(buffer.toString());
    }
}