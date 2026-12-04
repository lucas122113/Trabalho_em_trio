import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Scanner;

public class Main1 {
    private static final Scanner sc = new Scanner(System.in);
    private static final Concessionaria concessionaria = new Concessionaria("Concessionária AutoMax");

    // Classe abstrata: representa qualquer veículo da concessionária.
    static abstract class Veiculo {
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
            if (ano < 1900 || ano > 2029) throw new IllegalArgumentException("Ano inválido.");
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

    static class Carro extends Veiculo {
        private final int portas;
        public Carro(int codigo, String marca, String modelo, int ano, String cor, double preco, int portas) {
            super(codigo, marca, modelo, ano, cor, preco);
            if (portas < 2 || portas > 5) throw new IllegalArgumentException("Quantidade de portas inválida.");
            this.portas = portas;
        }
        public int getPortas() { return portas; }
        @Override public String getTipo() { return "Carro"; }
        @Override public String toString() { return super.toString() + " | Portas: " + portas; }
    }

    static class Moto extends Veiculo {
        private final int cilindradas;
        public Moto(int codigo, String marca, String modelo, int ano, String cor, double preco, int cilindradas) {
            super(codigo, marca, modelo, ano, cor, preco);
            if (cilindradas <= 0) throw new IllegalArgumentException("Cilindradas devem ser maiores que zero.");
            this.cilindradas = cilindradas;
        }
        public int getCilindradas() { return cilindradas; }
        @Override public String getTipo() { return "Moto"; }
        @Override public String toString() { return super.toString() + " | Cilindradas: " + cilindradas + " cc"; }
    }

    // Interface e implementações de pagamento (simulação acadêmica).
    interface FormaPagamento {
        boolean processar(double valor);
        String getDescricao();
    }

    static class Dinheiro implements FormaPagamento {
        private final double recebido;
        public Dinheiro(double recebido) {
            if (recebido < 0) throw new IllegalArgumentException("Valor recebido inválido.");
            this.recebido = recebido;
        }
        @Override public boolean processar(double valor) { return recebido >= valor; }
        public double getTroco(double valor) { return recebido - valor; }
        @Override public String getDescricao() { return "Dinheiro"; }
    }

    static class Cartao implements FormaPagamento {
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
        @Override public boolean processar(double valor) {
            this.valorTotal = valor;
            return true;
        }
        @Override public String getDescricao() {
            if (tipo.equalsIgnoreCase("Crédito")) {
                return String.format(Locale.forLanguageTag("pt-BR"),
                    "Cartão de crédito em %dx sem juros (R$ %.2f por parcela)", parcelas, valorTotal / parcelas);
            }
            return "Cartão de débito";
        }
    }

    static class Pix implements FormaPagamento {
        @Override public boolean processar(double valor) { return true; }
        @Override public String getDescricao() { return "PIX"; }
    }

    static class Venda {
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

    static class Concessionaria {
        private final String nome;
        private final List<Veiculo> estoque = new ArrayList<>();
        private final List<Venda> vendas = new ArrayList<>();
        private int proximoCodigo = 1;

