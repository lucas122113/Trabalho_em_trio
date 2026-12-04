package servico;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import modelo.Carro;
import modelo.Moto;
import modelo.Veiculo;
import modelo.Venda;
import pagamento.FormaPagamento;

public class Concessionaria {
    private final String nome;
    private final List<Veiculo> estoque = new ArrayList<>();
    private final List<Venda> vendas = new ArrayList<>();
    private int proximoCodigo = 1;

    public Concessionaria(String nome) {
        this.nome = nome;
        cadastrar(new Carro(gerarCodigo(), "Chevrolet", "Onix LT", 2023, "Prata", 72900.00, 4));
        cadastrar(new Carro(gerarCodigo(), "Hyundai", "HB20 Comfort", 2022, "Branco", 68900.00, 4));
        cadastrar(new Carro(gerarCodigo(), "Toyota", "Corolla XEi", 2021, "Preto", 119900.00, 4));
        cadastrar(new Carro(gerarCodigo(), "Volkswagen", "T-Cross", 2023, "Cinza", 109900.00, 4));
        cadastrar(new Carro(gerarCodigo(), "Fiat", "Argo Drive", 2022, "Vermelho", 65900.00, 4));
        cadastrar(new Carro(gerarCodigo(), "Honda", "Civic Touring", 2020, "Azul", 129900.00, 4));
        cadastrar(new Carro(gerarCodigo(), "Jeep", "Compass Longitude", 2022, "Branco", 139900.00, 4));
        cadastrar(new Carro(gerarCodigo(), "Renault", "Kwid Zen", 2023, "Laranja", 58900.00, 4));
        cadastrar(new Carro(gerarCodigo(), "Nissan", "Kicks Advance", 2021, "Prata", 99900.00, 4));
    }

    public String getNome() { return nome; }
    public List<Veiculo> getEstoque() { return estoque; }
    public List<Venda> getVendas() { return vendas; }
    public int gerarCodigo() { return proximoCodigo++; }

    public void cadastrar(Veiculo veiculo) {
        if (veiculo == null) throw new IllegalArgumentException("Veículo inválido.");
        estoque.add(veiculo);
    }

    public Veiculo buscarEstoque(int codigo) {
        for (Veiculo v : estoque) {
            if (v.getCodigo() == codigo) return v;
        }
        return null;
    }

    public void removerEstoque(int codigo) {
        Veiculo v = buscarEstoque(codigo);
        if (v == null) throw new IllegalArgumentException("Veículo não encontrado no estoque.");
        estoque.remove(v);
    }

    public void vender(int codigo, FormaPagamento pagamento, String cliente) {
        Veiculo v = buscarEstoque(codigo);
        if (v == null) throw new IllegalArgumentException("Veículo não encontrado ou já vendido.");
        if (pagamento == null || !pagamento.processar(v.getPreco()))
            throw new IllegalStateException("Pagamento não aprovado ou valor insuficiente.");
        vendas.add(new Venda(v, pagamento, cliente));
        estoque.remove(v);
    }

    public void relatorio() {
        double faturamento = 0;
        int carros = 0, motos = 0;
        for (Venda venda : vendas) {
            faturamento += venda.getValor();
            if (venda.getVeiculo() instanceof Carro) carros++;
            if (venda.getVeiculo() instanceof Moto) motos++;
        }

        double ticketMedio = vendas.isEmpty() ? 0 : faturamento / vendas.size();
        System.out.println("\n========== RELATÓRIO DE VENDAS ==========");
        System.out.println("Veículos vendidos: " + vendas.size());
        System.out.printf(Locale.forLanguageTag("pt-BR"),
                "Faturamento total: R$ %.2f%n", faturamento);
        System.out.printf(Locale.forLanguageTag("pt-BR"),
                "Ticket médio: R$ %.2f%n", ticketMedio);
        System.out.println("Carros vendidos: " + carros);
        System.out.println("Motos vendidas: " + motos);
        System.out.println("Veículos disponíveis no estoque: " + estoque.size());
        System.out.println("=========================================");
    }
}
