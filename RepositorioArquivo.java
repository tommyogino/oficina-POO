package manutencao.persistencia;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import manutencao.modelo.Carro;
import manutencao.modelo.Manutencao;
import manutencao.modelo.Moto;
import manutencao.modelo.Peca;
import manutencao.modelo.TipoManutencao;
import manutencao.modelo.Veiculo;

public class RepositorioArquivo {

    private static final String SEPARADOR = ";";

    private Path pasta;
    private Path arquivoVeiculos;
    private Path arquivoManutencoes;
    private Path arquivoPecas;

    public RepositorioArquivo(Path pasta) {
        if (pasta == null) {
            throw new IllegalArgumentException("A pasta de dados é obrigatória.");
        }
        this.pasta = pasta;
        this.arquivoVeiculos = pasta.resolve("veiculos.txt");
        this.arquivoManutencoes = pasta.resolve("manutencoes.txt");
        this.arquivoPecas = pasta.resolve("pecas.txt");
    }

    // ---------------------------------------------------------------- gravação

    public void salvar(List<Veiculo> veiculos) throws IOException {
        Files.createDirectories(pasta);

        List<String> linhasVeiculos = new ArrayList<>();
        List<String> linhasManutencoes = new ArrayList<>();
        List<String> linhasPecas = new ArrayList<>();

        linhasVeiculos.add("# tipo;placa;marca;modelo;ano;quilometragem;portas(carro)/cilindradas(moto)");
        linhasManutencoes.add("# id;placa;data;tipo;quilometragem;maoDeObra;descricao");
        linhasPecas.add("# idManutencao;nome;quantidade;valorUnitario");

        for (Veiculo v : veiculos) {
            linhasVeiculos.add(String.join(SEPARADOR,
                    v.getTipo(),
                    v.getPlaca(),
                    limpar(v.getMarca()),
                    limpar(v.getModelo()),
                    String.valueOf(v.getAno()),
                    String.valueOf(v.getQuilometragem()),
                    String.valueOf(atributoEspecifico(v))));

            for (Manutencao m : v.getHistorico()) {
                linhasManutencoes.add(String.join(SEPARADOR,
                        String.valueOf(m.getId()),
                        v.getPlaca(),
                        m.getData().toString(),
                        m.getTipo().name(),
                        String.valueOf(m.getQuilometragem()),
                        String.valueOf(m.getValorMaoDeObra()),
                        limpar(m.getDescricao())));

                for (Peca p : m.getPecas()) {
                    linhasPecas.add(String.join(SEPARADOR,
                            String.valueOf(m.getId()),
                            limpar(p.getNome()),
                            String.valueOf(p.getQuantidade()),
                            String.valueOf(p.getValorUnitario())));
                }
            }
        }

        gravarArquivo(arquivoVeiculos, linhasVeiculos);
        gravarArquivo(arquivoManutencoes, linhasManutencoes);
        gravarArquivo(arquivoPecas, linhasPecas);
    }

