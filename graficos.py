

import pandas as pd
import matplotlib.pyplot as plt
import matplotlib.ticker as mticker
import os

CSV = os.path.join("resultados", "resultados.csv")
OUT = "resultados"

def fmt_tamanho(x, _=None):
    """Formata eixo X com 100k, 200k, etc."""
    if x >= 1_000_000:
        return f"{x/1_000_000:.1f}M"
    return f"{int(x/1_000)}k"

def salvar(fig, nome):
    path = os.path.join(OUT, nome)
    fig.savefig(path, dpi=150, bbox_inches="tight")
    print(f"  Salvo: {path}")
    plt.close(fig)

def main():
    df = pd.read_csv(CSV)
    os.makedirs(OUT, exist_ok=True)

    ord_df  = df[df["tipo"] == "ordenacao"]
    busca_df = df[df["tipo"] == "busca"]

    med_ord  = ord_df.groupby(["tamanho", "algoritmo"])[["comparacoes", "trocas", "tempo_ms"]].mean().reset_index()
    med_bsc  = busca_df.groupby(["tamanho", "algoritmo"])[["comparacoes", "tempo_ms"]].mean().reset_index()

    tamanhos = sorted(df["tamanho"].unique())

    CORES = {
        "bubble":    "#e74c3c",
        "selection": "#3498db",
        "insertion": "#2ecc71",
        "linear":    "#e67e22",
        "binaria":   "#9b59b6",
    }

    fig, ax = plt.subplots(figsize=(9, 5))
    for alg in ["bubble", "selection", "insertion"]:
        sub = med_ord[med_ord["algoritmo"] == alg].sort_values("tamanho")
        ax.plot(sub["tamanho"], sub["comparacoes"],
                marker="o", label=alg.capitalize(), color=CORES[alg])
    ax.set_title("Comparações por Algoritmo de Ordenação")
    ax.set_xlabel("Tamanho do Vetor")
    ax.set_ylabel("Comparações (média)")
    ax.xaxis.set_major_formatter(mticker.FuncFormatter(fmt_tamanho))
    ax.yaxis.set_major_formatter(mticker.FuncFormatter(lambda x, _: f"{x:,.0f}"))
    ax.legend()
    ax.grid(True, linestyle="--", alpha=0.5)
    salvar(fig, "grafico1_comparacoes_ordenacao.png")

    fig, ax = plt.subplots(figsize=(9, 5))
    for alg in ["bubble", "selection", "insertion"]:
        sub = med_ord[med_ord["algoritmo"] == alg].sort_values("tamanho")
        ax.plot(sub["tamanho"], sub["trocas"],
                marker="s", linestyle="--", label=alg.capitalize(), color=CORES[alg])
    ax.set_title("Trocas (Movimentações) por Algoritmo de Ordenação")
    ax.set_xlabel("Tamanho do Vetor")
    ax.set_ylabel("Trocas (média)")
    ax.xaxis.set_major_formatter(mticker.FuncFormatter(fmt_tamanho))
    ax.yaxis.set_major_formatter(mticker.FuncFormatter(lambda x, _: f"{x:,.0f}"))
    ax.legend()
    ax.grid(True, linestyle="--", alpha=0.5)
    salvar(fig, "grafico2_trocas_ordenacao.png")

    fig, ax = plt.subplots(figsize=(9, 5))
    for alg in ["bubble", "selection", "insertion"]:
        sub = med_ord[med_ord["algoritmo"] == alg].sort_values("tamanho")
        ax.plot(sub["tamanho"], sub["tempo_ms"],
                marker="^", label=alg.capitalize(), color=CORES[alg])
    ax.set_title("Tempo de Execução por Algoritmo de Ordenação")
    ax.set_xlabel("Tamanho do Vetor")
    ax.set_ylabel("Tempo (ms, média)")
    ax.xaxis.set_major_formatter(mticker.FuncFormatter(fmt_tamanho))
    ax.legend()
    ax.grid(True, linestyle="--", alpha=0.5)
    salvar(fig, "grafico3_tempo_ordenacao.png")

    fig, ax = plt.subplots(figsize=(9, 5))
    for alg in ["linear", "binaria"]:
        sub = med_bsc[med_bsc["algoritmo"] == alg].sort_values("tamanho")
        ax.plot(sub["tamanho"], sub["comparacoes"],
                marker="o", label=alg.capitalize(), color=CORES[alg])
    ax.set_title("Comparações: Busca Linear vs Busca Binária")
    ax.set_xlabel("Tamanho do Vetor")
    ax.set_ylabel("Comparações (média)")
    ax.xaxis.set_major_formatter(mticker.FuncFormatter(fmt_tamanho))
    ax.yaxis.set_major_formatter(mticker.FuncFormatter(lambda x, _: f"{x:,.0f}"))
    ax.legend()
    ax.grid(True, linestyle="--", alpha=0.5)
    salvar(fig, "grafico4_comparacoes_busca.png")

    eq_df = df[df["tipo"] == "equilibrio"].groupby("tamanho")["comparacoes"].mean().reset_index()
    lin_df = med_bsc[med_bsc["algoritmo"] == "linear"][["tamanho", "comparacoes"]].rename(columns={"comparacoes": "comp_linear"})
    bin_df = med_bsc[med_bsc["algoritmo"] == "binaria"][["tamanho", "comparacoes"]].rename(columns={"comparacoes": "comp_binaria"})
    eq2 = eq_df.merge(lin_df, on="tamanho").merge(bin_df, on="tamanho")
    eq2["economia_por_busca"] = eq2["comp_linear"] - eq2["comp_binaria"]
    eq2["ponto_eq"] = eq2["comparacoes"] / eq2["economia_por_busca"]

    fig, ax = plt.subplots(figsize=(9, 5))
    bars = ax.bar([fmt_tamanho(t) for t in eq2["tamanho"]], eq2["ponto_eq"],
                  color="#1abc9c", edgecolor="white")
    ax.bar_label(bars, fmt=lambda x: f"{x:.0f}", padding=3)
    ax.set_title("Ponto de Equilíbrio: Nº de Buscas para Compensar a Ordenação")
    ax.set_xlabel("Tamanho do Vetor")
    ax.set_ylabel("Número de Buscas")
    ax.grid(axis="y", linestyle="--", alpha=0.5)
    salvar(fig, "grafico5_ponto_equilibrio.png")

    print("\n=== TABELA RESUMO – ORDENAÇÃO ===")
    print(med_ord.to_string(index=False))
    print("\n=== TABELA RESUMO – BUSCA ===")
    print(med_bsc.to_string(index=False))

    print("\nTodos os gráficos foram salvos na pasta 'resultados/'.")

if __name__ == "__main__":
    main()