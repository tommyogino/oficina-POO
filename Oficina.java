package manutencao.servico;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import manutencao.modelo.Manutencao;
import manutencao.modelo.Peca;
import manutencao.modelo.TipoManutencao;
import manutencao.modelo.Veiculo;
import manutencao.persistencia.RepositorioArquivo;
import manutencao.util.Formatador;

public class Oficina {

    // faltando até essa distância, a manutenção é considerada PRÓXIMA
    private static final int MARGEM_ALERTA_KM = 1000;

    private String nome;
    private List<Veiculo> veiculos;
    private RepositorioArquivo repositorio;
    private int proximoIdManutencao;

    public Oficina(String nome, RepositorioArquivo repositorio) {
        if (nome == null || nome.isBlank()) {
            throw new IllegalArgumentException("O nome da oficina é obrigatório.");
        }
        if (repositorio == null) {
            throw new IllegalArgumentException("O repositório é obrigatório.");
        }
        this.nome = nome.trim();
        this.repositorio = repositorio;
        try {
            this.veiculos = new ArrayList<>(repositorio.carregar());
        } catch (IOException e) {
            throw new UncheckedIOException("Erro ao carregar os dados: " + e.getMessage(), e);
        }
        this.proximoIdManutencao = calcularProximoId();
    }

    private int calcularProximoId() {
        int maior = 0;
        for (Veiculo v : veiculos) {
            for (Manutencao m : v.getHistorico()) {
                maior = Math.max(maior, m.getId());
            }
        }
        return maior + 1;
    }

    // ---------------------------------------------------------------- veículos

    public void cadastrarVeiculo(Veiculo v) {
        if (v == null) {
            throw new IllegalArgumentException("Veículo inválido.");
        }
        if (buscarVeiculo(v.getPlaca()).isPresent()) {
            throw new IllegalArgumentException("Já existe um veículo com a placa " + v.getPlaca() + ".");
        }
        veiculos.add(v);
        salvar();
    }

    public Optional<Veiculo> buscarVeiculo(String placa) {
        String normalizada = Veiculo.normalizarPlaca(placa);
        for (Veiculo v : veiculos) {
            if (v.getPlaca().equals(normalizada)) {
                return Optional.of(v);
            }
        }
        return Optional.empty();
    }

    public Veiculo obterVeiculo(String placa) {
        return buscarVeiculo(placa).orElseThrow(() -> new IllegalArgumentException(
                "Veículo não encontrado: " + Veiculo.normalizarPlaca(placa) + "."));
    }

    public List<Veiculo> listarVeiculos() {
        return Collections.unmodifiableList(veiculos);
    }

    public void atualizarQuilometragem(String placa, int km) {
        obterVeiculo(placa).atualizarQuilometragem(km);
        salvar();
    }

    // a confirmação do usuário (RF04) é feita pelo Menu antes de chamar este método
    public Veiculo removerVeiculo(String placa) {
        Veiculo v = obterVeiculo(placa);
        veiculos.remove(v);
        salvar();
        return v;
    }

    // ---------------------------------------------------------------- manutenções

    public Manutencao registrarManutencao(String placa, TipoManutencao tipo, LocalDate data,
                                          int km, String descricao, double maoDeObra,
                                          List<Peca> pecas) {
        Veiculo v = obterVeiculo(placa);

        // monta a manutenção completa antes de alterar o veículo:
        // se algo for inválido, nada fica pela metade
        Manutencao m = new Manutencao(proximoIdManutencao, data, tipo, km, descricao, maoDeObra);
        if (pecas != null) {
            for (Peca p : pecas) {
                m.adicionarPeca(p);
            }
        }

        // manutenção feita com km acima da atual: o odômetro do veículo é atualizado
        if (km > v.getQuilometragem()) {
            v.atualizarQuilometragem(km);
        }
        v.adicionarManutencao(m);
        proximoIdManutencao++;
        salvar();
        return m;
    }

    // ---------------------------------------------------------------- alertas (RF07)

    public List<String> gerarAlertas() {
        List<String> alertas = new ArrayList<>();
        for (Veiculo v : veiculos) {
            String identificacao = v.getPlaca() + " (" + v.getMarca() + " " + v.getModelo() + ")";
            for (TipoManutencao tipo : TipoManutencao.values()) {
                if (tipo.isPeriodica()) {
                    alertas.add(identificacao + " - " + tipo.getDescricao() + ": "
                            + descreverSituacao(v, tipo));
                }
            }
        }
        return alertas;
    }

    private String descreverSituacao(Veiculo v, TipoManutencao tipo) {
        int proxima = v.calcularProximaManutencaoKm(tipo);
        if (proxima < 0) {
            return "SEM REGISTRO";
        }
        int faltam = proxima - v.getQuilometragem();
        String previsto = "prevista para " + Formatador.km(proxima);
        if (faltam < 0) {
            return "VENCIDA (" + previsto + ", atrasada " + Formatador.km(-faltam) + ")";
        }
        if (faltam <= MARGEM_ALERTA_KM) {
            return "PRÓXIMA (" + previsto + ", faltam " + Formatador.km(faltam) + ")";
        }
        return "OK (" + previsto + ", faltam " + Formatador.km(faltam) + ")";
    }

    // ---------------------------------------------------------------- custos (RF08)

    public double calcularCustoTotal() {
        double total = 0;
        for (Veiculo v : veiculos) {
            total += v.calcularCusto();
        }
        return total;
    }

    // traz todos os tipos, inclusive os sem gasto (R$ 0,00)
    public Map<TipoManutencao, Double> calcularCustoPorTipo() {
        Map<TipoManutencao, Double> custos = new EnumMap<>(TipoManutencao.class);
        for (TipoManutencao tipo : TipoManutencao.values()) {
            custos.put(tipo, 0.0);
        }
        for (Veiculo v : veiculos) {
            for (Manutencao m : v.getHistorico()) {
                custos.merge(m.getTipo(), m.calcularCusto(), Double::sum);
            }
        }
        return custos;
    }

    // ---------------------------------------------------------------- persistência (RF09)

    private void salvar() {
        try {
            repositorio.salvar(veiculos);
        } catch (IOException e) {
            throw new UncheckedIOException("Erro ao gravar os dados: " + e.getMessage(), e);
        }
    }

    public String getNome() {
        return nome;
    }
}
