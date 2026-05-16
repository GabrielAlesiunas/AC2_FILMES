package com.facens.ac2;

public class Filme {

    String id, nome, tipo, genero;
    boolean assistiu;
    int ano_lanc;
    double nota;

    public Filme() {
    }

    public Filme(String id, String nome, String tipo, String genero,
                 boolean assistiu, int ano_lanc, double nota) {

        this.id = id;
        this.nome = nome;
        this.tipo = tipo;
        this.genero = genero;
        this.assistiu = assistiu;
        this.ano_lanc = ano_lanc;
        this.nota = nota;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getTipo() {
        return tipo;
    }

    public void setTipo(String tipo) {
        this.tipo = tipo;
    }

    public String getGenero() {
        return genero;
    }

    public void setGenero(String genero) {
        this.genero = genero;
    }

    public boolean getAssistiu() {
        return assistiu;
    }

    public void setAssistiu(boolean assistiu) {
        this.assistiu = assistiu;
    }

    public int getAnoLanc() {
        return ano_lanc;
    }

    public void setAnoLanc(int ano_lanc) {
        this.ano_lanc = ano_lanc;
    }

    public double getNota() {
        return nota;
    }

    public void setNota(double nota) {
        this.nota = nota;
    }

    @Override
    public String toString() {
        return nome + " - " + tipo + " - " + genero + " - " + ano_lanc + " - " + nota + " - " + (assistiu ? "Sim" : "Não");
    }
}