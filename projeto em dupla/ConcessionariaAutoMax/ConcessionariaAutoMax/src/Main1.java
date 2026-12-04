import java.util.Locale;
import java.util.Scanner;

import modelo.Carro;
import modelo.Moto;
import modelo.Veiculo;
import modelo.Venda;
import pagamento.Cartao;
import pagamento.Dinheiro;
import pagamento.FormaPagamento;
import pagamento.Pix;
import servico.Concessionaria;

public class Main1 {
    private static final Scanner sc = new Scanner(System.in);
    private static final Concessionaria concessionaria =
            new Concessionaria("Concessionária AutoMax");

    public static void main(String[] args) {
        int opcao;
        do {
            System.out.println("\n========== " + concessionaria.getNome().toUpperCase() + " ==========");
            System.out.println("1 - Atendimento: comprar um carro");
            System.out.println("2 - Ver veículos disponíveis");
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
        if (tipo != 1 && tipo != 2) {
            System.out.println("Tipo inválido.");
            return;
        }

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
        System.out.println("\n--- VEÍCULOS DISPONÍVEIS ---");
        if (concessionaria.getEstoque().isEmpty()) {
            System.out.println("Nenhum veículo disponível.");
            return;
        }
        for (Veiculo v : concessionaria.getEstoque()) {
            System.out.println(v);
        }
    }

    private static void buscarVeiculo() {
        int codigo = lerInt("Digite o código do veículo: ");
        Veiculo v = concessionaria.buscarEstoque(codigo);
        if (v == null) {
            System.out.println("Veículo não encontrado no estoque.");
        } else {
            System.out.println(v);
        }
    }

    private static void venderVeiculo() {
        System.out.println("\n====================================================");
        System.out.println("       OLÁ! SEJA BEM-VINDO À AUTOMAX VEÍCULOS!");
        System.out.println("====================================================");
        String cliente = lerTexto("Vendedor: Olá! Qual é o seu nome? ");
        System.out.println("Vendedor: Muito prazer, " + cliente
                + "! Será um prazer ajudar você a escolher seu próximo carro.");
        System.out.println("Vendedor: Estes são os modelos que temos disponíveis hoje:");
        listarEstoque();

        if (concessionaria.getEstoque().isEmpty()) return;

        int codigo = lerInt("Vendedor: Qual carro chamou sua atenção? Digite o código: ");
        Veiculo v = concessionaria.buscarEstoque(codigo);
        if (v == null) {
            System.out.println("Vendedor: Desculpe, não encontrei esse veículo no nosso estoque.");
            return;
        }

        System.out.println("\nVendedor: Excelente escolha, " + cliente + "!");
        System.out.println("Vendedor: Vou apresentar os detalhes desse veículo para você:");
        System.out.println(v);
        System.out.printf(Locale.forLanguageTag("pt-BR"),
                "Vendedor: O valor à vista é R$ %.2f.%n", v.getPreco());
        System.out.println("Vendedor: É um modelo disponível para compra imediata.");

        String confirmar = lerTexto("Vendedor: Gostaria de continuar com a compra? (sim/nao): ");
        if (!confirmar.equalsIgnoreCase("sim") && !confirmar.equalsIgnoreCase("s")) {
            System.out.println("Vendedor: Sem problemas! Obrigado pela visita, " + cliente
                    + ". Quando quiser, estaremos à disposição.");
            return;
        }

        // Todas as classes e opções de pagamento permanecem juntas no pacote pagamento.
        System.out.println("\nVendedor: Perfeito! Qual será a forma de pagamento?");
        System.out.println("1 - Dinheiro");
        System.out.println("2 - Cartão");
        System.out.println("3 - PIX");
        int forma = lerInt("Escolha: ");
        FormaPagamento pagamento;

        if (forma == 1) {
            Dinheiro dinheiro = new Dinheiro(lerDouble("Valor recebido: R$ "));
            if (!dinheiro.processar(v.getPreco())) {
                System.out.println("Vendedor: O valor informado não é suficiente. A compra não foi concluída.");
                return;
            }
            pagamento = dinheiro;
            System.out.printf(Locale.forLanguageTag("pt-BR"),
                    "Troco: R$ %.2f%n", dinheiro.getTroco(v.getPreco()));
        } else if (forma == 2) {
            System.out.println("Tipo de cartão:");
            System.out.println("1 - Crédito");
            System.out.println("2 - Débito");
            int tipo = lerInt("Escolha: ");
            if (tipo == 1) {
                int parcelas = lerInt("Parcelas (1 a 24, sem juros): ");
                pagamento = new Cartao("Crédito", parcelas);
            } else if (tipo == 2) {
                pagamento = new Cartao("Débito", 1);
            } else {
                System.out.println("Tipo de cartão inválido.");
                return;
            }
        } else if (forma == 3) {
            pagamento = new Pix();
        } else {
            System.out.println("Forma de pagamento inválida.");
            return;
        }

        concessionaria.vender(codigo, pagamento, cliente);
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
        if (concessionaria.getVendas().isEmpty()) {
            System.out.println("Nenhuma venda realizada.");
            return;
        }
        for (Venda venda : concessionaria.getVendas()) {
            System.out.println("Cliente: " + venda.getCliente());
            System.out.println(venda.getVeiculo());
            System.out.println("Pagamento: " + venda.getPagamento().getDescricao());
            System.out.printf(Locale.forLanguageTag("pt-BR"),
                    "Valor: R$ %.2f%n", venda.getValor());
            System.out.println("-----------------------------------");
        }
    }

    private static int lerInt(String mensagem) {
        while (true) {
            System.out.print(mensagem);
            String entrada = sc.nextLine().trim();
            try {
                return Integer.parseInt(entrada);
            } catch (NumberFormatException e) {
                System.out.println("Digite um número inteiro válido.");
            }
        }
    }

    private static double lerDouble(String mensagem) {
        while (true) {
            System.out.print(mensagem);
            String entrada = sc.nextLine().trim().replace(',', '.');
            try {
                double valor = Double.parseDouble(entrada);
                if (Double.isNaN(valor) || Double.isInfinite(valor)) {
                    throw new NumberFormatException();
                }
                return valor;
            } catch (NumberFormatException e) {
                System.out.println("Digite um valor válido. Exemplo: 45000,00");
            }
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
