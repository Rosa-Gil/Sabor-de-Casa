package view;

import controller.AgendaController;
import controller.ClienteController;
import controller.CustoController;
import controller.RelatorioController;
import controller.VendaController;
import dao.*;
import exception.SistemaException;
import model.CategoriaCusto;
import model.Cliente;
import model.TipoCompromisso;
import model.UnidadeMedida;
import pattern.DAOFactory;
import pattern.LogDAO;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Scanner;

public class Main {

    private static final Scanner scanner = new Scanner(System.in);

    // CLASSE ANINHADA: representa uma exceção utilizada para retornar aos menus anteriores.
    private static class VoltarMenuException extends RuntimeException {
    }

    private static final DateTimeFormatter DATA =
            DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private static final DateTimeFormatter DATA_HORA =
            DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private static ClienteController clientes;
    private static CustoController custos;
    private static VendaController vendas;
    private static AgendaController agenda;
    private static RelatorioController relatorios;

    public static void main(String[] args) {

        ClienteDAO clienteDAO = DAOFactory.criarClienteDAO();

        // DECORATOR: envolve o ClienteDAO para adicionar registros de log às operações.
        IDao<Cliente> clienteComLog = new LogDAO<>(clienteDAO);

        CustoDAO custoDAO = DAOFactory.criarCustoDAO();

        VendaDAO vendaDAO = DAOFactory.criarVendaDAO(clienteDAO);

        CompromissoDAO compromissoDAO =
                DAOFactory.criarCompromissoDAO(clienteDAO);

        clientes = new ClienteController(clienteComLog, vendaDAO);
        custos = new CustoController(custoDAO);
        vendas = new VendaController(vendaDAO, clienteDAO);
        agenda = new AgendaController(compromissoDAO, clienteDAO);
        relatorios = new RelatorioController(custoDAO, vendaDAO);

        while (true) {
            try {
                System.out.println("\n--- SABOR DE CASA ---");
                System.out.println("1 - Clientes");
                System.out.println("2 - Custos");
                System.out.println("3 - Vendas");
                System.out.println("4 - Agenda");
                System.out.println("5 - Relatórios");
                System.out.println("0 - Sair");

                int opcao = lerOpcao("Opção");

                switch (opcao) {
                    case 1:
                        menuClientes();
                        break;
                    case 2:
                        menuCustos();
                        break;
                    case 3:
                        menuVendas();
                        break;
                    case 4:
                        menuAgenda();
                        break;
                    case 5:
                        menuRelatorios();
                        break;
                    case 0:
                        System.out.println("Saindo...");
                        scanner.close();
                        return;
                    default:
                        System.out.println("Opção inválida.");
                }

            } catch (VoltarMenuException e) {
                System.out.println("Operação cancelada. Voltando ao menu...");
            } catch (NumberFormatException | DateTimeParseException e) {
                System.out.println("Erro: valor digitado em formato inválido.");
            } catch (Exception e) {
                System.out.println("Erro inesperado: " + e.getMessage());
            }
        }
    }

    private static void menuClientes() {
        boolean voltar = false;

        while (!voltar) {
            try {
                System.out.println("\n--- CLIENTES ---");
                System.out.println("1 - Cadastrar");
                System.out.println("2 - Listar");
                System.out.println("3 - Atualizar");
                System.out.println("4 - Excluir");
                System.out.println("0 - Voltar");

                int opcao = lerOpcao("Opção");

                switch (opcao) {
                    case 1:
                        clientes.cadastrar(
                                lerTexto("Nome"),
                                lerTexto("Telefone (com DDD)")
                        );
                        System.out.println("Cliente cadastrado com sucesso!");
                        break;

                    case 2:
                        clientes.listar();
                        break;

                    case 3:
                        if (!clientes.temClientes()) {
                            System.out.println("Nenhum cliente cadastrado.");
                            break;
                        }

                        clientes.listar();

                        int idAtualizar = lerInteiro("ID do cliente");
                        clientes.buscar(idAtualizar);

                        String novoNome = lerTexto("Novo nome");
                        String novoTelefone = lerTexto("Novo telefone");

                        clientes.atualizar(
                                idAtualizar,
                                novoNome,
                                novoTelefone
                        );

                        System.out.println("Cliente atualizado!");
                        break;

                    case 4:
                        if (!clientes.temClientes()) {
                            System.out.println("Nenhum cliente cadastrado.");
                            break;
                        }

                        clientes.listar();
                        clientes.excluir(lerInteiro("ID do cliente"));

                        System.out.println("Cliente excluído!");
                        break;

                    case 0:
                        voltar = true;
                        break;

                    default:
                        System.out.println("Opção inválida.");
                }

            } catch (VoltarMenuException e) {
                System.out.println("Operação cancelada. Voltando ao menu...");
            } catch (SistemaException e) {
                System.out.println("Atenção: " + e.getMessage());
            } catch (NumberFormatException | DateTimeParseException e) {
                System.out.println("Erro: valor digitado em formato inválido.");
            }
        }
    }

