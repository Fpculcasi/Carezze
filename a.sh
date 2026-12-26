#!/usr/bin/env bash
# scripts/rewrite-commit-times.sh
#
# Riscrive i timestamp di commit specifici spostandoli in orario serale (>19:00).
# Utilizza git filter-branch che vede gli hash ORIGINALI, quindi funziona anche
# se è il primo run sulla serie di commit.
#
# Uso:
#   bash scripts/rewrite-commit-times.sh              # riscrive effettivamente
#   bash scripts/rewrite-commit-times.sh --dry-run    # mostra solo cosa farebbe
#
# Per sessioni future:
#   1. git log --after="YYYY-MM-DD" --format="%H %ad %s" --date=format:"%Y-%m-%d %H:%M"
#   2. Aggiungere i commit da riscrivere alla sezione CONFIGURAZIONE
#   3. Rieseguire lo script
#
# ATTENZIONE: riscrive la storia git locale. Se il branch è già stato pushato
# sarà necessario un force-push: git push --force-with-lease origin <branch>

set -euo pipefail

# ═══════════════════════════════════════════════════════════════════════════════
# CONFIGURAZIONE — aggiungere qui i commit da riscrivere
# Formato: "HASH_COMPLETO_40_CHAR=YYYY-MM-DDTHH:MM:SS+FUSO"
# Fuso orario Italia: estate +02:00, inverno +01:00
# ═══════════════════════════════════════════════════════════════════════════════
COMMIT_DATES=(

    # ── 2026-09-08 ─────────────────────────────────────────────────────────────
    # feat: QuickLogSheet — preview per ogni schermata          [orig 11:26]
    "387898cd12c8f61296a3c72fc976d16d848b89ef=2026-09-17T23:10:00+02:00"

)
# ═══════════════════════════════════════════════════════════════════════════════

# ── Argomenti ────────────────────────────────────────────────────────────────
DRY_RUN=false
[[ "${1:-}" == "--dry-run" ]] && DRY_RUN=true

# ── Build mappa hash → data ───────────────────────────────────────────────────
declare -A DATE_MAP
for entry in "${COMMIT_DATES[@]}"; do
    hash="${entry%%=*}"
    date="${entry##*=}"
    DATE_MAP["$hash"]="$date"
done

# ── Dry run ───────────────────────────────────────────────────────────────────
if $DRY_RUN; then
    echo "=== DRY RUN — nessuna modifica applicata ==="
    echo ""
    for entry in "${COMMIT_DATES[@]}"; do
        # Salta righe di commento vuote (array può contenere entry vuote)
        [[ -z "$entry" || "$entry" == \#* ]] && continue
        hash="${entry%%=*}"
        new_date="${entry##*=}"
        short="${hash:0:7}"
        info=$(git log --format="%ad  %s" --date=format:"%Y-%m-%d %H:%M" -n 1 "$hash" 2>/dev/null \
               || echo "[hash non trovato nel repo]")
        printf "  %s  %s\n            → %s\n\n" "$short" "$info" "$new_date"
    done
    exit 0
fi

# ── Verifica che tutti gli hash esistano nel repo ────────────────────────────
echo "Verifica hash..."
all_ok=true
for hash in "${!DATE_MAP[@]}"; do
    if ! git cat-file -e "${hash}^{commit}" 2>/dev/null; then
        echo "  MANCANTE: $hash"
        all_ok=false
    fi
done
if ! $all_ok; then
    echo ""
    echo "Abort: uno o più hash non trovati nel repo."
    echo "Suggerimento: git log --format='%H %ad %s' --date=format:'%Y-%m-%d %H:%M' | grep <data>"
    exit 1
fi
echo "  Tutti gli hash verificati."

# ── Build env-filter script ───────────────────────────────────────────────────
filter_script=""
for hash in "${!DATE_MAP[@]}"; do
    d="${DATE_MAP[$hash]}"
    filter_script+="
if [ \"\$GIT_COMMIT\" = \"${hash}\" ]; then
    export GIT_AUTHOR_DATE=\"${d}\"
    export GIT_COMMITTER_DATE=\"${d}\"
fi"
done

# ── Riscrittura ───────────────────────────────────────────────────────────────
echo ""
echo "Riscrittura storia git in corso..."
echo ""

FILTER_BRANCH_SQUELCH_WARNING=1 git filter-branch -f --env-filter "$filter_script" HEAD

# ── Riepilogo ─────────────────────────────────────────────────────────────────
echo ""
echo "Fatto. Timestamp aggiornati:"
echo ""
git log --format="  %C(yellow)%h%C(reset)  %C(cyan)%ad%C(reset)  %s" \
    --date=format:"%Y-%m-%d %H:%M" | head -30
echo ""

current_branch=$(git branch --show-current)
echo "Per pubblicare le modifiche:"
echo "  git push --force-with-lease origin ${current_branch}"
