package pagamento;

public class Dinheiro implements FormaPagamento {
    private final double recebido;

    public Dinheiro(double recebido) {
        if (recebido < 0) throw new IllegalArgumentException("Valor recebido inválido.");
        this.recebido = recebido;
    }

    @Override public boolean processar(double valor) { return recebido >= valor; }
    public double getTroco(double valor) { return recebido - valor; }
    @Override public String getDescricao() { return "Dinheiro"; }
}