    private static void menuCustos() {
        boolean voltar = false;

        while (!voltar) {
            try {
                System.out.println("\n--- CUSTOS ---");
                System.out.println("1 - Registrar");
                System.out.println("2 - Listar");
                System.out.println("3 - Atualizar");
                System.out.println("4 - Excluir");
                System.out.println("0 - Voltar");

                int opcao = lerOpcao("Opção");

                switch (opcao) {
                    case 1:
                        lerECadastrarCusto(null);
                        System.out.println("Custo registrado!");
                        break;

                    case 2:
                        custos.listar();
                        break;

                    case 3:
                        if (!custos.temCustos()) {
                            System.out.println("Nenhum custo registrado.");
                            break;
                        }

                        custos.listar();

                        int idCusto = lerInteiro("ID do custo");
                        custos.buscar(idCusto);

                        lerECadastrarCusto(idCusto);

                        System.out.println("Custo atualizado!");
                        break;

                    case 4:
                        if (!custos.temCustos()) {
                            System.out.println("Nenhum custo registrado.");
                            break;
                        }

                        custos.listar();
                        custos.excluir(lerInteiro("ID do custo"));

                        System.out.println("Custo excluído!");
                        break;

                    case 0:
                        voltar = true;
                        break;

                    default:
                        System.out.println("Opção inválida.");
                }

            } catch (VoltarMenuException e) {
                System.out.println("Operação cancelada. Voltando ao menu...");
            } catch (SistemaException e) {
                System.out.println("Atenção: " + e.getMessage());
            } catch (NumberFormatException | DateTimeParseException e) {
                System.out.println("Erro: valor digitado em formato inválido.");
            }
        }
    }

    private static void lerECadastrarCusto(Integer id)
            throws SistemaException {

        String produto = lerTexto("Produto");
        BigDecimal quantidade = lerDecimal("Quantidade");
        UnidadeMedida unidade = lerEnum("Unidade", UnidadeMedida.class);
        LocalDate data = lerData("Data da compra");
        String local = lerTexto("Local da compra");

        BigDecimal unitario =
                lerDecimalOpcional("Valor unitário (opcional)");

        BigDecimal total =
                lerDecimalOpcional("Valor total (opcional)");

        CategoriaCusto categoria =
                lerEnum("Categoria", CategoriaCusto.class);

        if (id == null) {
            custos.registrar(produto, quantidade, unidade, data,
                    local, unitario, total, categoria);
        } else {
            custos.atualizar(id, produto, quantidade, unidade, data,
                    local, unitario, total, categoria);
        }
    }

    private static BigDecimal lerDecimal(String rotulo) {
        return new BigDecimal(
                lerTexto(rotulo).replace(',', '.')
        );
    }