        public Concessionaria(String nome) {
            this.nome = nome;
            // Estoque inicial para o atendimento de vendas já funcionar ao abrir o programa.
            cadastrar(new Carro(gerarCodigo(), "Chevrolet", "Onix LT", 2023, "Prata", 72900.00, 4));
            cadastrar(new Carro(gerarCodigo(), "Hyundai", "HB20 Comfort", 2022, "Branco", 68900.00, 4));
            cadastrar(new Carro(gerarCodigo(), "Toyota", "Corolla XEi", 2021, "Preto", 119900.00, 4));
            cadastrar(new Carro(gerarCodigo(), "Volkswagen", "T-Cross", 2023, "Cinza", 109900.00, 4));
            cadastrar(new Carro(gerarCodigo(), "Fiat", "Argo Drive", 2022, "Vermelho", 65900.00, 4));
            cadastrar(new Carro(gerarCodigo(), "Honda", "Civic Touring", 2020, "Azul", 129900.00, 4));
            cadastrar(new Carro(gerarCodigo(), "Jeep", "Compass Longitude", 2022, "Branco", 139900.00, 4));
            cadastrar(new Carro(gerarCodigo(), "Renault", "Kwid Zen", 2023, "Laranja", 58900.00, 4));
            cadastrar(new Carro(gerarCodigo(), "Nissan", "Kicks Advance", 2021, "Prata", 99900.00, 4));
            cadastrar(new Carro(gerarCodigo(), "Honda", "HR-V EXL", 2022, "Cinza", 124900.00, 4));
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
            for (Veiculo v : estoque) if (v.getCodigo() == codigo) return v;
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
            System.out.printf(Locale.forLanguageTag("pt-BR"), "Faturamento total: R$ %.2f%n", faturamento);
            System.out.printf(Locale.forLanguageTag("pt-BR"), "Ticket médio: R$ %.2f%n", ticketMedio);
            System.out.println("Carros vendidos: " + carros);
            System.out.println("Motos vendidas: " + motos);
            System.out.println("Veículos disponíveis no estoque: " + estoque.size());
            System.out.println("=========================================");
        }
    }

    public static void main(String[] args) {
        int opcao;
        do {
            System.out.println("\n========== " + concessionaria.getNome().toUpperCase() + " ==========");
            System.out.println("1 - Atendimento: comprar um carro");
            System.out.println("2 - Ver carros disponíveis");
            System.out.println("3 - Buscar veículo pelo código");
            System.out.println("4 - Cadastrar veículo no estoque");
            System.out.println("5 - Listar veículos vendidos");
            System.out.println("6 - Relatório de vendas");
            System.out.println("0 - Sair");
            opcao = lerInt("Escolha uma opção: ");
            try {
                switch (opcao) {
                    case 1: venderVeiculo(); break;
                    case 2: listarEstoque(); break;
                    case 3: buscarVeiculo(); break;
                    case 4: cadastrarVeiculo(); break;
                    case 5: listarVendidos(); break;
                    case 6: concessionaria.relatorio(); break;
                    case 0: System.out.println("Sistema encerrado. Até logo!"); break;
                    default: System.out.println("Opção inválida!");
                }
            } catch (Exception e) {
                System.out.println("Atenção: " + e.getMessage());
            }
        } while (opcao != 0);
    }

    private static void cadastrarVeiculo() {
        System.out.println("\n--- CADASTRAR VEÍCULO ---");
        System.out.println("1 - Carro");
        System.out.println("2 - Moto");
        int tipo = lerInt("Tipo: ");
        if (tipo != 1 && tipo != 2) { System.out.println("Tipo inválido."); return; }
        String marca = lerTexto("Marca: ");
        String modelo = lerTexto("Modelo: ");
        int ano = lerInt("Ano: ");
        String cor = lerTexto("Cor: ");
        double preco = lerDouble("Preço (R$): ");
        int codigo = concessionaria.gerarCodigo();
        Veiculo veiculo;
        if (tipo == 1) {
            int portas = lerInt("Quantidade de portas (2 a 5): ");
            veiculo = new Carro(codigo, marca, modelo, ano, cor, preco, portas);
        } else {
            int cilindradas = lerInt("Cilindradas: ");
            veiculo = new Moto(codigo, marca, modelo, ano, cor, preco, cilindradas);
        }
        concessionaria.cadastrar(veiculo);
        System.out.println("Veículo cadastrado com sucesso! Código: " + codigo);
    }

    private static void listarEstoque() {
        System.out.println("\n========== VEÍCULOS DISPONÍVEIS ==========");
        if (concessionaria.getEstoque().isEmpty()) {
            System.out.println("Nenhum veículo disponível.");
            return;
        }

        for (Veiculo v : concessionaria.getEstoque()) {
            System.out.println(v);
            System.out.println("------------------------------------------");
            System.out.println();
        }
    }

