package com.example.myapplication;

public class Treino {

    private String id;
    private String nome;
    private String tipo;
    private String data;
    private String duracao;
    private String intensidade;
    private boolean concluido;

    public Treino() {
    }

    public Treino(String nome, String tipo, String data, String duracao, String intensidade, boolean concluido) {
        this.nome = nome;
        this.tipo = tipo;
        this.data = data;
        this.duracao = duracao;
        this.intensidade = intensidade;
        this.concluido = concluido;
    }

    public String getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public String getTipo() {
        return tipo;
    }

    public String getData() {
        return data;
    }

    public String getDuracao() {
        return duracao;
    }

    public String getIntensidade() {
        return intensidade;
    }

    public boolean isConcluido() {
        return concluido;
    }

    public void setId(String id) {
        this.id = id;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public void setTipo(String tipo) {
        this.tipo = tipo;
    }

    public void setData(String data) {
        this.data = data;
    }

    public void setDuracao(String duracao) {
        this.duracao = duracao;
    }

    public void setIntensidade(String intensidade) {
        this.intensidade = intensidade;
    }

    public void setConcluido(boolean concluido) {
        this.concluido = concluido;
    }
}