    private static void menuVendas() {
        boolean voltar = false;

        while (!voltar) {
            try {
                System.out.println("\n--- VENDAS ---");
                System.out.println("1 - Registrar");
                System.out.println("2 - Listar");
                System.out.println("3 - Atualizar");
                System.out.println("4 - Excluir");
                System.out.println("0 - Voltar");

                int opcao = lerOpcao("Opção");

                switch (opcao) {
                    case 1:
                        lerECadastrarVenda(null);
                        System.out.println("Venda registrada!");
                        break;

                    case 2:
                        vendas.listar();
                        break;

                    case 3:
                        if (!vendas.temVendas()) {
                            System.out.println("Nenhuma venda registrada.");
                            break;
                        }

                        vendas.listar();

                        int idVenda = lerInteiro("ID da venda");
                        vendas.buscar(idVenda);

                        lerECadastrarVenda(idVenda);

                        System.out.println("Venda atualizada!");
                        break;

                    case 4:
                        if (!vendas.temVendas()) {
                            System.out.println("Nenhuma venda registrada.");
                            break;
                        }

                        vendas.listar();
                        vendas.excluir(lerInteiro("ID da venda"));

                        System.out.println("Venda excluída!");
                        break;

                    case 0:
                        voltar = true;
                        break;

                    default:
                        System.out.println("Opção inválida.");
                }

            } catch (VoltarMenuException e) {
                System.out.println("Operação cancelada. Voltando ao menu...");
            } catch (SistemaException e) {
                System.out.println("Atenção: " + e.getMessage());
            } catch (NumberFormatException | DateTimeParseException e) {
                System.out.println("Erro: valor digitado em formato inválido.");
            }
        }
    }

    private static void lerECadastrarVenda(Integer id)
            throws SistemaException {

        if (!clientes.temClientes()) {
            throw new SistemaException("Nenhum cliente cadastrado!");
        }

        clientes.listar();

        Integer clienteId;

        while (true) {
            clienteId = lerInteiro("ID do cliente");

            try {
                clientes.buscar(clienteId);
                break;
            } catch (SistemaException e) {
                System.out.println("Cliente não encontrado. Digite o ID novamente.");
            }
        }

        LocalDate data = lerData("Data da venda");
        String produto = lerTexto("Produto");

        BigDecimal quantidade =
                lerDecimalOpcional("Quantidade (vazio = 1)");

        if (quantidade == null) {
            quantidade = BigDecimal.ONE;
        }

        BigDecimal unitario =
                lerDecimalOpcional("Valor unitário (opcional)");

        BigDecimal total =
                lerDecimalOpcional("Valor total (opcional)");

        if (id == null) {
            vendas.registrar(clienteId, data, produto,
                    quantidade, unitario, total);
        } else {
            vendas.atualizar(id, clienteId, data, produto,
                    quantidade, unitario, total);
        }
    }

    private static void menuAgenda() {
        boolean voltar = false;

        while (!voltar) {
            try {
                System.out.println("\n--- AGENDA ---");
                System.out.println("1 - Agendar compromisso");
                System.out.println("2 - Listar pendentes");
                System.out.println("3 - Listar todos");
                System.out.println("4 - Marcar como concluído");
                System.out.println("5 - Atualizar");
                System.out.println("6 - Excluir");
                System.out.println("0 - Voltar");

                int opcao = lerOpcao("Opção");

                switch (opcao) {
                    case 1:
                        lerEAgendar(null);
                        System.out.println("Compromisso agendado!");
                        break;

                    case 2:
                        agenda.listarPendentes();
                        break;

                    case 3:
                        agenda.listarTodos();
                        break;

                    case 4:
                        if (!agenda.temCompromissos()) {
                            System.out.println("Nenhum compromisso agendado.");
                            break;
                        }

                        agenda.listarPendentes();
                        agenda.concluir(lerInteiro("ID do compromisso"));

                        System.out.println("Compromisso concluído!");
                        break;

                    case 5:
                        if (!agenda.temCompromissos()) {
                            System.out.println("Nenhum compromisso agendado.");
                            break;
                        }

                        agenda.listarTodos();

                        int idCompromisso = lerInteiro("ID do compromisso");
                        agenda.buscar(idCompromisso);

                        lerEAgendar(idCompromisso);

                        System.out.println("Compromisso atualizado!");
                        break;

                    case 6:
                        if (!agenda.temCompromissos()) {
                            System.out.println("Nenhum compromisso agendado.");
                            break;
                        }

                        agenda.listarTodos();
                        agenda.excluir(lerInteiro("ID do compromisso"));

                        System.out.println("Compromisso excluído!");
                        break;

                    case 0:
                        voltar = true;
                        break;

                    default:
                        System.out.println("Opção inválida.");
                }

            } catch (VoltarMenuException e) {
                System.out.println("Operação cancelada. Voltando ao menu...");
            } catch (SistemaException e) {
                System.out.println("Atenção: " + e.getMessage());
            } catch (NumberFormatException | DateTimeParseException e) {
                System.out.println("Erro: valor digitado em formato inválido.");
            }
        }
    }

