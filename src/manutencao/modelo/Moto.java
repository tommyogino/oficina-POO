package manutencao.modelo;

public class Moto extends Veiculo {

    private int cilindradas;

    public Moto(String placa, String marca, String modelo, int ano, int quilometragem,
                int cilindradas) {
        super(placa, marca, modelo, ano, quilometragem);
        if (cilindradas <= 0) {
            throw new IllegalArgumentException("As cilindradas devem ser maiores que zero.");
        }
        this.cilindradas = cilindradas;
    }

    @Override
    public String getTipo() {
        return "MOTO";
    }

    @Override
    public int getIntervaloTrocaOleoKm() {
        return 3000;
    }

    @Override
    public int getIntervaloRevisaoKm() {
        return 6000;
    }

    public int getCilindradas() {
        return cilindradas;
    }
}
