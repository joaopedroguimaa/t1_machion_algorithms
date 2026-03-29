import java.util.Random;

public class NossoVetor {
  private int ocupacao;
  private int[] vetor;

  private long comparacoes;
  private long trocas;

  public NossoVetor(int tamanho) {
    vetor = new int[tamanho];
    ocupacao = 0;
    zerarContadores();
  }

  public NossoVetor() {
    this(10);
  }


  public void zerarContadores() {
    comparacoes = 0;
    trocas = 0;
  }

  public long getComparacoes() {
    return comparacoes;
  }

  public long getTrocas() {
    return trocas;
  }


  public void inserir(int i) {
    if (estaCheio())
      redimensiona(vetor.length * 2);
    vetor[ocupacao++] = i;
  }

  public int getTamanho() {
    return vetor.length;
  }

  public int getOcupacao() {
    return ocupacao;
  }

  public int remover() {
    if (estaVazio())
      throw new VetorVazioException("vetor vazio, nao ha o que remover");
    int aux = vetor[--ocupacao];
    if (vetor.length >= 6 && ocupacao <= vetor.length / 4)
      redimensiona(vetor.length / 2);
    return aux;
  }

  public boolean estaCheio() {
    return ocupacao == vetor.length;
  }

  public boolean estaVazio() {
    return ocupacao == 0;
  }

  private void redimensiona(int novoTamanho) {
    int[] temp = new int[novoTamanho];
    for (int i = 0; i < ocupacao; i++) {
      temp[i] = vetor[i];
    }
    vetor = temp;
  }

  @Override
  public String toString() {
    String s = "ocupacao = " + ocupacao + "\n";
    for (int i = 0; i < ocupacao; i++) {
      s += vetor[i] + " ";
    }
    return s + "\n";
  }

  public boolean contem(int i) {
    for (int j = 0; j < ocupacao; j++)
      if (vetor[j] == i)
        return true;
    return false;
  }

  public int indiceDe(int i) {
    for (int j = 0; j < ocupacao; j++)
      if (vetor[j] == i)
        return j;
    return -1;
  }

  public void preecheVetor() {
    Random random = new Random();
    for (int i = 0; i < vetor.length; i++) {
      vetor[i] = random.nextInt(vetor.length * 10);
    }
    ocupacao = vetor.length;
  }

  public void copiarDe(NossoVetor outro) {
    for (int i = 0; i < vetor.length; i++) {
      vetor[i] = outro.vetor[i];
    }
    ocupacao = outro.ocupacao;
  }


  public void bubbleSort() {
    zerarContadores();
    for (int i = 1; i < vetor.length; i++) {
      for (int j = 0; j < vetor.length - i; j++) {
        comparacoes++;                          
        if (vetor[j] > vetor[j + 1]) {
          int aux = vetor[j];
          vetor[j] = vetor[j + 1];
          vetor[j + 1] = aux;
          trocas++;                             
        }
      }
    }
  }

 
  public void selectionSort() {
    zerarContadores();
    for (int i = 0; i < vetor.length - 1; ++i) {
      int min = i;
      for (int j = i + 1; j < vetor.length; ++j) {
        comparacoes++;                         
        if (vetor[j] < vetor[min])
          min = j;
      }
      if (min != i) {
        int x = vetor[i];
        vetor[i] = vetor[min];
        vetor[min] = x;
        trocas++;                               
      }
    }
  }

 
  public void insertionSort() {
    zerarContadores();
    for (int j = 1; j < vetor.length; ++j) {
      int x = vetor[j];
      int i;
      for (i = j - 1; i >= 0; --i) {
        comparacoes++;                          
        if (vetor[i] > x) {
          vetor[i + 1] = vetor[i];
          trocas++;                             
        } else {
          break;
        }
      }
      vetor[i + 1] = x;
    }
  }

  public int elementoNaPosicao(int pos) {
    return vetor[pos];
  }

  /**
   * Busca Linear – percorre o vetor sequencialmente.
   * @return índice do elemento ou -1 se não encontrado.
   */
  public int buscaLinear(int valor) {
    zerarContadores();
    for (int i = 0; i < ocupacao; i++) {
      comparacoes++;                          
      if (vetor[i] == valor)
        return i;
    }
    return -1;
  }

  /**
   * Busca Binária – requer vetor ordenado.
   * @return índice do elemento ou -1 se não encontrado.
   */
  public int buscaBinaria(int valor) {
    zerarContadores();
    int inicio = 0, fim = ocupacao - 1;
    while (inicio <= fim) {
      int meio = (inicio + fim) / 2;
      comparacoes++;                            /
      if (vetor[meio] == valor)
        return meio;
      comparacoes++;                            
      if (vetor[meio] < valor)
        inicio = meio + 1;
      else
        fim = meio - 1;
    }
    return -1;
  }
}

class VetorVazioException extends RuntimeException {
  public VetorVazioException(String msg) {
    super(msg);
  }
}