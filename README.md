# oficina-POO – AutoLog

Sistema de Controle de Manutenção de Veículos — trabalho de conclusão da disciplina de Programação Orientada a Objetos I (Univille, 2026).

A documentação completa (requisitos, diagrama UML e formato dos arquivos) está no [`index.html`](index.html), publicado no GitHub Pages.

## Equipe e divisão do trabalho

| Parte | Tema | Arquivos | Responsável |
|---|---|---|---|
| 1 | Veículos e utilitários | `modelo/ItemCusto`, `modelo/Veiculo`, `modelo/Carro`, `modelo/Moto`, `util/Formatador` | _a definir_ |
| 2 | Manutenções e peças | `modelo/TipoManutencao`, `modelo/Manutencao`, `modelo/Peca` | _a definir_ |
| 3 | Regras e persistência | `servico/Oficina`, `persistencia/RepositorioArquivo`, `dados/` | _a definir_ |
| 4 | Interface e execução | `ui/Menu`, `Main`, `executar.bat`, `executar.sh` | _a definir_ |
| Doc | Documentação | `index.html` | _a definir_ |

## Como executar

Requer **Java 17 ou superior**. Na raiz do projeto:

```
javac -encoding UTF-8 -d bin src/manutencao/*.java src/manutencao/*/*.java
java -cp bin manutencao.Main
```

Ou use os scripts `executar.bat` (Windows) e `executar.sh` (Linux/macOS).
