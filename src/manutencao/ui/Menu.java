package manutencao.ui;

import java.io.UncheckedIOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

import manutencao.modelo.Carro;
import manutencao.modelo.Manutencao;
import manutencao.modelo.Moto;
import manutencao.modelo.Peca;
import manutencao.modelo.TipoManutencao;
import manutencao.modelo.Veiculo;
import manutencao.servico.Oficina;
import manutencao.util.Formatador;

/**
 * Responsável pela interação com o usuário via terminal.
 */
public class Menu {

    private static final DateTimeFormatter FORMATO_DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final String LINHA = "------------------------------------------------------------";

    private final Oficina oficina;
    private final Scanner entrada;

    public Menu(Oficina oficina, Scanner entrada) {
        this.oficina = oficina;
        this.entrada = entrada;
    }

    public void iniciar() {
        System.out.println();
        System.out.println("============================================================");
        System.out.println("   " + oficina.getNome() + " - Controle de Manutenção de Veículos");
        System.out.println("============================================================");

        int opcao;
        do {
            exibirOpcoes();
            opcao = lerInteiro("Escolha uma opção: ", 0, 8);
            System.out.println();
            try {
                executar(opcao);
            } catch (IllegalArgumentException e) {
                System.out.println("Erro: " + e.getMessage());
            } catch (UncheckedIOException e) {
                System.out.println("Erro de arquivo: " + e.getMessage());
            }
        } while (opcao != 0);
    }

    private void exibirOpcoes() {
        System.out.println();
        System.out.println(LINHA);
        System.out.println(" 1 - Cadastrar veículo");
        System.out.println(" 2 - Listar veículos");
        System.out.println(" 3 - Atualizar quilometragem");
        System.out.println(" 4 - Remover veículo");
        System.out.println(" 5 - Registrar manutenção");
        System.out.println(" 6 - Consultar histórico de um veículo");
        System.out.println(" 7 - Alertas de próxima manutenção");
        System.out.println(" 8 - Relatório de custos");
        System.out.println(" 0 - Sair");
        System.out.println(LINHA);
    }

    private void executar(int opcao) {
        switch (opcao) {
            case 1 -> cadastrarVeiculo();
            case 2 -> listarVeiculos();
            case 3 -> atualizarQuilometragem();
            case 4 -> removerVeiculo();
            case 5 -> registrarManutencao();
            case 6 -> consultarHistorico();
            case 7 -> exibirAlertas();
            case 8 -> exibirRelatorioCustos();
            case 0 -> System.out.println("Dados salvos. Até logo!");
            default -> System.out.println("Opção inválida.");
        }
    }

    // ===================== OPÇÕES DO MENU =====================

    private void cadastrarVeiculo() {
        System.out.println(">> CADASTRAR VEÍCULO");
        System.out.println("Tipo: 1 - Carro | 2 - Moto");
        int tipo = lerInteiro("Opção: ", 1, 2);

        String placa = lerTexto("Placa (ex.: ABC1D23): ");
        if (oficina.buscarVeiculo(placa).isPresent()) {
            throw new IllegalArgumentException("Já existe um veículo com essa placa.");
        }
        String marca = lerTexto("Marca: ");
        String modelo = lerTexto("Modelo: ");
        int ano = lerInteiro("Ano: ", 1900, LocalDate.now().getYear() + 1);
        int km = lerInteiro("Quilometragem atual: ", 0, Integer.MAX_VALUE);

        Veiculo veiculo;
        if (tipo == 1) {
            int portas = lerInteiro("Número de portas (2 a 5): ", 2, 5);
            veiculo = new Carro(placa, marca, modelo, ano, km, portas);
        } else {
            int cilindradas = lerInteiro("Cilindradas (50 a 2500): ", 50, 2500);
            veiculo = new Moto(placa, marca, modelo, ano, km, cilindradas);
        }

        oficina.cadastrarVeiculo(veiculo);
        System.out.println("Veículo cadastrado com sucesso: " + descrever(veiculo));
    }

    private void listarVeiculos() {
        System.out.println(">> VEÍCULOS CADASTRADOS");
        List<Veiculo> veiculos = oficina.listarVeiculos();
        if (veiculos.isEmpty()) {
            System.out.println("Nenhum veículo cadastrado.");
            return;
        }
        for (Veiculo veiculo : veiculos) {
            System.out.println(descrever(veiculo) + " | " + veiculo.getHistorico().size() + " manutenção(ões)");
        }
        System.out.println("Total: " + veiculos.size() + " veículo(s).");
    }

