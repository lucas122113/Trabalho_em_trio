package modelo;

public class Carro extends Veiculo {
    private final int portas;

    public Carro(int codigo, String marca, String modelo, int ano, String cor,
                 double preco, int portas) {
        super(codigo, marca, modelo, ano, cor, preco);
        if (portas < 2 || portas > 5)
            throw new IllegalArgumentException("Quantidade de portas inválida.");
        this.portas = portas;
    }

    public int getPortas() { return portas; }
    @Override public String getTipo() { return "Carro"; }
    @Override public String toString() { return super.toString() + " | Portas: " + portas; }
}
