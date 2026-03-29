import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;

/**
 * Experimentos de ordenação e busca conforme especificação do trabalho.
 *
 * Tamanhos testados : 100_000 / 200_000 / 400_000 / 800_000 / 1_600_000
 * Repetições        : >= 30 para tamanhos até 1 M; >= 10 para maiores
 *
 * Saída             : console + resultados/resultados.csv
 */
public class Experimentos {

  
    private static final int[] TAMANHOS = {100_000, 200_000, 400_000, 800_000, 1_600_000};

   
    private static final int REPS_PEQUENO = 30; // até 1 M
    private static final int REPS_GRANDE  = 10; // 1.6 M

    public static void main(String[] args) throws IOException {

        
        new java.io.File("resultados").mkdirs();

        PrintWriter csv = new PrintWriter(new FileWriter("resultados/resultados.csv"));


        csv.println("tipo,tamanho,algoritmo,repeticao,comparacoes,trocas,tempo_ms");

        System.out.println("=======================================================");
        System.out.println("          EXPERIMENTOS - ESTRUTURAS DE DADOS           ");
        System.out.println("=======================================================\n");


        System.out.println(">>> PASSO 2: Custo da Ordenação\n");
        cabecalhoTabela();

        for (int tamanho : TAMANHOS) {
            int reps = (tamanho <= 1_000_000) ? REPS_PEQUENO : REPS_GRANDE;


            NossoVetor base = new NossoVetor(tamanho);

            long[] compBubble    = new long[reps], trocBubble    = new long[reps], tempBubble    = new long[reps];
            long[] compSelection = new long[reps], trocSelection = new long[reps], tempSelection = new long[reps];
            long[] compInsertion = new long[reps], trocInsertion = new long[reps], tempInsertion = new long[reps];

            for (int r = 0; r < reps; r++) {
                base.preecheVetor();

                NossoVetor vb = new NossoVetor(tamanho);
                NossoVetor vs = new NossoVetor(tamanho);
                NossoVetor vi = new NossoVetor(tamanho);
                vb.copiarDe(base);
                vs.copiarDe(base);
                vi.copiarDe(base);

                long t0 = System.currentTimeMillis();
                vb.bubbleSort();
                tempBubble[r]    = System.currentTimeMillis() - t0;
                compBubble[r]    = vb.getComparacoes();
                trocBubble[r]    = vb.getTrocas();

                t0 = System.currentTimeMillis();
                vs.selectionSort();
                tempSelection[r] = System.currentTimeMillis() - t0;
                compSelection[r] = vs.getComparacoes();
                trocSelection[r] = vs.getTrocas();


                t0 = System.currentTimeMillis();
                vi.insertionSort();
                tempInsertion[r] = System.currentTimeMillis() - t0;
                compInsertion[r] = vi.getComparacoes();
                trocInsertion[r] = vi.getTrocas();

                csv.printf("ordenacao,%d,bubble,%d,%d,%d,%d%n",
                    tamanho, r+1, compBubble[r], trocBubble[r], tempBubble[r]);
                csv.printf("ordenacao,%d,selection,%d,%d,%d,%d%n",
                    tamanho, r+1, compSelection[r], trocSelection[r], tempSelection[r]);
                csv.printf("ordenacao,%d,insertion,%d,%d,%d,%d%n",
                    tamanho, r+1, compInsertion[r], trocInsertion[r], tempInsertion[r]);
            }

            linhaTabela(tamanho, "Bubble",    media(compBubble),    media(trocBubble),    media(tempBubble));
            linhaTabela(tamanho, "Selection", media(compSelection), media(trocSelection), media(tempSelection));
            linhaTabela(tamanho, "Insertion", media(compInsertion), media(trocInsertion), media(tempInsertion));
            System.out.println("-------------------------------------------------------");
        }


        System.out.println("\n>>> PASSO 3: Busca Linear vs Busca Binária\n");
        cabecalhoBusca();

        for (int tamanho : TAMANHOS) {
            int reps = (tamanho <= 1_000_000) ? REPS_PEQUENO : REPS_GRANDE;

            NossoVetor v = new NossoVetor(tamanho);
            long[] compLinear  = new long[reps];
            long[] compBinaria = new long[reps];
            long[] tempLinear  = new long[reps];
            long[] tempBinaria = new long[reps];
            long[] tempOrdem   = new long[reps];

            for (int r = 0; r < reps; r++) {
                v.preecheVetor();


                int alvo = v.elementoNaPosicao(v.getTamanho() - 1);
                long t0 = System.currentTimeMillis();
                v.buscaLinear(alvo);
                tempLinear[r] = System.currentTimeMillis() - t0;
                compLinear[r] = v.getComparacoes();


                t0 = System.currentTimeMillis();
                v.insertionSort();
                tempOrdem[r] = System.currentTimeMillis() - t0;


                t0 = System.currentTimeMillis();
                v.buscaBinaria(alvo);
                tempBinaria[r] = System.currentTimeMillis() - t0;
                compBinaria[r] = v.getComparacoes();

                csv.printf("busca,%d,linear,%d,%d,0,%d%n",
                    tamanho, r+1, compLinear[r], tempLinear[r]);
                csv.printf("busca,%d,binaria,%d,%d,0,%d%n",
                    tamanho, r+1, compBinaria[r], tempBinaria[r]);
                csv.printf("ordenacao_busca,%d,insertion_para_busca,%d,0,0,%d%n",
                    tamanho, r+1, tempOrdem[r]);
            }

            linhaBusca(tamanho, "Linear",  media(compLinear),  media(tempLinear));
            linhaBusca(tamanho, "Binaria", media(compBinaria), media(tempBinaria));
            System.out.println("--------------------------------------------------");
        }

        System.out.println("\n>>> PASSO 4: Ponto de Equilíbrio (estimativa)\n");
        System.out.printf("%-12s %-20s %-20s%n", "Tamanho", "Custo Ord.(comp.)", "Ganho/Busca(comp.)");
        System.out.println("--------------------------------------------------");

        for (int tamanho : TAMANHOS) {
            NossoVetor v = new NossoVetor(tamanho);
            v.preecheVetor();

            v.insertionSort();
            long custoOrd = v.getComparacoes();

            long somaL = 0, somaB = 0;
            int amostras = 5;
            for (int r = 0; r < amostras; r++) {
                v.preecheVetor();
                int alvo = v.elementoNaPosicao(v.getTamanho() / 2);
                v.buscaLinear(alvo);
                somaL += v.getComparacoes();
                v.insertionSort();
                v.buscaBinaria(alvo);
                somaB += v.getComparacoes();
            }
            long mediaSavings = (somaL - somaB) / amostras;
            long pontoEquilibrio = (mediaSavings > 0) ? custoOrd / mediaSavings : -1;

            System.out.printf("%-12d %-20d %-20d  => ~%d buscas para compensar%n",
                tamanho, custoOrd, mediaSavings, pontoEquilibrio);

            csv.printf("equilibrio,%d,insertion,1,%d,0,0%n", tamanho, custoOrd);
        }

        csv.close();
        System.out.println("\nArquivo CSV gerado em: resultados/resultados.csv");
        System.out.println("Execute graficos.py para gerar os gráficos.\n");
    }


    private static void cabecalhoTabela() {
        System.out.printf("%-12s %-12s %-18s %-12s %-12s%n",
            "Tamanho", "Algoritmo", "Comparações(med)", "Trocas(med)", "Tempo(ms)");
        System.out.println("=======================================================");
    }

    private static void linhaTabela(int tam, String alg, double comp, double troc, double tempo) {
        System.out.printf("%-12d %-12s %-18.0f %-12.0f %-12.1f%n",
            tam, alg, comp, troc, tempo);
    }

    private static void cabecalhoBusca() {
        System.out.printf("%-12s %-10s %-18s %-12s%n",
            "Tamanho", "Busca", "Comparações(med)", "Tempo(ms)");
        System.out.println("==================================================");
    }

    private static void linhaBusca(int tam, String tipo, double comp, double tempo) {
        System.out.printf("%-12d %-10s %-18.0f %-12.1f%n", tam, tipo, comp, tempo);
    }

    private static double media(long[] arr) {
        long soma = 0;
        for (long v : arr) soma += v;
        return (double) soma / arr.length;
    }
}