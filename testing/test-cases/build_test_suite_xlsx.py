"""
Build testing/test-cases/Complete_Software_Testing_Suite.xlsx from the four
real result JSON files produced by the suites.

Nothing in the workbook is hand-typed: every check row, every count, every
pass rate and every defect line is derived from testing/results/*.json, and
the dashboard cells are Excel formulas so they recompute when the workbook
is opened or when the data changes.

Sheets
  1. Summary Dashboard  — formula-driven totals, per-suite and per-status
  2. Test Cases         — all 1,200 checks, frozen header, filter, dropdown,
                          conditional formatting
  3. Defects            — one row per failed check, severity + status
  4. Coverage           — suite x category matrix (COUNTIFS formulas)
  5. Environment        — machine/run metadata captured by each suite
"""
from __future__ import annotations

import json
import re
import sys
from datetime import datetime, timezone
from pathlib import Path

from openpyxl import Workbook
from openpyxl.cell.cell import ILLEGAL_CHARACTERS_RE
from openpyxl.formatting.rule import CellIsRule, FormulaRule
from openpyxl.styles import Alignment, Border, Font, PatternFill, Side
from openpyxl.utils import get_column_letter
from openpyxl.worksheet.datavalidation import DataValidation

TESTING = Path(__file__).resolve().parent.parent
RESULTS = TESTING / "results"
OUT = TESTING / "test-cases" / "Complete_Software_Testing_Suite.xlsx"

SUITES = [
    ("mobile", "Mobile (Android)", "MOB"),
    ("website", "Website (Selenium)", "WEB"),
    ("security", "Security", "SEC"),
    ("performance", "Performance", "PERF"),
]
STATUSES = ["Passed", "Failed", "Blocked", "Not Executed"]

# --- styling ---------------------------------------------------------------
HDR_FILL = PatternFill("solid", fgColor="1F3864")
HDR_FONT = Font(color="FFFFFF", bold=True, size=11)
TITLE_FONT = Font(bold=True, size=16, color="1F3864")
SUB_FONT = Font(bold=True, size=12, color="1F3864")
THIN = Side(style="thin", color="BFBFBF")
BORDER = Border(left=THIN, right=THIN, top=THIN, bottom=THIN)

FILL_PASS = PatternFill("solid", fgColor="C6EFCE")
FILL_FAIL = PatternFill("solid", fgColor="FFC7CE")
FILL_BLOCK = PatternFill("solid", fgColor="FFEB9C")
FILL_SKIP = PatternFill("solid", fgColor="D9D9D9")
FONT_PASS = Font(color="006100")
FONT_FAIL = Font(color="9C0006", bold=True)
FONT_BLOCK = Font(color="9C6500")
FONT_SKIP = Font(color="404040")


def clean(text: str, limit: int = 2000) -> str:
    """Strip ANSI colour codes and XML-illegal control characters so real
    tool output can be embedded in a cell."""
    if not text:
        return ""
    text = re.sub(r"\x1b\[[0-9;]*[A-Za-z]", "", text)
    text = ILLEGAL_CHARACTERS_RE.sub("", text)
    return text[:limit]


def load(name: str) -> dict | None:
    p = RESULTS / f"{name}.json"
    if not p.exists():
        return None
    return json.loads(p.read_text(encoding="utf-8"))


def severity(suite: str, title: str, detail: str) -> str:
    """Rule-based severity for a failed check (documented, not subjective)."""
    text = f"{title} {detail}".lower()
    if suite == "security":
        if any(k in text for k in ("still open", "idor", "cross-user",
                                   "unguarded", "anonymous")):
            return "Critical" if "cross-user" in text or "pii" in text else "High"
        if any(k in text for k in ("directory listing", "disclosed", "echoed",
                                   "role not enforced", "extension")):
            return "High"
        if any(k in text for k in ("display_errors", "logcat", "backup rules",
                                   "minif", "jwt", "secret")):
            return "Medium"
        return "Medium"
    if suite == "performance":
        if any(k in text for k in ("5xx", "database", "timeout", "2002",
                                   "p95", "max")):
            return "High"
        return "Medium"
    if suite == "website":
        if "directory listing" in text or "disclosed" in text:
            return "High"
        if any(k in text for k in ("js errors", "failed http", "strict")):
            return "Medium"
        return "Low"
    # mobile
    if "token logged" in text:
        return "High"
    if any(k in text for k in ("package", "missing", "declares")):
        return "Low"
    return "Medium"


