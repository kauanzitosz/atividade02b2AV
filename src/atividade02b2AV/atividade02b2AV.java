package atividade02b2AV;

import java.util.*;

class Produto {
    private String nome;
    private double preco;
    private int estoque;

    public Produto(String nome, double preco, int estoque) {
        this.nome = nome;
        this.preco = preco;
        this.estoque = estoque;
    }

    public String getNome() { return nome; }
    public double getPreco() { return preco; }
    public int getEstoque() { return estoque; }

    public void setEstoque(int estoque) { this.estoque = estoque; }

    @Override
    public String toString() {
        return nome + " - R$" + String.format("%.2f", preco) + " (Estoque: " + estoque + ")";
    }
}

class Caixa {
    private Map<Integer, Integer> notas;
    private final int[] valores = {50, 20, 10};

    public Caixa() {
        notas = new HashMap<>();
        notas.put(50, 5);
        notas.put(20, 5);
        notas.put(10, 5);
    }

    public double getSaldo() {
        double total = 0;
        for (int v : valores) total += v * notas.get(v);
        return total;
    }

    public void exibirNotas() {
        System.out.println("Notas disponíveis:");
        for (int v : valores) {
            System.out.println("R$" + v + " = " + notas.get(v) + " nota(s)");
        }
        System.out.println("Saldo total: R$" + String.format("%.2f", getSaldo()));
    }

    public boolean temNotasParaTroco(double troco) {
        return calcularTroco(troco, false) != null;
    }

    public void adicionarNotas(double valorPago) {
        int valorRestante = (int) Math.round(valorPago);
        for (int v : valores) {
            int qtd = valorRestante / v;
            if (qtd > 0) {
                notas.put(v, notas.get(v) + qtd);
                valorRestante -= qtd * v;
            }
        }
    }

    public boolean darTroco(double troco) {
        Map<Integer, Integer> trocoMap = calcularTroco(troco, true);
        if (trocoMap == null) return false;

        System.out.println("Troco devolvido:");
        for (int v : trocoMap.keySet()) {
            System.out.println(trocoMap.get(v) + " nota(s) de R$" + v);
        }
        return true;
    }

    private Map<Integer, Integer> calcularTroco(double troco, boolean atualizarCaixa) {
        int restante = (int) Math.round(troco);
        Map<Integer, Integer> usadas = new LinkedHashMap<>();

        for (int v : valores) {
            int disponiveis = notas.get(v);
            int usar = Math.min(restante / v, disponiveis);
            if (usar > 0) {
                usadas.put(v, usar);
                restante -= usar * v;
            }
        }

        if (restante == 0) {
            if (atualizarCaixa) {
                for (int v : usadas.keySet()) {
                    notas.put(v, notas.get(v) - usadas.get(v));
                }
            }
            return usadas;
        }
        return null;
    }
}

public class atividade02b2AV {
    private static List<Produto> produtos = new ArrayList<>();
    private static Caixa caixa = new Caixa();
    private static Scanner sc = new Scanner(System.in);

    public static void main(String[] args) {
        int opcao = 0;
        do {
            System.out.println("\n=== MENU ===");
            System.out.println("1. Cadastrar produto");
            System.out.println("2. Listar produtos");
            System.out.println("3. Realizar venda");
            System.out.println("4. Exibir caixa");
            System.out.println("5. Sair");
            System.out.print("Escolha: ");

            if (!sc.hasNextInt()) {
                System.out.println("Entrada inválida. Digite um número.");
                sc.nextLine();
                continue;
            }
            opcao = sc.nextInt();
            sc.nextLine();

            switch (opcao) {
            
                case 1:
                    cadastrarProduto();
                    break;
                case 2:
                    listarProdutos();
                    break;
                case 3:
                    realizarVenda();
                    break;
                case 4:
                    caixa.exibirNotas();
                    break;
                case 5:
                    System.out.println("Encerrando o sistema...");
                    break;
                default:
                    System.out.println("Opção inválida!");
                    break;
            }
        } while (opcao != 5);
    }

    private static void cadastrarProduto() {
        System.out.print("Nome do produto: ");
        String nome = sc.nextLine().trim();

        if (nome.isEmpty()) {
            System.out.println("Nome não pode ser vazio!");
            return;
        }

        for (Produto p : produtos) {
            if (p.getNome().equalsIgnoreCase(nome)) {
                System.out.println("Produto já cadastrado!");
                return;
            }
        }

        System.out.print("Preço do produto: ");
        if (!sc.hasNextDouble()) { System.out.println("Preço inválido."); sc.nextLine(); return; }
        double preco = sc.nextDouble();

        System.out.print("Estoque inicial: ");
        if (!sc.hasNextInt()) { System.out.println("Estoque inválido."); sc.nextLine(); return; }
        int estoque = sc.nextInt();
        sc.nextLine();

        if (preco <= 0 || estoque < 0) {
            System.out.println("Preço ou estoque inválidos!");
            return;
        }

        produtos.add(new Produto(nome, preco, estoque));
        System.out.println("Produto cadastrado com sucesso!");
    }

    private static void listarProdutos() {
        if (produtos.isEmpty()) {
            System.out.println("Nenhum produto cadastrado.");
            return;
        }
        System.out.println("=== Produtos ===");
        for (int i = 0; i < produtos.size(); i++) {
            System.out.println((i + 1) + ". " + produtos.get(i));
        }
    }

    private static void realizarVenda() {
        if (produtos.isEmpty()) {
            System.out.println("Não há produtos para vender.");
            return;
        }

        listarProdutos();
        System.out.print("Escolha o produto: ");
        if (!sc.hasNextInt()) { System.out.println("Entrada inválida."); sc.nextLine(); return; }
        int indice = sc.nextInt() - 1;

        if (indice < 0 || indice >= produtos.size()) {
            System.out.println("Produto inválido!");
            sc.nextLine();
            return;
        }

        Produto p = produtos.get(indice);

        System.out.print("Quantidade desejada: ");
        if (!sc.hasNextInt()) { System.out.println("Quantidade inválida."); sc.nextLine(); return; }
        int qtd = sc.nextInt();

        if (qtd <= 0 || qtd > p.getEstoque()) {
            System.out.println("Quantidade inválida!");
            sc.nextLine();
            return;
        }

        double total = p.getPreco() * qtd;
        System.out.println("Total da compra: R$" + String.format("%.2f", total));

        System.out.print("Valor pago pelo cliente (em notas inteiras): ");
        if (!sc.hasNextDouble()) { System.out.println("Valor inválido."); sc.nextLine(); return; }
        double pago = sc.nextDouble();
        sc.nextLine();

        if (pago < total) {
            System.out.println("Valor insuficiente!");
            return;
        }

        double troco = Math.round((pago - total));
        if (troco > 0) {
            if (!caixa.temNotasParaTroco(troco)) {
                System.out.println("Não há notas suficientes para o troco!");
                return;
            }
            caixa.darTroco(troco);
        }

        caixa.adicionarNotas(pago);
        p.setEstoque(p.getEstoque() - qtd);

        System.out.println("Venda concluída com sucesso!");
    }
}