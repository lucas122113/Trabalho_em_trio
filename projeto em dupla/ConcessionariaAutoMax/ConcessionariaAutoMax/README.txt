CONCESSIONÁRIA AUTOMAX - PROJETO JAVA

Estrutura:
src/
  Main1.java
  modelo/
    Veiculo.java
    Carro.java
    Moto.java
    Venda.java
  pagamento/
    FormaPagamento.java
    Dinheiro.java
    Cartao.java
    Pix.java
  servico/
    Concessionaria.java

A pasta pagamento contém juntas todas as classes relacionadas às formas de pagamento,
conforme solicitado.

Como executar pelo terminal:
1. Abra o terminal na pasta do projeto.
2. Compile:
   javac -d out src/Main1.java src/modelo/*.java src/pagamento/*.java src/servico/*.java
3. Execute:
   java -cp out Main1

Se estiver usando uma IDE, importe a pasta do projeto e execute a classe Main1.
