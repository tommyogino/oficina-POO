package manutencao.modelo;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Manutencao implements ItemCusto {

    private int id;
    private LocalDate data;
    private TipoManutencao tipo;
    private int quilometragem;
    private String descricao;
    private double valorMaoDeObra;
    private List<Peca> pecas;

    public Manutencao(int id, LocalDate data, TipoManutencao tipo, int quilometragem,
                      String descricao, double valorMaoDeObra) {
        if (id <= 0) {
            throw new IllegalArgumentException("O id da manutenção deve ser maior que zero.");
        }
        if (data == null) {
            throw new IllegalArgumentException("A data da manutenção é obrigatória.");
        }
        if (data.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("A data da manutenção não pode estar no futuro.");
        }
        if (tipo == null) {
            throw new IllegalArgumentException("O tipo da manutenção é obrigatório.");
        }
        if (quilometragem < 0) {
            throw new IllegalArgumentException("A quilometragem da manutenção não pode ser negativa.");
        }
        if (valorMaoDeObra < 0) {
            throw new IllegalArgumentException("O valor da mão de obra não pode ser negativo.");
        }
        this.id = id;
        this.data = data;
        this.tipo = tipo;
        this.quilometragem = quilometragem;
        this.descricao = (descricao == null) ? "" : descricao.trim();
        this.valorMaoDeObra = valorMaoDeObra;
        this.pecas = new ArrayList<>();
    }

    public void adicionarPeca(Peca p) {
        if (p == null) {
            throw new IllegalArgumentException("Peça inválida.");
        }
        pecas.add(p);
    }

    public double calcularCustoPecas() {
        double total = 0;
        for (Peca p : pecas) {
            total += p.calcularCusto();
        }
        return total;
    }

    @Override
    public double calcularCusto() {
        return valorMaoDeObra + calcularCustoPecas();
    }

    public int getId() {
        return id;
    }

    public LocalDate getData() {
        return data;
    }

    public TipoManutencao getTipo() {
        return tipo;
    }

    public int getQuilometragem() {
        return quilometragem;
    }

    public String getDescricao() {
        return descricao;
    }

    public double getValorMaoDeObra() {
        return valorMaoDeObra;
    }

    public List<Peca> getPecas() {
        return Collections.unmodifiableList(pecas);
    }
}
