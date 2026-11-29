package manutencao.modelo;

import manutencao.util.Formatador;

public interface ItemCusto {

    double calcularCusto();

    default String getCustoFormatado() {
        return Formatador.moeda(calcularCusto());
    }
}
