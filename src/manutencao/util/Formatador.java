package manutencao.util;

import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public final class Formatador {

    private Formatador() {
    }

    public static String moeda(double valor) {
        NumberFormat formato = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("pt-BR"));
        // o java coloca um espaço especial depois do R$
        return formato.format(valor).replace(' ', ' ');
    }

    public static String km(int km) {
        NumberFormat formato = NumberFormat.getIntegerInstance(Locale.forLanguageTag("pt-BR"));
        return formato.format(km) + " km";
    }

    public static String data(LocalDate d) {
        if (d == null) {
            throw new IllegalArgumentException("Data não informada.");
        }
        return d.format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
    }
}
