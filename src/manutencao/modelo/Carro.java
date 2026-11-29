package manutencao.modelo;

public class Carro extends Veiculo {

    private int numeroPortas;

    public Carro(String placa, String marca, String modelo, int ano, int quilometragem,
                 int numeroPortas) {
        super(placa, marca, modelo, ano, quilometragem);
        if (numeroPortas < 2 || numeroPortas > 5) {
            throw new IllegalArgumentException("O número de portas deve estar entre 2 e 5.");
        }
        this.numeroPortas = numeroPortas;
    }

    @Override
    public String getTipo() {
        return "CARRO";
    }

    @Override
    public int getIntervaloTrocaOleoKm() {
        return 10000;
    }

    @Override
    public int getIntervaloRevisaoKm() {
        return 20000;
    }

    public int getNumeroPortas() {
        return numeroPortas;
    }
}