    private void atualizarQuilometragem() {
        System.out.println(">> ATUALIZAR QUILOMETRAGEM");
        Veiculo veiculo = selecionarVeiculo();
        System.out.println("Quilometragem atual: " + Formatador.km(veiculo.getQuilometragem()));
        int novaKm = lerInteiro("Nova quilometragem: ", 0, Integer.MAX_VALUE);
        oficina.atualizarQuilometragem(veiculo.getPlaca(), novaKm);
        System.out.println("Quilometragem atualizada para " + Formatador.km(novaKm) + ".");
    }

    private void removerVeiculo() {
        System.out.println(">> REMOVER VEÍCULO");
        Veiculo veiculo = selecionarVeiculo();
        System.out.println(descrever(veiculo));
        System.out.println("Atenção: o histórico de " + veiculo.getHistorico().size()
                + " manutenção(ões) também será removido.");
        if (lerConfirmacao("Confirma a remoção? (s/n): ")) {
            oficina.removerVeiculo(veiculo.getPlaca());
            System.out.println("Veículo removido.");
        } else {
            System.out.println("Remoção cancelada.");
        }
    }

    private void registrarManutencao() {
        System.out.println(">> REGISTRAR MANUTENÇÃO");
        Veiculo veiculo = selecionarVeiculo();
        System.out.println("Veículo: " + descrever(veiculo));

        TipoManutencao[] tipos = TipoManutencao.values();
        for (int i = 0; i < tipos.length; i++) {
            System.out.println(" " + (i + 1) + " - " + tipos[i].getDescricao());
        }
        TipoManutencao tipo = tipos[lerInteiro("Tipo de manutenção: ", 1, tipos.length) - 1];

        LocalDate data = lerData("Data (dd/mm/aaaa, Enter = hoje): ");
        int km = lerInteiroComPadrao("Quilometragem no serviço (Enter = "
                + veiculo.getQuilometragem() + "): ", veiculo.getQuilometragem());
        String descricao = lerTextoOpcional("Descrição/observações: ");
        double maoDeObra = lerDecimal("Valor da mão de obra (R$): ");

        List<Peca> pecas = new ArrayList<>();
        while (lerConfirmacao("Adicionar peça? (s/n): ")) {
            String nomePeca = lerTexto("  Nome da peça: ");
            int quantidade = lerInteiro("  Quantidade: ", 1, 1000);
            double valor = lerDecimal("  Valor unitário (R$): ");
            pecas.add(new Peca(nomePeca, quantidade, valor));
        }

        Manutencao manutencao = oficina.registrarManutencao(
                veiculo.getPlaca(), tipo, data, km, descricao, maoDeObra, pecas);
        System.out.println("Manutenção registrada: " + descrever(manutencao));
    }

    private void consultarHistorico() {
        System.out.println(">> HISTÓRICO DE MANUTENÇÕES");
        Veiculo veiculo = selecionarVeiculo();
        System.out.println(descrever(veiculo));
        System.out.println(LINHA);

        if (veiculo.getHistorico().isEmpty()) {
            System.out.println("Nenhuma manutenção registrada para este veículo.");
            return;
        }
        for (Manutencao m : veiculo.getHistorico()) {
            System.out.println(descrever(m));
            if (!m.getDescricao().isEmpty()) {
                System.out.println("    Descrição: " + m.getDescricao());
            }
            System.out.println("    Mão de obra: " + Formatador.moeda(m.getValorMaoDeObra()));
            for (Peca peca : m.getPecas()) {
                System.out.println("    Peça: " + descrever(peca));
            }
        }
        System.out.println(LINHA);
        System.out.println("Custo total do veículo: " + veiculo.getCustoFormatado());
    }

    private void exibirAlertas() {
        System.out.println(">> ALERTAS DE PRÓXIMA MANUTENÇÃO");
        List<String> alertas = oficina.gerarAlertas();
        if (alertas.isEmpty()) {
            System.out.println("Nenhum veículo cadastrado.");
            return;
        }
        alertas.forEach(System.out::println);
    }

    private void exibirRelatorioCustos() {
        System.out.println(">> RELATÓRIO DE CUSTOS");
        List<Veiculo> veiculos = oficina.listarVeiculos();
        if (veiculos.isEmpty()) {
            System.out.println("Nenhum veículo cadastrado.");
            return;
        }
        System.out.println("Por veículo:");
        for (Veiculo v : veiculos) {
            System.out.printf("  %-8s %-25s %3d serviço(s)  %s%n",
                    v.getPlaca(), v.getMarca() + " " + v.getModelo(),
                    v.getHistorico().size(), v.getCustoFormatado());
        }

        Map<TipoManutencao, Double> porTipo = oficina.calcularCustoPorTipo();
        if (!porTipo.isEmpty()) {
            System.out.println("Por tipo de manutenção:");
            porTipo.forEach((tipo, valor) ->
                    System.out.printf("  %-25s %s%n", tipo.getDescricao(), Formatador.moeda(valor)));
        }
        System.out.println(LINHA);
        System.out.println("TOTAL GERAL: " + Formatador.moeda(oficina.calcularCustoTotal()));
    }

