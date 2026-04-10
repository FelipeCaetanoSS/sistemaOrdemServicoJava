package com.os.model;

import java.time.LocalDateTime;

public class HistoricoOS {
    private Long id;
    private OrdemServico ordemServico;
    private String descricao;
    private LocalDateTime dataHora;
    private Usuario autor;

    public HistoricoOS() {
    }

    public HistoricoOS(OrdemServico ordemServico, String descricao, Usuario autor) {
        this.ordemServico = ordemServico;
        this.descricao = descricao;
        this.autor = autor;
        this.dataHora = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public OrdemServico getOrdemServico() {
        return ordemServico;
    }

    public void setOrdemServico(OrdemServico ordemServico) {
        this.ordemServico = ordemServico;
    }

    public String getDescricao() {
        return descricao;
    }

    public void setDescricao(String descricao) {
        this.descricao = descricao;
    }

    public LocalDateTime getDataHora() {
        return dataHora;
    }

    public void setDataHora(LocalDateTime dataHora) {
        this.dataHora = dataHora;
    }

    public Usuario getAutor() {
        return autor;
    }

    public void setAutor(Usuario autor) {
        this.autor = autor;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        HistoricoOS that = (HistoricoOS) o;
        return id != null && id.equals(that.id);
    }

    @Override
    public int hashCode() {
        return id != null ? id.hashCode() : 0;
    }

    @Override
    public String toString() {
        return "HistoricoOS{" +
                "id=" + id +
                ", ordemServico=" + ordemServico +
                ", descricao='" + descricao + '\'' +
                ", dataHora=" + dataHora +
                ", autor=" + autor +
                '}';
    }
}