    private static void buscarVeiculo() {
        int codigo = lerInt("Digite o código do veículo: ");
        Veiculo v = concessionaria.buscarEstoque(codigo);
        if (v == null) System.out.println("Veículo não encontrado no estoque.");
        else System.out.println(v);
    }

    private static void removerVeiculo() {
        int codigo = lerInt("Código do veículo que deseja remover: ");
        concessionaria.removerEstoque(codigo);
        System.out.println("Veículo removido do estoque.");
    }

    private static void venderVeiculo() {
        System.out.println("\n====================================================");
        System.out.println("       OLÁ! SEJA BEM-VINDO À AUTOMAX VEÍCULOS!");
        System.out.println("====================================================");

        String cliente = lerTexto("Vendedor: Olá! Qual é o seu nome? ");
        System.out.println("Vendedor: Muito prazer, " + cliente + "! Será um prazer ajudar você.");

        Veiculo v = null;

        // Escolha do veículo: 0 volta ao menu principal.
        while (v == null) {
            System.out.println("\nVendedor: Estes são os modelos disponíveis:");
            listarEstoque();
            if (concessionaria.getEstoque().isEmpty()) return;

            int codigo = lerInt("Digite o código do carro (0 para voltar ao menu): ");
            if (codigo == 0) return;

            v = concessionaria.buscarEstoque(codigo);
            if (v == null) {
                System.out.println("Veículo não encontrado. Tente novamente ou digite 0 para voltar.");
            }
        }

        // Confirmação: 0 permite escolher outro veículo.
        while (true) {
            System.out.println("\nVendedor: Excelente escolha, " + cliente + "!");
            System.out.println(v);
            System.out.printf(Locale.forLanguageTag("pt-BR"),
                "Vendedor: O valor à vista é R$ %.2f.%n", v.getPreco());
            System.out.println("1 - Continuar com a compra");
            System.out.println("2 - Escolher outro veículo");
            System.out.println("0 - Voltar ao menu principal");

            int confirmar = lerInt("Escolha: ");
            if (confirmar == 0) return;
            if (confirmar == 2) {
                v = null;
                while (v == null) {
                    listarEstoque();
                    if (concessionaria.getEstoque().isEmpty()) return;
                    int codigo = lerInt("Digite o código do novo veículo (0 para voltar): ");
                    if (codigo == 0) return;
                    v = concessionaria.buscarEstoque(codigo);
                    if (v == null) System.out.println("Veículo não encontrado. Tente novamente.");
                }
                continue;
            }
            if (confirmar == 1) break;
            System.out.println("Opção inválida. Escolha 1, 2 ou 0.");
        }

        FormaPagamento pagamento = null;

        // Forma de pagamento: 0 volta à confirmação do veículo.
        while (pagamento == null) {
            System.out.println("\nVendedor: Qual será a forma de pagamento?");
            System.out.println("1 - Dinheiro");
            System.out.println("2 - Cartão");
            System.out.println("3 - PIX");
            System.out.println("0 - Voltar ao menu principal");

            int forma = lerInt("Escolha: ");

            if (forma == 0) {
                System.out.println("Voltando ao menu principal...");
                return;
            } else if (forma == 1) {
                double recebido = lerDouble("Valor recebido: R$ ");
                Dinheiro dinheiro = new Dinheiro(recebido);
                if (!dinheiro.processar(v.getPreco())) {
                    System.out.println("Valor insuficiente. Tente novamente ou escolha outra forma de pagamento.");
                    continue;
                }
                pagamento = dinheiro;
                System.out.printf(Locale.forLanguageTag("pt-BR"),
                    "Troco: R$ %.2f%n", dinheiro.getTroco(v.getPreco()));

            } else if (forma == 2) {
                // Tipo do cartão: 0 volta às formas de pagamento.
                boolean voltarFormaPagamento = false;
                while (pagamento == null && !voltarFormaPagamento) {
                    System.out.println("\nTipo de cartão:");
                    System.out.println("1 - Crédito");
                    System.out.println("2 - Débito");
                    System.out.println("0 - Voltar às formas de pagamento");

                    int tipo = lerInt("Escolha: ");

                    if (tipo == 0) {
                        voltarFormaPagamento = true;
                    } else if (tipo == 1) {
                        // Parcelas: 0 volta à escolha do tipo de cartão.
                        while (pagamento == null) {
                            System.out.println("\nParcelamento no crédito (sem juros):");
                            System.out.println("Você pode escolher de 1 até 24 parcelas.");
                            System.out.println("0 - Voltar para escolher o tipo de cartão");

                            int parcelas = lerInt("Quantidade de parcelas: ");
                            if (parcelas == 0) break;

                            if (parcelas < 1 || parcelas > 24) {
                                System.out.println("Escolha uma quantidade entre 1 e 24 parcelas.");
                                continue;
                            }

                            pagamento = new Cartao("Crédito", parcelas);
                        }
                    } else if (tipo == 2) {
                        pagamento = new Cartao("Débito", 1);
                    } else {
                        System.out.println("Tipo inválido. Escolha 1, 2 ou 0.");
                    }
                }
            } else if (forma == 3) {
                pagamento = new Pix();
            } else {
                System.out.println("Forma de pagamento inválida. Tente novamente.");
            }
        }

        concessionaria.vender(v.getCodigo(), pagamento, cliente);
        System.out.println("\n====================================================");
        System.out.println("             COMPRA REALIZADA COM SUCESSO!");
        System.out.println("====================================================");
        System.out.println("Cliente: " + cliente);
        System.out.println("Veículo: " + v.getMarca() + " " + v.getModelo());
        System.out.printf(Locale.forLanguageTag("pt-BR"),
            "Valor pago: R$ %.2f%n", v.getPreco());
        System.out.println("Pagamento: " + pagamento.getDescricao());
        System.out.println("Vendedor: Parabéns pela aquisição, " + cliente
            + "! A equipe AutoMax agradece pela preferência.");
        System.out.println("====================================================");
    }