    // grava num arquivo temporário e depois substitui o original,
    // assim um erro no meio da gravação não deixa o arquivo pela metade
    private void gravarArquivo(Path arquivo, List<String> linhas) throws IOException {
        Path temporario = arquivo.resolveSibling(arquivo.getFileName() + ".tmp");
        Files.write(temporario, linhas, StandardCharsets.UTF_8);
        try {
            Files.move(temporario, arquivo,
                    StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
        } catch (AtomicMoveNotSupportedException e) {
            Files.move(temporario, arquivo, StandardCopyOption.REPLACE_EXISTING);
        }
    }

    private int atributoEspecifico(Veiculo v) {
        if (v instanceof Carro c) {
            return c.getNumeroPortas();
        }
        if (v instanceof Moto m) {
            return m.getCilindradas();
        }
        throw new IllegalStateException("Tipo de veículo desconhecido: " + v.getTipo());
    }

    // ---------------------------------------------------------------- leitura

    public List<Veiculo> carregar() throws IOException {
        // 1) veículos, indexados pela placa
        Map<String, Veiculo> veiculosPorPlaca = new LinkedHashMap<>();
        for (String[] campos : lerArquivo(arquivoVeiculos)) {
            try {
                Veiculo v = criarVeiculo(campos);
                if (veiculosPorPlaca.containsKey(v.getPlaca())) {
                    throw new IllegalArgumentException("placa repetida");
                }
                veiculosPorPlaca.put(v.getPlaca(), v);
            } catch (RuntimeException e) {
                avisar(arquivoVeiculos, campos, e);
            }
        }

        // 2) peças, agrupadas pelo id da manutenção
        Map<Integer, List<Peca>> pecasPorManutencao = new HashMap<>();
        for (String[] campos : lerArquivo(arquivoPecas)) {
            try {
                exigirCampos(campos, 4);
                int idManutencao = Integer.parseInt(campos[0]);
                Peca p = new Peca(campos[1],
                        Integer.parseInt(campos[2]),
                        Double.parseDouble(campos[3]));
                pecasPorManutencao.computeIfAbsent(idManutencao, k -> new ArrayList<>()).add(p);
            } catch (RuntimeException e) {
                avisar(arquivoPecas, campos, e);
            }
        }

        // 3) manutenções, ligadas ao veículo e às suas peças
        for (String[] campos : lerArquivo(arquivoManutencoes)) {
            try {
                exigirCampos(campos, 7);
                int id = Integer.parseInt(campos[0]);
                Veiculo v = veiculosPorPlaca.get(Veiculo.normalizarPlaca(campos[1]));
                if (v == null) {
                    throw new IllegalArgumentException("veículo " + campos[1] + " não encontrado");
                }
                Manutencao m = new Manutencao(id,
                        LocalDate.parse(campos[2]),
                        TipoManutencao.valueOf(campos[3]),
                        Integer.parseInt(campos[4]),
                        campos[6],
                        Double.parseDouble(campos[5]));
                for (Peca p : pecasPorManutencao.getOrDefault(id, List.of())) {
                    m.adicionarPeca(p);
                }
                v.adicionarManutencao(m);
            } catch (RuntimeException e) {
                avisar(arquivoManutencoes, campos, e);
            }
        }

        return new ArrayList<>(veiculosPorPlaca.values());
    }

    private Veiculo criarVeiculo(String[] campos) {
        exigirCampos(campos, 7);
        String tipo = campos[0].toUpperCase();
        String placa = campos[1];
        String marca = campos[2];
        String modelo = campos[3];
        int ano = Integer.parseInt(campos[4]);
        int quilometragem = Integer.parseInt(campos[5]);
        int especifico = Integer.parseInt(campos[6]);

        return switch (tipo) {
            case "CARRO" -> new Carro(placa, marca, modelo, ano, quilometragem, especifico);
            case "MOTO" -> new Moto(placa, marca, modelo, ano, quilometragem, especifico);
            default -> throw new IllegalArgumentException("tipo de veículo desconhecido: " + campos[0]);
        };
    }

    private List<String[]> lerArquivo(Path arq) throws IOException {
        List<String[]> registros = new ArrayList<>();
        if (!Files.exists(arq)) {
            return registros;
        }
        for (String linha : Files.readAllLines(arq, StandardCharsets.UTF_8)) {
            String texto = linha.strip();
            if (texto.isEmpty() || texto.startsWith("#")) {
                continue;
            }
            String[] campos = texto.split(SEPARADOR, -1);
            for (int i = 0; i < campos.length; i++) {
                campos[i] = campos[i].trim();
            }
            registros.add(campos);
        }
        return registros;
    }

    // ---------------------------------------------------------------- auxiliares

    // remove caracteres que quebrariam o formato do arquivo (separador e quebras de linha)
    private String limpar(String texto) {
        if (texto == null) {
            return "";
        }
        return texto.replace(SEPARADOR, ",")
                .replaceAll("[\\r\\n]+", " ")
                .trim();
    }

    private void exigirCampos(String[] campos, int quantidade) {
        if (campos.length < quantidade) {
            throw new IllegalArgumentException("esperados " + quantidade
                    + " campos, encontrados " + campos.length);
        }
    }

    private void avisar(Path arquivo, String[] campos, Exception e) {
        System.err.println("Aviso: linha ignorada em " + arquivo.getFileName()
                + " [" + String.join(SEPARADOR, campos) + "]: " + e.getMessage());
    }
}
