"""
graficos.py
-----------
Gera gráficos para o trabalho de Estruturas de Dados.
Requer: pandas, matplotlib
  pip install pandas matplotlib
"""

import pandas as pd
import matplotlib.pyplot as plt
import matplotlib.ticker as mticker
import os

CSV = os.path.join("resultados", "resultados.csv")
OUT = "resultados"

def fmt_tamanho(x, _=None):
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

    ord_df   = df[df["tipo"] == "ordenacao"]
    busca_df = df[df["tipo"] == "busca"]

    med_ord  = ord_df.groupby(["tamanho", "algoritmo"])[["comparacoes", "trocas", "tempo_ms"]].mean().reset_index()
    med_bsc  = busca_df.groupby(["tamanho", "algoritmo"])[["comparacoes", "tempo_ms"]].mean().reset_index()

    ESTILOS = {
        "bubble":    {"color": "#e74c3c", "marker": "o",  "linestyle": "-"},
        "selection": {"color": "#3498db", "marker": "s",  "linestyle": "--"},
        "insertion": {"color": "#2ecc71", "marker": "^",  "linestyle": "-."},
        "linear":    {"color": "#e67e22", "marker": "o",  "linestyle": "-"},
        "binaria":   {"color": "#9b59b6", "marker": "D",  "linestyle": "--"},
    }


    fig, ax = plt.subplots(figsize=(9, 5))
    for alg in ["bubble", "selection", "insertion"]:
        sub = med_ord[med_ord["algoritmo"] == alg].sort_values("tamanho")
        ax.plot(sub["tamanho"], sub["comparacoes"], label=alg.capitalize(),
                **ESTILOS[alg], linewidth=2, markersize=7)
    ax.set_title("Comparações por Algoritmo de Ordenação")
    ax.set_xlabel("Tamanho do Vetor")
    ax.set_ylabel("Comparações (média)")
    ax.xaxis.set_major_formatter(mticker.FuncFormatter(fmt_tamanho))
    ax.yaxis.set_major_formatter(mticker.FuncFormatter(lambda x, _: f"{x:,.0f}"))
    ax.legend()
    ax.grid(True, linestyle="--", alpha=0.5)

    ax.annotate("Bubble e Selection têm\no mesmo nº de comparações\n(ambos O(n²))",
                xy=(0.98, 0.35), xycoords="axes fraction",
                ha="right", fontsize=8,
                bbox=dict(boxstyle="round,pad=0.3", fc="lightyellow", ec="gray", alpha=0.8))
    salvar(fig, "grafico1_comparacoes_ordenacao.png")

    fig, ax = plt.subplots(figsize=(9, 5))
    for alg in ["bubble", "selection", "insertion"]:
        sub = med_ord[med_ord["algoritmo"] == alg].sort_values("tamanho")
        ax.plot(sub["tamanho"], sub["trocas"], label=alg.capitalize(),
                **ESTILOS[alg], linewidth=2, markersize=7)
    ax.set_title("Trocas (Movimentações) por Algoritmo de Ordenação")
    ax.set_xlabel("Tamanho do Vetor")
    ax.set_ylabel("Trocas (média)")
    ax.xaxis.set_major_formatter(mticker.FuncFormatter(fmt_tamanho))
    ax.yaxis.set_major_formatter(mticker.FuncFormatter(lambda x, _: f"{x:,.0f}"))
    ax.legend()
    ax.grid(True, linestyle="--", alpha=0.5)
    ax.annotate("Selection faz apenas ~n trocas\n(uma por posição),\nenquanto Bubble e Insertion\nfazem até n²/2",
                xy=(0.02, 0.72), xycoords="axes fraction",
                ha="left", fontsize=8,
                bbox=dict(boxstyle="round,pad=0.3", fc="lightyellow", ec="gray", alpha=0.8))
    salvar(fig, "grafico2_trocas_ordenacao.png")

    fig, ax = plt.subplots(figsize=(9, 5))
    for alg in ["bubble", "selection", "insertion"]:
        sub = med_ord[med_ord["algoritmo"] == alg].sort_values("tamanho")
        ax.plot(sub["tamanho"], sub["tempo_ms"], label=alg.capitalize(),
                **ESTILOS[alg], linewidth=2, markersize=7)
    ax.set_title("Tempo de Execução por Algoritmo de Ordenação")
    ax.set_xlabel("Tamanho do Vetor")
    ax.set_ylabel("Tempo (ms, média)")
    ax.xaxis.set_major_formatter(mticker.FuncFormatter(fmt_tamanho))
    ax.legend()
    ax.grid(True, linestyle="--", alpha=0.5)
    salvar(fig, "grafico3_tempo_ordenacao.png")

    fig, axes = plt.subplots(1, 2, figsize=(14, 5))

    ax = axes[0]
    for alg in ["linear", "binaria"]:
        sub = med_bsc[med_bsc["algoritmo"] == alg].sort_values("tamanho")
        ax.plot(sub["tamanho"], sub["comparacoes"], label=alg.capitalize(),
                **ESTILOS[alg], linewidth=2, markersize=7)
    ax.set_title("Comparações – Escala Linear")
    ax.set_xlabel("Tamanho do Vetor")
    ax.set_ylabel("Comparações (média)")
    ax.xaxis.set_major_formatter(mticker.FuncFormatter(fmt_tamanho))
    ax.yaxis.set_major_formatter(mticker.FuncFormatter(lambda x, _: f"{x:,.0f}"))
    ax.legend()
    ax.grid(True, linestyle="--", alpha=0.5)

    ax = axes[1]
    for alg in ["linear", "binaria"]:
        sub = med_bsc[med_bsc["algoritmo"] == alg].sort_values("tamanho")
        ax.plot(sub["tamanho"], sub["comparacoes"], label=alg.capitalize(),
                **ESTILOS[alg], linewidth=2, markersize=7)
    ax.set_yscale("log")
    ax.set_title("Comparações – Escala Logarítmica")
    ax.set_xlabel("Tamanho do Vetor")
    ax.set_ylabel("Comparações (média, log)")
    ax.xaxis.set_major_formatter(mticker.FuncFormatter(fmt_tamanho))
    ax.legend()
    ax.grid(True, linestyle="--", alpha=0.5)

    fig.suptitle("Busca Linear vs Busca Binária", fontsize=13, fontweight="bold")
    plt.tight_layout()
    salvar(fig, "grafico4_comparacoes_busca.png")

    eq_df  = df[df["tipo"] == "equilibrio"].groupby("tamanho")["comparacoes"].mean().reset_index()
    lin_df = med_bsc[med_bsc["algoritmo"] == "linear"][["tamanho","comparacoes"]].rename(columns={"comparacoes":"comp_linear"})
    bin_df = med_bsc[med_bsc["algoritmo"] == "binaria"][["tamanho","comparacoes"]].rename(columns={"comparacoes":"comp_binaria"})
    eq2 = eq_df.merge(lin_df, on="tamanho").merge(bin_df, on="tamanho")
    eq2["economia_por_busca"] = eq2["comp_linear"] - eq2["comp_binaria"]
    eq2["ponto_eq"] = eq2["comparacoes"] / eq2["economia_por_busca"]

    fig, ax = plt.subplots(figsize=(9, 5))
    bars = ax.bar([fmt_tamanho(t) for t in eq2["tamanho"]], eq2["ponto_eq"],
                  color="#1abc9c", edgecolor="white", width=0.5)
    ax.bar_label(bars, fmt=lambda x: f"{x:.0f}", padding=4, fontsize=9)
    ax.set_title("Ponto de Equilíbrio: Nº de Buscas para Compensar a Ordenação")
    ax.set_xlabel("Tamanho do Vetor")
    ax.set_ylabel("Número de Buscas")
    ax.grid(axis="y", linestyle="--", alpha=0.5)
    ax.annotate("Acima deste número de buscas,\nordenar e usar busca binária\né mais eficiente.",
                xy=(0.97, 0.95), xycoords="axes fraction", ha="right", va="top", fontsize=8,
                bbox=dict(boxstyle="round,pad=0.3", fc="lightyellow", ec="gray", alpha=0.8))
    salvar(fig, "grafico5_ponto_equilibrio.png")

    print("\n=== TABELA RESUMO – ORDENAÇÃO ===")
    print(med_ord.to_string(index=False))
    print("\n=== TABELA RESUMO – BUSCA ===")
    print(med_bsc.to_string(index=False))
    print("\nTodos os gráficos foram salvos na pasta 'resultados/'.")

if __name__ == "__main__":
    main()