import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;

/**
 * Experimentos de ordenação e busca conforme especificação do trabalho.
 *
 * MODO_RAPIDO = true  → tamanhos menores, poucas repetições (~2-5 min)
 * MODO_RAPIDO = false → tamanhos do enunciado, 30 repetições (~60+ min)
 *
 * Saída: console + resultados/resultados.csv
 */
public class Experimentos {


    private static final boolean MODO_RAPIDO = true;

    private static final int[] TAMANHOS_RAPIDO   = {1_000, 2_000, 4_000, 8_000, 16_000};
    private static final int[] TAMANHOS_COMPLETO = {100_000, 200_000, 400_000, 800_000, 1_600_000};
    private static final int[] TAMANHOS = MODO_RAPIDO ? TAMANHOS_RAPIDO : TAMANHOS_COMPLETO;

    private static final int REPS_PEQUENO = MODO_RAPIDO ? 5 : 30;
    private static final int REPS_GRANDE  = MODO_RAPIDO ? 3 : 10;

    public static void main(String[] args) throws IOException {

        new java.io.File("resultados").mkdirs();
        PrintWriter csv = new PrintWriter(new FileWriter("resultados/resultados.csv"));
        csv.println("tipo,tamanho,algoritmo,repeticao,comparacoes,trocas,tempo_ms");

        System.out.println("=======================================================");
        System.out.println("          EXPERIMENTOS - ESTRUTURAS DE DADOS           ");
        System.out.println("  Modo: " + (MODO_RAPIDO ? "RAPIDO (teste)" : "COMPLETO (entrega)"));
        System.out.println("=======================================================\n");

   
        System.out.println(">>> PASSO 2: Custo da Ordenacao\n");
        cabecalhoTabela();

        for (int tamanho : TAMANHOS) {
            int reps = (tamanho <= 1_000_000) ? REPS_PEQUENO : REPS_GRANDE;
            System.out.printf("  [tamanho=%d | %d repeticoes]%n", tamanho, reps);

            NossoVetor base = new NossoVetor(tamanho);
            long[] compBubble=new long[reps], trocBubble=new long[reps], tempBubble=new long[reps];
            long[] compSelection=new long[reps], trocSelection=new long[reps], tempSelection=new long[reps];
            long[] compInsertion=new long[reps], trocInsertion=new long[reps], tempInsertion=new long[reps];

            for (int r = 0; r < reps; r++) {
                base.preecheVetor();
                NossoVetor vb = new NossoVetor(tamanho); vb.copiarDe(base);
                NossoVetor vs = new NossoVetor(tamanho); vs.copiarDe(base);
                NossoVetor vi = new NossoVetor(tamanho); vi.copiarDe(base);

                long t0 = System.currentTimeMillis();
                vb.bubbleSort();
                tempBubble[r]=System.currentTimeMillis()-t0; compBubble[r]=vb.getComparacoes(); trocBubble[r]=vb.getTrocas();

                t0 = System.currentTimeMillis();
                vs.selectionSort();
                tempSelection[r]=System.currentTimeMillis()-t0; compSelection[r]=vs.getComparacoes(); trocSelection[r]=vs.getTrocas();

                t0 = System.currentTimeMillis();
                vi.insertionSort();
                tempInsertion[r]=System.currentTimeMillis()-t0; compInsertion[r]=vi.getComparacoes(); trocInsertion[r]=vi.getTrocas();

                csv.printf("ordenacao,%d,bubble,%d,%d,%d,%d%n",    tamanho,r+1,compBubble[r],trocBubble[r],tempBubble[r]);
                csv.printf("ordenacao,%d,selection,%d,%d,%d,%d%n", tamanho,r+1,compSelection[r],trocSelection[r],tempSelection[r]);
                csv.printf("ordenacao,%d,insertion,%d,%d,%d,%d%n", tamanho,r+1,compInsertion[r],trocInsertion[r],tempInsertion[r]);
                System.out.printf("    rep %d/%d concluida%n", r+1, reps);
            }

            linhaTabela(tamanho,"Bubble",   media(compBubble),   media(trocBubble),   media(tempBubble));
            linhaTabela(tamanho,"Selection",media(compSelection),media(trocSelection),media(tempSelection));
            linhaTabela(tamanho,"Insertion",media(compInsertion),media(trocInsertion),media(tempInsertion));
            System.out.println("-------------------------------------------------------");
        }

       
        System.out.println("\n>>> PASSO 3: Busca Linear vs Busca Binaria\n");
        cabecalhoBusca();

        for (int tamanho : TAMANHOS) {
            int reps = (tamanho <= 1_000_000) ? REPS_PEQUENO : REPS_GRANDE;
            NossoVetor v = new NossoVetor(tamanho);
            long[] compLinear=new long[reps], tempLinear=new long[reps];
            long[] compBinaria=new long[reps], tempBinaria=new long[reps];

            for (int r = 0; r < reps; r++) {
                v.preecheVetor();
                int alvo = v.elementoNaPosicao(v.getTamanho()-1);

                long t0 = System.currentTimeMillis();
                v.buscaLinear(alvo);
                tempLinear[r]=System.currentTimeMillis()-t0; compLinear[r]=v.getComparacoes();

                v.insertionSort();

                t0 = System.currentTimeMillis();
                v.buscaBinaria(alvo);
                tempBinaria[r]=System.currentTimeMillis()-t0; compBinaria[r]=v.getComparacoes();

                csv.printf("busca,%d,linear,%d,%d,0,%d%n",  tamanho,r+1,compLinear[r], tempLinear[r]);
                csv.printf("busca,%d,binaria,%d,%d,0,%d%n", tamanho,r+1,compBinaria[r],tempBinaria[r]);
            }

            linhaBusca(tamanho,"Linear", media(compLinear), media(tempLinear));
            linhaBusca(tamanho,"Binaria",media(compBinaria),media(tempBinaria));
            System.out.println("--------------------------------------------------");
        }

        System.out.println("\n>>> PASSO 4: Ponto de Equilibrio\n");
        System.out.printf("%-12s %-20s %-20s %-20s%n","Tamanho","Custo Ord.(comp.)","Ganho/Busca","Buscas p/ compensar");
        System.out.println("------------------------------------------------------------------------");

        for (int tamanho : TAMANHOS) {
            NossoVetor v = new NossoVetor(tamanho);
            v.preecheVetor(); v.insertionSort();
            long custoOrd = v.getComparacoes();

            long somaL=0, somaB=0;
            for (int r = 0; r < 5; r++) {
                v.preecheVetor();
                int alvo = v.elementoNaPosicao(v.getTamanho()/2);
                v.buscaLinear(alvo); somaL += v.getComparacoes();
                v.insertionSort();
                v.buscaBinaria(alvo); somaB += v.getComparacoes();
            }
            long economia = (somaL - somaB) / 5;
            long pontoEq  = (economia > 0) ? custoOrd / economia : -1;
            System.out.printf("%-12d %-20d %-20d ~%d buscas%n", tamanho, custoOrd, economia, pontoEq);
            csv.printf("equilibrio,%d,insertion,1,%d,0,0%n", tamanho, custoOrd);
        }

        csv.close();
        System.out.println("\n=======================================================");
        System.out.println("CSV salvo em: resultados/resultados.csv");
        System.out.println("Execute: python graficos.py");
        System.out.println("=======================================================\n");
    }

    private static void cabecalhoTabela() {
        System.out.printf("%-12s %-12s %-18s %-14s %-12s%n","Tamanho","Algoritmo","Comparacoes(med)","Trocas(med)","Tempo(ms)");
        System.out.println("=======================================================");
    }
    private static void linhaTabela(int tam,String alg,double comp,double troc,double tempo) {
        System.out.printf("%-12d %-12s %-18.0f %-14.0f %-12.1f%n",tam,alg,comp,troc,tempo);
    }
    private static void cabecalhoBusca() {
        System.out.printf("%-12s %-10s %-18s %-12s%n","Tamanho","Busca","Comparacoes(med)","Tempo(ms)");
        System.out.println("==================================================");
    }
    private static void linhaBusca(int tam,String tipo,double comp,double tempo) {
        System.out.printf("%-12d %-10s %-18.0f %-12.1f%n",tam,tipo,comp,tempo);
    }
    private static double media(long[] arr) {
        long soma=0; for (long v:arr) soma+=v; return (double)soma/arr.length;
    }
}