    // ===================== FORMATAÇÃO PARA EXIBIÇÃO =====================

    private String descrever(Veiculo v) {
        String detalhe;
        if (v instanceof Carro carro) {
            detalhe = carro.getNumeroPortas() + " portas";
        } else if (v instanceof Moto moto) {
            detalhe = moto.getCilindradas() + " cc";
        } else {
            detalhe = "";
        }
        return String.format("[%s] %s - %s %s (%d) | %s | %s",
                v.getTipo(), v.getPlaca(), v.getMarca(), v.getModelo(), v.getAno(),
                Formatador.km(v.getQuilometragem()), detalhe);
    }

    private String descrever(Manutencao m) {
        return String.format("#%d | %s | %s | %s | %s",
                m.getId(), Formatador.data(m.getData()), m.getTipo().getDescricao(),
                Formatador.km(m.getQuilometragem()), m.getCustoFormatado());
    }

    private String descrever(Peca p) {
        return String.format("%dx %s (%s cada) = %s",
                p.getQuantidade(), p.getNome(), Formatador.moeda(p.getValorUnitario()), p.getCustoFormatado());
    }

    // ===================== LEITURA DE DADOS =====================

    private Veiculo selecionarVeiculo() {
        if (oficina.listarVeiculos().isEmpty()) {
            throw new IllegalArgumentException("Nenhum veículo cadastrado.");
        }
        return oficina.obterVeiculo(lerTexto("Placa do veículo: "));
    }

    private String lerLinha(String mensagem) {
        System.out.print(mensagem);
        return entrada.nextLine().trim();
    }

    private String lerTexto(String mensagem) {
        while (true) {
            String texto = lerLinha(mensagem);
            if (!texto.isEmpty()) {
                return texto;
            }
            System.out.println("Este campo é obrigatório.");
        }
    }

    private String lerTextoOpcional(String mensagem) {
        return lerLinha(mensagem);
    }

    private int lerInteiro(String mensagem, int minimo, int maximo) {
        while (true) {
            String texto = lerLinha(mensagem).replace(".", "");
            try {
                int valor = Integer.parseInt(texto);
                if (valor >= minimo && valor <= maximo) {
                    return valor;
                }
                System.out.println("Informe um valor entre " + minimo + " e " + maximo + ".");
            } catch (NumberFormatException e) {
                System.out.println("Valor inválido. Digite um número inteiro.");
            }
        }
    }

    private int lerInteiroComPadrao(String mensagem, int padrao) {
        while (true) {
            String texto = lerLinha(mensagem).replace(".", "");
            if (texto.isEmpty()) {
                return padrao;
            }
            try {
                int valor = Integer.parseInt(texto);
                if (valor >= 0) {
                    return valor;
                }
                System.out.println("O valor não pode ser negativo.");
            } catch (NumberFormatException e) {
                System.out.println("Valor inválido. Digite um número inteiro.");
            }
        }
    }

    private double lerDecimal(String mensagem) {
        while (true) {
            String texto = lerLinha(mensagem).replace("R$", "").trim();
            if (texto.contains(",")) {
                texto = texto.replace(".", "").replace(",", "."); // aceita 1.234,56
            }
            try {
                double valor = Double.parseDouble(texto);
                if (valor >= 0) {
                    return valor;
                }
                System.out.println("O valor não pode ser negativo.");
            } catch (NumberFormatException e) {
                System.out.println("Valor inválido. Exemplo: 150,00");
            }
        }
    }

    private LocalDate lerData(String mensagem) {
        while (true) {
            String texto = lerLinha(mensagem);
            if (texto.isEmpty()) {
                return LocalDate.now();
            }
            try {
                LocalDate data = LocalDate.parse(texto, FORMATO_DATA);
                if (!data.isAfter(LocalDate.now())) {
                    return data;
                }
                System.out.println("A data não pode estar no futuro.");
            } catch (DateTimeParseException e) {
                System.out.println("Data inválida. Use o formato dd/mm/aaaa.");
            }
        }
    }

    private boolean lerConfirmacao(String mensagem) {
        while (true) {
            String resposta = lerLinha(mensagem).toLowerCase();
            if (resposta.equals("s") || resposta.equals("sim")) {
                return true;
            }
            if (resposta.equals("n") || resposta.equals("nao") || resposta.equals("não")) {
                return false;
            }
            System.out.println("Responda com s ou n.");
        }
    }
}
