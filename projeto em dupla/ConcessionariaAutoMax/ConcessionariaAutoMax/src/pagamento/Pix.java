package pagamento;

public class Pix implements FormaPagamento {
    @Override public boolean processar(double valor) { return true; }
    @Override public String getDescricao() { return "PIX"; }
}
