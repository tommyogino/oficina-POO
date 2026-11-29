package manutencao.modelo;

public class Peca implements ItemCusto {

    private String nome;
    private int quantidade;
    private double valorUnitario;

    public Peca(String nome, int quantidade, double valorUnitario) {
        if (nome == null || nome.isBlank()) {
            throw new IllegalArgumentException("O nome da peça é obrigatório.");
        }
        if (quantidade <= 0) {
            throw new IllegalArgumentException("A quantidade da peça deve ser maior que zero.");
        }
        if (valorUnitario < 0) {
            throw new IllegalArgumentException("O valor unitário da peça não pode ser negativo.");
        }
        this.nome = nome.trim();
        this.quantidade = quantidade;
        this.valorUnitario = valorUnitario;
    }

    @Override
    public double calcularCusto() {
        return quantidade * valorUnitario;
    }

    public String getNome() {
        return nome;
    }

    public int getQuantidade() {
        return quantidade;
    }

    public double getValorUnitario() {
        return valorUnitario;
    }
}
