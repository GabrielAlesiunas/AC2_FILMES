package com.facens.ac2;

import android.app.AlertDialog;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {
    EditText edtNome, edtAnoLanc, edtNota;
    Spinner spinnerTipo, spinnerGenero, spinnerFiltro;
    CheckBox checkBox;
    Button btnSalvar;
    ListView listViewFilmes;
    FirebaseFirestore db;
    ArrayList<Filme> filmes;
    ArrayList<Filme> filmesFiltrados;
    ArrayAdapter<Filme> adapter;
    String idAtual = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        edtNome = findViewById(R.id.edtNome);
        edtAnoLanc = findViewById(R.id.edtAnoLanc);
        edtNota = findViewById(R.id.edtNota);
        spinnerTipo = findViewById(R.id.spinnerTipo);
        spinnerGenero = findViewById(R.id.spinnerGenero);
        spinnerFiltro = findViewById(R.id.spinnerFiltro);
        checkBox = findViewById(R.id.checkBox);
        btnSalvar = findViewById(R.id.btnSalvar);
        listViewFilmes = findViewById(R.id.listViewFilmes);

        String[] filtros = {"Todos","Filme","Série","Documentário","Já assistidos"};

        ArrayAdapter<String> adapterFiltro =
                new ArrayAdapter<>(
                        this,
                        android.R.layout.simple_spinner_item,
                        filtros
                );

        adapterFiltro.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        spinnerFiltro.setAdapter(adapterFiltro);

        String[] generos = {"Selecione","Ação","Aventura","Comédia","Terror","Romance"};

        ArrayAdapter<String> adapterGenero =
                new ArrayAdapter<>(
                        this,
                        android.R.layout.simple_spinner_item,
                        generos
                );

        adapterGenero.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);

        spinnerGenero.setAdapter(adapterGenero);

        String[] tipos = {"Selecione","Filme","Série","Documentário"};

        ArrayAdapter<String> adapterTipo =
                new ArrayAdapter<>(
                        this,
                        android.R.layout.simple_spinner_item,
                        tipos
                );

        adapterTipo.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        spinnerTipo.setAdapter(adapterTipo);

        filmes = new ArrayList<>();

        filmesFiltrados = new ArrayList<>();

        adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_list_item_1,
                filmesFiltrados
        );

        listViewFilmes.setAdapter(adapter);
        db = FirebaseFirestore.getInstance();
        carregarFilmes();
        btnSalvar.setOnClickListener(v ->
                salvarFilme());

        spinnerFiltro.setOnItemSelectedListener(
                new AdapterView.OnItemSelectedListener() {

                    @Override
                    public void onItemSelected(
                            AdapterView<?> parent,
                            View view,
                            int position,
                            long id
                    ) {

                        String filtro = spinnerFiltro.getSelectedItem().toString();

                        filtrarLista(filtro);
                    }

                    @Override
                    public void onNothingSelected(
                            AdapterView<?> parent
                    ) {

                    }
                }
        );

        listViewFilmes.setOnItemClickListener(
                (parent, view, position, id) -> {
                    Filme f = filmesFiltrados.get(position);
                    idAtual = f.getId();
                    edtNome.setText(f.getNome());
                    int posTipo = adapterTipo.getPosition(f.getTipo());
                    spinnerTipo.setSelection(posTipo);
                    int posGenero = adapterGenero.getPosition(f.getGenero());
                    spinnerGenero.setSelection(posGenero);
                    edtAnoLanc.setText(String.valueOf(f.getAnoLanc()));
                    edtNota.setText(String.valueOf(f.getNota()));
                    checkBox.setChecked(f.getAssistiu());
                }
        );
        listViewFilmes.setOnItemLongClickListener(
                (parent, view, position, id) -> {

                    Filme f = filmesFiltrados.get(position);
                    new AlertDialog.Builder(this)
                            .setTitle("Excluir")
                            .setMessage("Deseja excluir o filme?")
                            .setPositiveButton(
                                    "Sim",
                                    (dialog, which) -> {
                                        db.collection("Filmes")
                                                .document(f.getId())
                                                .delete()
                                                .addOnSuccessListener(
                                                        unused -> {Toast.makeText(this, "Filme excluído", Toast.LENGTH_SHORT).show();
                                                            carregarFilmes();
                                                        }
                                                );
                                    }
                            )
                            .setNegativeButton(
                                    "Não",
                                    null
                            )
                            .show();
                    return true;
                }
        );
    }
    private void salvarFilme() {
        String nome = edtNome.getText().toString().trim();
        String tipo = spinnerTipo.getSelectedItem().toString();
        String genero = spinnerGenero.getSelectedItem().toString();
        boolean assistiu = checkBox.isChecked();

        if (nome.isEmpty()) {
            edtNome.setError("Preencha o nome");
            edtNome.requestFocus();
            return;
        }

        if (tipo.equals("Selecione")) {
            Toast.makeText(this, "Selecione o tipo", Toast.LENGTH_SHORT).show();
            return;
        }

        if (genero.equals("Selecione")) {
            Toast.makeText(this, "Selecione o gênero", Toast.LENGTH_SHORT).show();
            return;
        }

        String anoTexto = edtAnoLanc.getText().toString().trim();

        String notaTexto = edtNota.getText().toString().trim();

        if (anoTexto.isEmpty()) {
            edtAnoLanc.setError("Preencha o ano de lançamento");
            edtAnoLanc.requestFocus();
            return;
        }

        if (notaTexto.isEmpty()) {
            edtNota.setError(
                    "Preencha a nota pessoal"
            );
            edtNota.requestFocus();
            return;
        }

        int ano_lanc = Integer.parseInt(anoTexto);

        double nota = Double.parseDouble(notaTexto);

        Filme f = new Filme(idAtual, nome, tipo, genero, assistiu, ano_lanc, nota);

        if (idAtual.isEmpty()) {
            db.collection("Filmes")
                    .add(f)
                    .addOnSuccessListener(documentReference -> {
                        Toast.makeText(this, "Filme cadastrado", Toast.LENGTH_SHORT).show();
                        limparCampos();
                        carregarFilmes();
                    });
        }
        else {
            db.collection("Filmes")
                    .document(idAtual)
                    .set(f)
                    .addOnSuccessListener(
                            unused -> {
                                Toast.makeText(
                                        this,
                                        "Filme atualizado",
                                        Toast.LENGTH_SHORT
                                ).show();
                                idAtual = "";
                                limparCampos();
                                carregarFilmes();
                            }
                    );
        }
    }
    private void carregarFilmes() {
        filmes.clear();

        db.collection("Filmes")
                .get()
                .addOnSuccessListener(
                        queryDocumentSnapshots -> {
                            for (var doc :
                                    queryDocumentSnapshots) {
                                Filme filme =
                                        doc.toObject(
                                                Filme.class
                                        );
                                filme.setId(
                                        doc.getId()
                                );
                                filmes.add(filme);
                            }
                            filmes.sort((f1, f2) -> Double.compare(f2.getNota(), f1.getNota()));
                            filtrarLista(
                                    spinnerFiltro
                                            .getSelectedItem()
                                            .toString()
                            );
                        }
                );
    }

    private void filtrarLista(String tipoFiltro) {
        filmesFiltrados.clear();

        for (Filme f : filmes) {
            if (tipoFiltro.equals("Todos")) {
                filmesFiltrados.add(f);
            }
            else if (tipoFiltro.equals("Já assistidos")) {
                if (f.getAssistiu()) {
                    filmesFiltrados.add(f);
                }
            }
            else {
                if (f.getTipo().equals(tipoFiltro)) {
                    filmesFiltrados.add(f);
                }
            }
        }
        adapter.notifyDataSetChanged();
    }

    private void limparCampos() {
        edtNome.setText("");
        edtAnoLanc.setText("");
        edtNota.setText("");
        spinnerTipo.setSelection(0);
        spinnerGenero.setSelection(0);
        checkBox.setChecked(false);
    }
}