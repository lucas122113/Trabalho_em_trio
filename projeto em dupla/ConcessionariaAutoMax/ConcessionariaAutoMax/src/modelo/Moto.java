package modelo;

public class Moto extends Veiculo {
    private final int cilindradas;

    public Moto(int codigo, String marca, String modelo, int ano, String cor,
                double preco, int cilindradas) {
        super(codigo, marca, modelo, ano, cor, preco);
        if (cilindradas <= 0)
            throw new IllegalArgumentException("Cilindradas devem ser maiores que zero.");
        this.cilindradas = cilindradas;
    }

    public int getCilindradas() { return cilindradas; }
    @Override public String getTipo() { return "Moto"; }
    @Override public String toString() {
        return super.toString() + " | Cilindradas: " + cilindradas + " cc";
    }
}
