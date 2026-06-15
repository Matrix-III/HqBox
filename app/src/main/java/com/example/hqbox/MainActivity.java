package com.example.hqbox;

import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import android.content.SharedPreferences;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

public class MainActivity extends AppCompatActivity {

    DatabaseHelper myDb;
    EditText editTitulo, editResenha, editNomeUsuario;
    Button btnSalvar, btnSalvarNome;

    // Nome do arquivo de preferências
    public static final String SHARED_PREFS = "sharedPrefs";
    public static final String NOME_USUARIO = "nomeUsuario";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main); // Conecta com a tela (XML)

        myDb = new DatabaseHelper(this);

        // Ligando as variáveis aos elementos da tela (IDs do XML)
        editTitulo = findViewById(R.id.editTitulo);
        editResenha = findViewById(R.id.editResenha);
        editNomeUsuario = findViewById(R.id.editNomeUsuario);
        btnSalvar = findViewById(R.id.btnSalvar);
        btnSalvarNome = findViewById(R.id.btnSalvarNome);

        carregarNomeUsuario();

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

        // ELEMENTO 2 e 3: SQLite sendo salvo em uma Thread separada
        btnSalvar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                final String titulo = editTitulo.getText().toString();
                final String resenha = editResenha.getText().toString();

                // Iniciando a Thread para não travar a tela
                new Thread(new Runnable() {
                    @Override
                    public void run() {
                        boolean inserido = myDb.inserirLeitura(titulo, "HQ", 5, resenha);

                        // Para mostrar um aviso na tela, precisamos voltar para a Thread principal
                        runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                if (inserido) {
                                    Toast.makeText(MainActivity.this, "Leitura salva com sucesso!", Toast.LENGTH_SHORT).show();
                                    editTitulo.setText("");
                                    editResenha.setText("");
                                } else {
                                    Toast.makeText(MainActivity.this, "Erro ao salvar", Toast.LENGTH_SHORT).show();
                                }
                            }
                        });
                    }
                }).start(); // Dispara a thread
            }
        });
    }

    private void carregarNomeUsuario() {
        SharedPreferences sharedPreferences = getSharedPreferences(SHARED_PREFS, MODE_PRIVATE);
        String nome = sharedPreferences.getString(NOME_USUARIO, "");
        editNomeUsuario.setText(nome);
    }
}