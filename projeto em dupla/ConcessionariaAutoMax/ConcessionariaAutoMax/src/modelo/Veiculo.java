package modelo;

import java.util.Locale;

public abstract class Veiculo {
    private final int codigo;
    private final String marca;
    private final String modelo;
    private final int ano;
    private final String cor;
    private final double preco;

    public Veiculo(int codigo, String marca, String modelo, int ano, String cor, double preco) {
        if (codigo <= 0) throw new IllegalArgumentException("Código inválido.");
        if (marca == null || marca.trim().isEmpty()) throw new IllegalArgumentException("Informe a marca.");
        if (modelo == null || modelo.trim().isEmpty()) throw new IllegalArgumentException("Informe o modelo.");
        if (ano < 1900 || ano > 2100) throw new IllegalArgumentException("Ano inválido.");
        if (cor == null || cor.trim().isEmpty()) throw new IllegalArgumentException("Informe a cor.");
        if (preco <= 0) throw new IllegalArgumentException("O preço deve ser maior que zero.");
        this.codigo = codigo;
        this.marca = marca.trim();
        this.modelo = modelo.trim();
        this.ano = ano;
        this.cor = cor.trim();
        this.preco = preco;
    }

    public int getCodigo() { return codigo; }
    public String getMarca() { return marca; }
    public String getModelo() { return modelo; }
    public int getAno() { return ano; }
    public String getCor() { return cor; }
    public double getPreco() { return preco; }
    public abstract String getTipo();

    @Override
    public String toString() {
        return String.format(Locale.forLanguageTag("pt-BR"),
                "Código: %d | %s | %s %s | Ano: %d | Cor: %s | Preço: R$ %.2f",
                codigo, getTipo(), marca, modelo, ano, cor, preco);
    }
}