def style_header(ws, row: int, ncols: int) -> None:
    for c in range(1, ncols + 1):
        cell = ws.cell(row=row, column=c)
        cell.fill = HDR_FILL
        cell.font = HDR_FONT
        cell.alignment = Alignment(horizontal="center", vertical="center",
                                   wrap_text=True)
        cell.border = BORDER


def set_widths(ws, widths: list[int]) -> None:
    for i, w in enumerate(widths, 1):
        ws.column_dimensions[get_column_letter(i)].width = w


def main() -> int:
    data = {name: load(name) for name, _, _ in SUITES}
    missing = [n for n, d in data.items() if d is None]
    if missing:
        print(f"missing result files: {missing}")
        return 1

    rows: list[dict] = []
    for name, label, prefix in SUITES:
        for c in data[name]["checks"]:
            rows.append({
                "id": c["id"], "suite": label, "suite_key": name,
                "title": c["title"], "category": c["category"],
                "status": c["status"], "detail": c.get("detail", ""),
                "evidence": (c.get("evidence") or "").strip(),
                "ms": c.get("duration_ms", 0),
                "finished": data[name]["finished_at"],
            })
    rows.sort(key=lambda r: (r["suite"], r["id"]))

    wb = Workbook()

    # =====================================================================
    # Sheet 2 first (referenced by the dashboard), then moved into place.
    # =====================================================================
    ws = wb.active
    ws.title = "Test Cases"
    headers = ["Check ID", "Suite", "Test Title", "Category", "Status",
               "Result Detail", "Evidence / Output", "Duration (ms)",
               "Run Completed (UTC)"]
    ws.append(headers)
    style_header(ws, 1, len(headers))
    ws.row_dimensions[1].height = 30

    for r in rows:
        ws.append([r["id"], r["suite"], clean(r["title"], 300),
                   r["category"], r["status"],
                   clean(r["detail"], 1500), clean(r["evidence"], 2000),
                   r["ms"], r["finished"]])

    last = ws.max_row
    set_widths(ws, [12, 20, 62, 20, 15, 70, 60, 13, 22])
    ws.freeze_panes = "A2"
    ws.auto_filter.ref = f"A1:I{last}"

    for row in ws.iter_rows(min_row=2, max_row=last, max_col=9):
        for cell in row:
            cell.border = BORDER
            cell.alignment = Alignment(vertical="top", wrap_text=(cell.column in (3, 6, 7)))
        row[4].alignment = Alignment(horizontal="center", vertical="top")

    # dropdown on the Status column
    dv = DataValidation(type="list", formula1='"Passed,Failed,Blocked,Not Executed"',
                        allow_blank=False, showDropDown=False)
    dv.error = "Status must be one of: Passed, Failed, Blocked, Not Executed"
    dv.errorTitle = "Invalid status"
    ws.add_data_validation(dv)
    dv.add(f"E2:E{last}")

    # conditional formatting on Status
    rng = f"E2:E{last}"
    ws.conditional_formatting.add(rng, CellIsRule(
        operator="equal", formula=['"Passed"'], fill=FILL_PASS, font=FONT_PASS))
    ws.conditional_formatting.add(rng, CellIsRule(
        operator="equal", formula=['"Failed"'], fill=FILL_FAIL, font=FONT_FAIL))
    ws.conditional_formatting.add(rng, CellIsRule(
        operator="equal", formula=['"Blocked"'], fill=FILL_BLOCK, font=FONT_BLOCK))
    ws.conditional_formatting.add(rng, CellIsRule(
        operator="equal", formula=['"Not Executed"'], fill=FILL_SKIP, font=FONT_SKIP))
    # whole-row highlight for failures
    ws.conditional_formatting.add(
        f"A2:I{last}",
        FormulaRule(formula=[f'$E2="Failed"'],
                    fill=PatternFill("solid", fgColor="FDE9E9")))

    # =====================================================================
    # Sheet 3: Defects
    # =====================================================================
    dws = wb.create_sheet("Defects")
    dheaders = ["Defect ID", "Source Check", "Suite", "Severity", "Summary",
                "Evidence", "Status", "Raised (UTC)"]
    dws.append(dheaders)
    style_header(dws, 1, len(dheaders))
    dws.row_dimensions[1].height = 30

    fails = [r for r in rows if r["status"] == "Failed"]
    for i, r in enumerate(fails, 1):
        sev = severity(r["suite_key"], r["title"], r["detail"])
        dws.append([f"DEF-{i:03d}", r["id"], r["suite"], sev,
                    clean(f"{r['title']} — {r['detail']}", 600),
                    clean(r["evidence"], 800) or "see Test Cases sheet",
                    "Open", r["finished"]])

    dlast = dws.max_row
    set_widths(dws, [12, 14, 20, 12, 80, 60, 12, 22])
    dws.freeze_panes = "A2"
    dws.auto_filter.ref = f"A1:H{dlast}"
    for row in dws.iter_rows(min_row=2, max_row=dlast, max_col=8):
        for cell in row:
            cell.border = BORDER
            cell.alignment = Alignment(vertical="top",
                                       wrap_text=(cell.column in (5, 6)))
    sev_fill = {"Critical": PatternFill("solid", fgColor="FF0000"),
                "High": PatternFill("solid", fgColor="FFC7CE"),
                "Medium": PatternFill("solid", fgColor="FFEB9C"),
                "Low": PatternFill("solid", fgColor="DDEBF7")}
    for i in range(2, dlast + 1):
        sev = dws.cell(row=i, column=4).value
        if sev in sev_fill:
            dws.cell(row=i, column=4).fill = sev_fill[sev]
            dws.cell(row=i, column=4).font = Font(bold=True)
    dws.conditional_formatting.add(
        f"A2:H{dlast}",
        FormulaRule(formula=['$D2="Critical"'],
                    fill=PatternFill("solid", fgColor="FFD7D7")))

    # =====================================================================
    # Sheet 4: Coverage (suite x category matrix, COUNTIFS formulas)
    # =====================================================================
    cws = wb.create_sheet("Coverage")
    categories = sorted({r["category"] for r in rows})
    cws.append(["Category"] + [label for _, label, _ in SUITES] + ["Total",
                                                                  "Passed",
                                                                  "Failed",
                                                                  "Pass rate"])
    style_header(cws, 1, 8)
    tc = "'Test Cases'"
    for cat in categories:
        rr = cws.max_row + 1
        cws.cell(row=rr, column=1, value=cat)
        for j, (_, label, _) in enumerate(SUITES, 2):
            cws.cell(row=rr, column=j,
                     value=f'=COUNTIFS({tc}!$D:$D,$A{rr},{tc}!$B:$B,{get_column_letter(j)}$1)')
        cws.cell(row=rr, column=6, value=f'=SUM(B{rr}:E{rr})')
        cws.cell(row=rr, column=7,
                 value=f'=COUNTIFS({tc}!$D:$D,$A{rr},{tc}!$E:$E,"Passed")')
        cws.cell(row=rr, column=8,
                 value=f'=COUNTIFS({tc}!$D:$D,$A{rr},{tc}!$E:$E,"Failed")')
        cws.cell(row=rr, column=9,
                 value=f'=IF(F{rr}=0,0,G{rr}/F{rr})')
        cws.cell(row=rr, column=9).number_format = "0.0%"
    tot = cws.max_row + 1
    cws.cell(row=tot, column=1, value="TOTAL").font = Font(bold=True)
    for col in range(2, 9):
        letter = get_column_letter(col)
        if col <= 5:
            cws.cell(row=tot, column=col,
                     value=f'=SUM({letter}2:{letter}{tot - 1})')
        elif col == 6:
            cws.cell(row=tot, column=col, value=f'=SUM(F2:F{tot - 1})')
        elif col == 7:
            cws.cell(row=tot, column=col, value=f'=SUM(G2:G{tot - 1})')
        elif col == 8:
            cws.cell(row=tot, column=col, value=f'=SUM(H2:H{tot - 1})')
        cws.cell(row=tot, column=col).font = Font(bold=True)
    cws.cell(row=tot, column=9, value=f'=IF(F{tot}=0,0,G{tot}/F{tot})')
    cws.cell(row=tot, column=9).number_format = "0.0%"
    cws.cell(row=tot, column=9).font = Font(bold=True)
    set_widths(cws, [34, 20, 22, 14, 16, 12, 12, 12, 12])
    cws.freeze_panes = "B2"
    for row in cws.iter_rows(min_row=1, max_row=cws.max_row, max_col=9):
        for cell in row:
            cell.border = BORDER

    # =====================================================================
    # Sheet 5: Environment
    # =====================================================================
    ews = wb.create_sheet("Environment")
    eheaders = ["Suite", "Started (UTC)", "Finished (UTC)", "Duration (s)",
                "Expected", "Recorded", "Key environment values"]
    ews.append(eheaders)
    style_header(ews, 1, len(eheaders))
    for name, label, _ in SUITES:
        d = data[name]
        env = d.get("environment", {}) or {}
        env_txt = clean("; ".join(f"{k}={v}" for k, v in list(env.items())[:8]),
                        900)
        ews.append([label, d["started_at"], d["finished_at"], d["duration_s"],
                    d["expected"], d["recorded"], env_txt])
    set_widths(ews, [22, 22, 22, 14, 12, 12, 90])
    ews.freeze_panes = "A2"
    for row in ews.iter_rows(min_row=1, max_row=ews.max_row, max_col=7):
        for cell in row:
            cell.border = BORDER
            cell.alignment = Alignment(vertical="top",
                                       wrap_text=(cell.column == 7))

    # =====================================================================
    # Sheet 1: Summary Dashboard (formula driven)
    # =====================================================================
    sws = wb.create_sheet("Summary Dashboard", 0)
    sws["A1"] = "Eventura — Complete Software Testing Suite"
    sws["A1"].font = TITLE_FONT
    sws["A2"] = (f"Generated {datetime.now(timezone.utc).isoformat(timespec='seconds')} "
                 f"from testing/results/*.json — every cell below is a live "
                 f"formula over the Test Cases sheet.")
    sws["A2"].font = Font(italic=True, size=10, color="595959")

    sws["A4"] = "Overall results"
    sws["A4"].font = SUB_FONT
    sws.append([])
    labels = [
        ("Total checks executed", f'=COUNTA({tc}!A2:A{last})'),
        ("Passed", f'=COUNTIF({tc}!E2:E{last},"Passed")'),
        ("Failed", f'=COUNTIF({tc}!E2:E{last},"Failed")'),
        ("Blocked", f'=COUNTIF({tc}!E2:E{last},"Blocked")'),
        ("Not Executed", f'=COUNTIF({tc}!E2:E{last},"Not Executed")'),
        ("Pass rate", "=IF(B6=0,0,B7/B6)"),
        ("Total execution time (s)",
         f"=SUM('Environment'!D2:D{1 + len(SUITES)})"),
        ("Defects raised", f"=COUNTA(Defects!A2:A{max(dlast, 2)})"),
    ]
    start = 6
    for i, (label, formula) in enumerate(labels):
        r = start + i
        sws.cell(row=r, column=1, value=label).font = Font(bold=True)
        c = sws.cell(row=r, column=2, value=formula)
        c.alignment = Alignment(horizontal="center")
        if label == "Pass rate":
            c.number_format = "0.00%"
        sws.cell(row=r, column=1).border = BORDER
        c.border = BORDER

    # per-suite block
    sws["A16"] = "Results by suite"
    sws["A16"].font = SUB_FONT
    hdr = ["Suite", "Checks", "Passed", "Failed", "Blocked", "Not Executed",
           "Pass rate"]
    for j, h in enumerate(hdr, 1):
        sws.cell(row=17, column=j, value=h)
    style_header(sws, 17, len(hdr))
    for i, (_, label, _) in enumerate(SUITES):
        r = 18 + i
        sws.cell(row=r, column=1, value=label)
        sws.cell(row=r, column=2, value=f'=COUNTIF({tc}!$B:$B,$A{r})')
        for k, st in enumerate(STATUSES, 3):
            sws.cell(row=r, column=k,
                     value=f'=COUNTIFS({tc}!$B:$B,$A{r},{tc}!$E:$E,"{st}")')
        pc = sws.cell(row=r, column=7,
                      value=f'=IF(B{r}=0,0,C{r}/B{r})')
        pc.number_format = "0.00%"
        for col in range(1, 8):
            sws.cell(row=r, column=col).border = BORDER
            sws.cell(row=r, column=col).alignment = Alignment(horizontal="center")
        sws.cell(row=r, column=1).alignment = Alignment(horizontal="left")
    tr = 18 + len(SUITES)
    sws.cell(row=tr, column=1, value="All suites").font = Font(bold=True)
    for col in range(2, 7):
        letter = get_column_letter(col)
        sws.cell(row=tr, column=col,
                 value=f"=SUM({letter}18:{letter}{tr - 1})").font = Font(bold=True)
    sws.cell(row=tr, column=7, value=f"=IF(B{tr}=0,0,C{tr}/B{tr})")
    sws.cell(row=tr, column=7).number_format = "0.00%"
    sws.cell(row=tr, column=7).font = Font(bold=True)
    for col in range(1, 8):
        sws.cell(row=tr, column=col).border = BORDER
        sws.cell(row=tr, column=col).alignment = Alignment(horizontal="center")
    sws.cell(row=tr, column=1).alignment = Alignment(horizontal="left")

    # severity block
    sws["A25"] = "Open defects by severity"
    sws["A25"].font = SUB_FONT
    sws.cell(row=26, column=1, value="Severity")
    sws.cell(row=26, column=2, value="Count")
    style_header(sws, 26, 2)
    for i, sev in enumerate(["Critical", "High", "Medium", "Low"]):
        r = 27 + i
        sws.cell(row=r, column=1, value=sev)
        sws.cell(row=r, column=2,
                 value=f'=COUNTIF(Defects!$D$2:$D${max(dlast, 2)},$A{r})')
        sws.cell(row=r, column=1).border = BORDER
        sws.cell(row=r, column=2).border = BORDER
        sws.cell(row=r, column=2).alignment = Alignment(horizontal="center")

    # status colour on the dashboard
    sws.conditional_formatting.add("B7", CellIsRule(
        operator="greaterThan", formula=["0"], fill=FILL_FAIL, font=FONT_FAIL))
    sws.conditional_formatting.add("B7", CellIsRule(
        operator="equal", formula=["0"], fill=FILL_PASS, font=FONT_PASS))
    sws.conditional_formatting.add("B12", CellIsRule(
        operator="greaterThanOrEqual", formula=["0.95"], fill=FILL_PASS,
        font=FONT_PASS))
    sws.conditional_formatting.add("B12", CellIsRule(
        operator="lessThan", formula=["0.95"], fill=FILL_BLOCK,
        font=FONT_BLOCK))

    set_widths(sws, [34, 16, 14, 14, 14, 18, 14])
    sws.freeze_panes = "A5"
    sws.sheet_view.showGridLines = False

    OUT.parent.mkdir(parents=True, exist_ok=True)
    wb.save(OUT)

    counts = {st: sum(1 for r in rows if r["status"] == st) for st in STATUSES}
    print(f"wrote {OUT}")
    print(f"  rows      : {len(rows)}")
    for k, v in counts.items():
        print(f"  {k:<14}: {v}")
    print(f"  defects   : {len(fails)}")
    return 0


if __name__ == "__main__":
    sys.exit(main())