    private static void lerEAgendar(Integer id)
            throws SistemaException {

        String titulo = lerTexto("Título");

        TipoCompromisso tipo =
                lerEnum("Tipo", TipoCompromisso.class);

        LocalDateTime dataHora = LocalDateTime.parse(
                lerTexto("Data e hora (dd/mm/aaaa hh:mm)"),
                DATA_HORA
        );

        Integer clienteId = null;

        if (tipo != TipoCompromisso.COMPRA) {
            if (clientes.temClientes()) {
                clientes.listar();

                String texto = lerTexto("ID do cliente (vazio = nenhum)");

                if (!texto.isEmpty()) {
                    clienteId = Integer.valueOf(texto);
                    clientes.buscar(clienteId);
                }
            } else {
                System.out.println("Nenhum cliente cadastrado.");
            }
        }

        if (id == null) {
            agenda.agendar(titulo, tipo, dataHora, clienteId);
        } else {
            agenda.atualizar(id, titulo, tipo, dataHora, clienteId);
        }
    }

    private static void menuRelatorios() {
        boolean voltar = false;

        while (!voltar) {
            try {
                System.out.println("\n--- RELATÓRIOS ---");
                System.out.println("1 - Lucro por mês");
                System.out.println("2 - Custos por categoria");
                System.out.println("3 - Custos por local de compra");
                System.out.println("4 - Produtos mais vendidos");
                System.out.println("5 - Melhores clientes");
                System.out.println("0 - Voltar");

                int opcao = lerOpcao("Opção");

                switch (opcao) {
                    case 1:
                        relatorios.lucroPorMes();
                        break;

                    case 2:
                        relatorios.custosPorCategoria();
                        break;

                    case 3:
                        relatorios.custosPorLocal();
                        break;

                    case 4:
                        relatorios.produtosMaisVendidos();
                        break;

                    case 5:
                        relatorios.melhoresClientes();
                        break;

                    case 0:
                        voltar = true;
                        break;

                    default:
                        System.out.println("Opção inválida.");
                }

            } catch (VoltarMenuException e) {
                System.out.println("Operação cancelada. Voltando ao menu...");
            } catch (NumberFormatException | DateTimeParseException e) {
                System.out.println("Erro: valor digitado em formato inválido.");
            }
        }
    }

    private static String lerTexto(String rotulo) {
        System.out.print(rotulo + " (0 = voltar): ");

        String texto = scanner.nextLine().trim();

        if (texto.equals("0")) {
            throw new VoltarMenuException();
        }

        return texto;
    }

    private static int lerInteiro(String rotulo) {
        return Integer.parseInt(lerTexto(rotulo));
    }

    private static BigDecimal lerDecimalOpcional(String rotulo) {
        String texto = lerTexto(rotulo);

        return texto.isEmpty() ? null :
                new BigDecimal(texto.replace(',', '.'));
    }

    private static LocalDate lerData(String rotulo) {
        String texto = lerTexto(
                rotulo + " (dd/mm/aaaa, vazio = hoje)"
        );

        return texto.isEmpty() ? LocalDate.now() :
                LocalDate.parse(texto, DATA);
    }

    private static int lerOpcao(String rotulo) {
        while (true) {
            System.out.print(rotulo + ": ");

            try {
                return Integer.parseInt(
                        scanner.nextLine().trim()
                );
            } catch (NumberFormatException e) {
                System.out.println("Digite uma opção válida!");
            }
        }
    }

    private static <E extends Enum<E>> E lerEnum(
            String rotulo, Class<E> tipo) {

        E[] valores = tipo.getEnumConstants();

        while (true) {
            System.out.println(rotulo + ":");

            for (int i = 0; i < valores.length; i++) {
                System.out.println((i + 1) + " - " + valores[i]);
            }

            int escolha = lerInteiro("Escolha");

            if (escolha >= 1 && escolha <= valores.length) {
                return valores[escolha - 1];
            }

            System.out.println("Opção inválida. Tente novamente.");
        }
    }
}
