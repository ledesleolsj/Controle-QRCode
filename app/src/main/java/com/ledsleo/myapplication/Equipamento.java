package com.ledsleo.myapplication;

public class Equipamento {
    private String patrimonio;
    private String equipamento;
    private String matricula;
    private String nome;
    private boolean retirado;

    public String getPatrimonio() {
        return patrimonio;
    }

    public void setPatrimonio(String patrimonio) {
        this.patrimonio = patrimonio;
    }

    public Equipamento() {
        // Construtor vazio exigido pelo Firestore
    }

    public String getMatricula() {
        return matricula;
    }

    public void setMatricula(String id) {
        this.matricula = id;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public boolean isRetirado() {
        return retirado;
    }

    public void setRetirado(boolean retirado) {
        this.retirado = retirado;
    }

    public String getEquipamento() {
        return equipamento;
    }

    public void setEquipamento(String equipamento) {
        this.equipamento = equipamento;
    }
}
