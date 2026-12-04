package pagamento;

import java.util.Locale;

public class Cartao implements FormaPagamento {
    private final String tipo;
    private final int parcelas;
    private double valorTotal;

    public Cartao(String tipo, int parcelas) {
        if (!tipo.equalsIgnoreCase("Crédito") && !tipo.equalsIgnoreCase("Débito"))
            throw new IllegalArgumentException("Tipo de cartão inválido.");
        if (tipo.equalsIgnoreCase("Débito") && parcelas != 1)
            throw new IllegalArgumentException("Cartão de débito deve ser pago em 1 vez.");
        if (tipo.equalsIgnoreCase("Crédito") && (parcelas < 1 || parcelas > 24))
            throw new IllegalArgumentException("Crédito permitido de 1 a 24 parcelas.");
        this.tipo = tipo;
        this.parcelas = parcelas;
    }

    @Override
    public boolean processar(double valor) {
        this.valorTotal = valor;
        return true;
    }

    @Override
    public String getDescricao() {
        if (tipo.equalsIgnoreCase("Crédito")) {
            return String.format(Locale.forLanguageTag("pt-BR"),
                    "Cartão de crédito em %dx sem juros (R$ %.2f por parcela)",
                    parcelas, valorTotal / parcelas);
        }
        return "Cartão de débito";
    }
}
