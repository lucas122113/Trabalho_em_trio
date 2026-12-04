package pagamento;

public interface FormaPagamento {
    boolean processar(double valor);
    String getDescricao();
}
