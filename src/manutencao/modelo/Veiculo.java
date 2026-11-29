package manutencao.modelo;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

public abstract class Veiculo implements ItemCusto {

    private String placa;
    private String marca;
    private String modelo;
    private int ano;
    private int quilometragem;
    private List<Manutencao> historico;

    public Veiculo(String placa, String marca, String modelo, int ano, int quilometragem) {
        String placaNormalizada = normalizarPlaca(placa);
        // AAA9999 (antiga) ou AAA9A99 (mercosul)
        if (!placaNormalizada.matches("[A-Z]{3}[0-9][A-Z0-9][0-9]{2}")) {
            throw new IllegalArgumentException(
                    "Placa inválida: use o padrão antigo (AAA9999) ou Mercosul (AAA9A99).");
        }
        if (marca == null || marca.isBlank()) {
            throw new IllegalArgumentException("A marca é obrigatória.");
        }
        if (modelo == null || modelo.isBlank()) {
            throw new IllegalArgumentException("O modelo é obrigatório.");
        }
        int anoMaximo = LocalDate.now().getYear() + 1;
        if (ano < 1900 || ano > anoMaximo) {
            throw new IllegalArgumentException("Ano inválido: deve estar entre 1900 e " + anoMaximo + ".");
        }
        if (quilometragem < 0) {
            throw new IllegalArgumentException("A quilometragem não pode ser negativa.");
        }
        this.placa = placaNormalizada;
        this.marca = marca.trim();
        this.modelo = modelo.trim();
        this.ano = ano;
        this.quilometragem = quilometragem;
        this.historico = new ArrayList<>();
    }

    public abstract String getTipo();

    public abstract int getIntervaloTrocaOleoKm();

    public abstract int getIntervaloRevisaoKm();

    public void atualizarQuilometragem(int km) {
        if (km < quilometragem) {
            throw new IllegalArgumentException("A nova quilometragem (" + km
                    + ") não pode ser menor que a atual (" + quilometragem + ").");
        }
        this.quilometragem = km;
    }

    public void adicionarManutencao(Manutencao m) {
        if (m == null) {
            throw new IllegalArgumentException("Manutenção inválida.");
        }
        historico.add(m);
        historico.sort(Comparator.comparing(Manutencao::getData)
                .thenComparingInt(Manutencao::getId));
    }

    public Optional<Manutencao> getUltimaManutencao(TipoManutencao t) {
        for (int i = historico.size() - 1; i >= 0; i--) {
            Manutencao m = historico.get(i);
            if (m.getTipo() == t) {
                return Optional.of(m);
            }
        }
        return Optional.empty();
    }

    public int calcularProximaManutencaoKm(TipoManutencao t) {
        if (t == null || !t.isPeriodica()) {
            throw new IllegalArgumentException(
                    "Só é possível calcular a próxima manutenção para troca de óleo ou revisão.");
        }
        Optional<Manutencao> ultima = getUltimaManutencao(t);
        if (ultima.isEmpty()) {
            return -1;
        }
        int intervalo = switch (t) {
            case TROCA_OLEO -> getIntervaloTrocaOleoKm();
            case REVISAO -> getIntervaloRevisaoKm();
            default -> throw new IllegalArgumentException("Tipo de manutenção não periódico.");
        };
        return ultima.get().getQuilometragem() + intervalo;
    }

    @Override
    public double calcularCusto() {
        double total = 0;
        for (Manutencao m : historico) {
            total += m.calcularCusto();
        }
        return total;
    }

    public static String normalizarPlaca(String placa) {
        if (placa == null) {
            throw new IllegalArgumentException("A placa é obrigatória.");
        }
        return placa.toUpperCase().replaceAll("[\\s-]", "");
    }

    public String getPlaca() {
        return placa;
    }

    public String getMarca() {
        return marca;
    }

    public String getModelo() {
        return modelo;
    }

    public int getAno() {
        return ano;
    }

    public int getQuilometragem() {
        return quilometragem;
    }

    public List<Manutencao> getHistorico() {
        return Collections.unmodifiableList(historico);
    }
}