    private static void listarVendidos() {
        System.out.println("\n--- VEÍCULOS VENDIDOS ---");
        if (concessionaria.getVendas().isEmpty()) { System.out.println("Nenhuma venda realizada."); return; }
        for (Venda venda : concessionaria.getVendas()) {
            System.out.println("Cliente: " + venda.getCliente());
            System.out.println(venda.getVeiculo());
            System.out.println("Pagamento: " + venda.getPagamento().getDescricao());
            System.out.printf(Locale.forLanguageTag("pt-BR"), "Valor: R$ %.2f%n", venda.getValor());
            System.out.println("-----------------------------------");
        }
    }

    private static int lerInt(String mensagem) {
        while (true) {
            System.out.print(mensagem);
            String entrada = sc.nextLine().trim();
            try { return Integer.parseInt(entrada); }
            catch (NumberFormatException e) { System.out.println("Digite um número inteiro válido."); }
        }
    }

    private static double lerDouble(String mensagem) {
        while (true) {
            System.out.print(mensagem);
            String entrada = sc.nextLine().trim().replace(',', '.');
            try {
                double valor = Double.parseDouble(entrada);
                if (Double.isNaN(valor) || Double.isInfinite(valor)) throw new NumberFormatException();
                return valor;
            } catch (NumberFormatException e) { System.out.println("Digite um valor válido. Exemplo: 45000,00"); }
        }
    }

    private static String lerTexto(String mensagem) {
        while (true) {
            System.out.print(mensagem);
            String texto = sc.nextLine().trim();
            if (!texto.isEmpty()) return texto;
            System.out.println("Este campo não pode ficar vazio.");
        }
    }
}
