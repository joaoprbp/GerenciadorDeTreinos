package com.example.myapplication;

import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {

    EditText edtNome, edtData, edtDuracao;
    Spinner spTipo, spIntensidade, spFiltro;
    CheckBox chkConcluido;
    Button btnSalvar;
    ListView listTreinos;
    TextView txtTotal;

    FirebaseFirestore db;

    ArrayList<Treino> listaTreinos = new ArrayList<>();
    ArrayList<String> listaExibicao = new ArrayList<>();

    String idEditando = null;

    String[] tipos = {"Selecione", "Musculação", "Corrida", "Caminhada", "Ciclismo", "Funcional"};
    String[] intensidades = {"Selecione", "Leve", "Moderada", "Intensa"};
    String[] filtros = {"Todos", "Musculação", "Corrida", "Caminhada", "Ciclismo", "Funcional"};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        edtNome = findViewById(R.id.edtNome);
        edtData = findViewById(R.id.edtData);
        edtDuracao = findViewById(R.id.edtDuracao);

        spTipo = findViewById(R.id.spTipo);
        spIntensidade = findViewById(R.id.spIntensidade);
        spFiltro = findViewById(R.id.spFiltro);

        chkConcluido = findViewById(R.id.chkConcluido);
        btnSalvar = findViewById(R.id.btnSalvar);
        listTreinos = findViewById(R.id.listTreinos);
        txtTotal = findViewById(R.id.txtTotal);

        db = FirebaseFirestore.getInstance();

        ArrayAdapter<String> adapterTipo = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, tipos);
        spTipo.setAdapter(adapterTipo);

        ArrayAdapter<String> adapterIntensidade = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, intensidades);
        spIntensidade.setAdapter(adapterIntensidade);

        ArrayAdapter<String> adapterFiltro = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, filtros);
        spFiltro.setAdapter(adapterFiltro);

        btnSalvar.setOnClickListener(v -> salvarTreino());

        spFiltro.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> adapterView, View view, int position, long id) {
                carregarTreinos();
            }

            @Override
            public void onNothingSelected(AdapterView<?> adapterView) {

            }
        });

        listTreinos.setOnItemClickListener((adapterView, view, position, id) -> {
            carregarParaEditar(position);
        });

        listTreinos.setOnItemLongClickListener((adapterView, view, position, id) -> {
            confirmarExclusao(position);
            return true;
        });

        carregarTreinos();
    }

    private void salvarTreino() {
        String nome = edtNome.getText().toString();
        String tipo = spTipo.getSelectedItem().toString();
        String data = edtData.getText().toString();
        String duracao = edtDuracao.getText().toString();
        String intensidade = spIntensidade.getSelectedItem().toString();
        boolean concluido = chkConcluido.isChecked();

        if (nome.isEmpty()) {
            edtNome.setError("Informe o nome do treino");
            return;
        }

        if (tipo.equals("Selecione")) {
            Toast.makeText(this, "Selecione o tipo de atividade", Toast.LENGTH_SHORT).show();
            return;
        }

        if (data.isEmpty()) {
            edtData.setError("Informe a data");
            return;
        }

        if (duracao.isEmpty()) {
            edtDuracao.setError("Informe a duração");
            return;
        }

        if (intensidade.equals("Selecione")) {
            Toast.makeText(this, "Selecione a intensidade", Toast.LENGTH_SHORT).show();
            return;
        }

        Treino treino = new Treino(nome, tipo, data, duracao, intensidade, concluido);

        if (idEditando == null) {

            db.collection("treinos")
                    .add(treino)
                    .addOnSuccessListener(documentReference -> {
                        Toast.makeText(this, "Treino cadastrado!", Toast.LENGTH_SHORT).show();
                        limparCampos();
                        carregarTreinos();
                    })
                    .addOnFailureListener(e -> {
                        Toast.makeText(this, "Erro ao cadastrar treino", Toast.LENGTH_SHORT).show();
                    });

        } else {

            treino.setId(idEditando);

            db.collection("treinos")
                    .document(idEditando)
                    .set(treino)
                    .addOnSuccessListener(aVoid -> {
                        Toast.makeText(this, "Treino atualizado!", Toast.LENGTH_SHORT).show();
                        limparCampos();
                        carregarTreinos();
                    })
                    .addOnFailureListener(e -> {
                        Toast.makeText(this, "Erro ao atualizar treino", Toast.LENGTH_SHORT).show();
                    });
        }
    }

    private void carregarTreinos() {

        String filtro = "Todos";

        if (spFiltro.getSelectedItem() != null) {
            filtro = spFiltro.getSelectedItem().toString();
        }

        String finalFiltro = filtro;

        db.collection("treinos")
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {

                    listaTreinos.clear();
                    listaExibicao.clear();

                    int totalMinutos = 0;

                    for (QueryDocumentSnapshot documento : queryDocumentSnapshots) {

                        Treino treino = documento.toObject(Treino.class);

                        treino.setId(documento.getId());

                        if (finalFiltro.equals("Todos") || treino.getTipo().equals(finalFiltro)) {

                            listaTreinos.add(treino);

                            String status;

                            if (treino.isConcluido()) {
                                status = "Concluído";
                            } else {
                                status = "Pendente";
                            }

                            String texto = treino.getNome()
                                    + " | " + treino.getTipo()
                                    + " | " + treino.getData()
                                    + " | " + treino.getDuracao() + " min"
                                    + " | " + treino.getIntensidade()
                                    + " | " + status;

                            listaExibicao.add(texto);

                            try {
                                totalMinutos += Integer.parseInt(treino.getDuracao());
                            } catch (Exception e) {
                                totalMinutos += 0;
                            }
                        }
                    }

                    txtTotal.setText("Tempo total: " + totalMinutos + " minutos");

                    ArrayAdapter<String> adapter = new ArrayAdapter<>(
                            this,
                            android.R.layout.simple_list_item_1,
                            listaExibicao
                    );

                    listTreinos.setAdapter(adapter);

                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Erro ao carregar treinos", Toast.LENGTH_SHORT).show();
                });
    }

    private void carregarParaEditar(int position) {

        Treino treino = listaTreinos.get(position);

        idEditando = treino.getId();

        edtNome.setText(treino.getNome());
        edtData.setText(treino.getData());
        edtDuracao.setText(treino.getDuracao());

        chkConcluido.setChecked(treino.isConcluido());

        selecionarSpinner(spTipo, treino.getTipo());
        selecionarSpinner(spIntensidade, treino.getIntensidade());

        btnSalvar.setText("Atualizar");
    }

    private void confirmarExclusao(int position) {

        AlertDialog.Builder alerta = new AlertDialog.Builder(this);

        alerta.setTitle("Excluir treino");
        alerta.setMessage("Deseja realmente excluir este treino?");

        alerta.setPositiveButton("Sim", (dialogInterface, i) -> {
            excluirTreino(position);
        });

        alerta.setNegativeButton("Não", null);

        alerta.show();
    }

    private void excluirTreino(int position) {

        Treino treino = listaTreinos.get(position);

        db.collection("treinos")
                .document(treino.getId())
                .delete()
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(this, "Treino excluído!", Toast.LENGTH_SHORT).show();
                    limparCampos();
                    carregarTreinos();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Erro ao excluir treino", Toast.LENGTH_SHORT).show();
                });
    }

    private void limparCampos() {

        edtNome.setText("");
        edtData.setText("");
        edtDuracao.setText("");

        chkConcluido.setChecked(false);

        spTipo.setSelection(0);
        spIntensidade.setSelection(0);

        idEditando = null;

        btnSalvar.setText("Salvar");
    }

    private void selecionarSpinner(Spinner spinner, String valor) {

        for (int i = 0; i < spinner.getCount(); i++) {

            if (spinner.getItemAtPosition(i).toString().equals(valor)) {

                spinner.setSelection(i);

                break;
            }
        }
    }
}