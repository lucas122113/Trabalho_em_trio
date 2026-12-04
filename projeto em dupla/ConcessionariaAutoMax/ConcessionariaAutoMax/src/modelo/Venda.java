package modelo;

import pagamento.FormaPagamento;

public class Venda {
    private final Veiculo veiculo;
    private final FormaPagamento pagamento;
    private final double valor;
    private final String cliente;

    public Venda(Veiculo veiculo, FormaPagamento pagamento, String cliente) {
        this.veiculo = veiculo;
        this.pagamento = pagamento;
        this.valor = veiculo.getPreco();
        this.cliente = cliente;
    }

    public Veiculo getVeiculo() { return veiculo; }
    public double getValor() { return valor; }
    public FormaPagamento getPagamento() { return pagamento; }
    public String getCliente() { return cliente; }
}
