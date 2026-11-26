package controller;

import dao.ClienteDAO;
import dao.CompromissoDAO;
import exception.SistemaException;
import model.Cliente;
import model.Compromisso;
import model.TipoCompromisso;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;

public class AgendaController {

    private final CompromissoDAO compromissoDAO;
    private final ClienteDAO clienteDAO;

    public AgendaController(CompromissoDAO compromissoDAO, ClienteDAO clienteDAO) {
        this.compromissoDAO = compromissoDAO;
        this.clienteDAO = clienteDAO;
    }

    public boolean temCompromissos() {
        return !compromissoDAO.listarTodos().isEmpty();
    }

    public void agendar(String titulo, TipoCompromisso tipo,
                        LocalDateTime dataHora, Integer clienteId) throws SistemaException {

        compromissoDAO.salvar(montar(titulo, tipo, dataHora, clienteId));
    }

    public void atualizar(Integer id, String titulo, TipoCompromisso tipo,
                          LocalDateTime dataHora, Integer clienteId) throws SistemaException {

        Compromisso antigo = buscar(id);
        Compromisso novo = montar(titulo, tipo, dataHora, clienteId);

        novo.setId(id);
        novo.setConcluido(antigo.getConcluido());

        compromissoDAO.atualizar(novo);
    }

    public void concluir(Integer id) throws SistemaException {
        Compromisso compromisso = buscar(id);

        if (compromisso.getConcluido()) {
            throw new SistemaException("Este compromisso já está concluído!");
        }

        compromisso.setConcluido(true);
        compromissoDAO.atualizar(compromisso);
    }

    public void excluir(Integer id) throws SistemaException {
        buscar(id);
        compromissoDAO.excluir(id);
    }

    public Compromisso buscar(Integer id) throws SistemaException {
        Compromisso compromisso =
                compromissoDAO.buscarPorId(id);

        if (compromisso == null) {
            throw new SistemaException(
                    "Compromisso com ID " + id + " não encontrado!"
            );
        }

        return compromisso;
    }

    public void listarTodos() {
        imprimir(compromissoDAO.listarTodos());
    }

    public void listarPendentes() {
        List<Compromisso> pendentes = compromissoDAO.listarTodos().stream()
                .filter(c -> !c.getConcluido())
                .toList();

        imprimir(pendentes);
    }

    private void imprimir(List<Compromisso> lista) {
        if (lista.isEmpty()) {
            System.out.println("Nenhum compromisso encontrado.");
            return;
        }

        lista.stream()
                .sorted(Comparator.comparing(Compromisso::getDataHora))
                .forEach(System.out::println);
    }

    private Compromisso montar(String titulo, TipoCompromisso tipo,
                               LocalDateTime dataHora, Integer clienteId) throws SistemaException {

        if (titulo == null || titulo.trim().isEmpty()) {
            throw new SistemaException("O título é obrigatório!");
        }

        if (tipo == null || dataHora == null) {
            throw new SistemaException("Tipo e data/hora são obrigatórios!");
        }

        Cliente cliente = null;

        if (clienteId != null) {
            cliente = clienteDAO.buscarPorId(clienteId);

            if (cliente == null) {
                throw new SistemaException("Cliente não encontrado!");
            }
        }

        return new Compromisso(dataHora, titulo.trim(), tipo, cliente);
    }
}
