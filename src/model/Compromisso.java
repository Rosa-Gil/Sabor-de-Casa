package model;

import java.time.LocalDateTime;

public class Compromisso implements Entidade {

    private Integer id;
    private LocalDateTime dataHora;
    private String titulo;
    private TipoCompromisso tipo;
    private Cliente cliente;
    private Boolean concluido;
    // WRAPPER CLASS: Boolean representa o tipo primitivo boolean como objeto.

    public Compromisso(LocalDateTime dataHora, String titulo,
                       TipoCompromisso tipo, Cliente cliente) {

        this.dataHora = dataHora;
        this.titulo = titulo;
        this.tipo = tipo;
        this.cliente = cliente;
        this.concluido = false;
    }

    @Override
    public Integer getId() {
        return id;
    }

    @Override
    public void setId(Integer id) {
        this.id = id;
    }

    public LocalDateTime getDataHora() {
        return dataHora;
    }

    public String getTitulo() {
        return titulo;
    }

    public TipoCompromisso getTipo() {
        return tipo;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public Boolean getConcluido() {
        return concluido;
    }

    public void setConcluido(Boolean concluido) {
        this.concluido = concluido;
    }

    @Override
    public String toString() {
        String situacao;

        if (concluido) {
            situacao = "feito";
        } else if (dataHora.isBefore(LocalDateTime.now())) {
            situacao = "ATRASADO";
        } else {
            situacao = "pendente";
        }

        return "Compromisso [" + id + "] " +
                dataHora.toString().replace('T', ' ') +
                " | " + tipo +
                " | " + titulo +
                " | Cliente: " +
                (cliente == null ? "-" : cliente.getNome()) +
                " | " + situacao;
    }
}
