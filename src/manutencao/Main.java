package manutencao;

import java.nio.file.Path;
import java.util.NoSuchElementException;
import java.util.Scanner;

import manutencao.persistencia.RepositorioArquivo;
import manutencao.servico.Oficina;
import manutencao.ui.Menu;

/**
 * Ponto de entrada do sistema AutoLog.
 */
public class Main {

    public static void main(String[] args) {
        RepositorioArquivo repositorio = new RepositorioArquivo(Path.of("dados"));
        Oficina oficina = new Oficina("AutoLog", repositorio);

        try (Scanner entrada = new Scanner(System.in)) {
            new Menu(oficina, entrada).iniciar();
        } catch (NoSuchElementException e) {
            System.out.println();
            System.out.println("Entrada encerrada. Os dados já estão salvos.");
        }
    }
}
