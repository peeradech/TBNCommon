import pathlib, sys
fx = pathlib.Path(sys.argv[1]); out = pathlib.Path(sys.argv[2])
b = {n: (fx / f"{n}.b64").read_text() for n in ["pdf","xlsx","exe"]}
rows = []
n = [0]
def row(cat, fn, inp, expr_lines, outexpr):
    n[0] += 1; i = n[0]
    rows.append(f"""  -- {fn}
{expr_lines}  $r{i} = create MyFirstModule."DemoResult" ("Sort" = {i}, "Category" = '{cat}', "FunctionName" = '{fn}', "Input" = '{inp}', "Output" = {outexpr});
  add $r{i} to $Results;
""")
def fd(var, kind, name):
    return f"""  ${var} = create System.FileDocument (Name = '{name}');
  $ok_{var} = call java action CommunityCommons.Base64DecodeToFile(encoded = '{b[kind]}', targetFile = ${var});
"""
row("Date", "FormatDateTimeWithLocale", "now, d MMMM yyyy HH:mm, Asia/Bangkok, th-TH",
    "  $d1 = call java action TBNCommon.FormatDateTimeWithLocale(date = [%CurrentDateTime%], pattern = 'd MMMM yyyy HH:mm', timeZone = 'Asia/Bangkok', defaultValue = empty, language = 'th', country = 'TH');\n", "$d1")
row("Date", "FormatDateTimeWithLocale", "now, EEEE d MMMM yyyy, Asia/Bangkok, en-US",
    "  $d2 = call java action TBNCommon.FormatDateTimeWithLocale(date = [%CurrentDateTime%], pattern = 'EEEE d MMMM yyyy', timeZone = 'Asia/Bangkok', defaultValue = empty, language = 'en', country = 'US');\n", "$d2")
row("Date", "ParseDateTimeWithLocale", '18 ธันวาคม 2569 (th-TH)',
    "  $p1 = call java action TBNCommon.ParseDateTimeWithLocale(date = '18 ธันวาคม 2569', pattern = 'd MMMM yyyy', language = 'th', country = 'TH', defaultValue = empty);\n", "formatDateTimeUTC($p1, 'yyyy-MM-dd')")
row("Date", "IsValidDate", "30/02/2023, dd/MM/yyyy",
    "  $v1 = call java action TBNCommon.IsValidDate(strDate = '30/02/2023', format = 'dd/MM/yyyy');\n", "toString($v1)")
row("File", "IsMatchFileType", "invoice.pdf (real PDF), allow PDF;DOCX",
    fd("f1","pdf","invoice.pdf") + "  $m1 = call java action TBNCommon.IsMatchFileType(File = $f1, MimeType = 'PDF;DOCX');\n  delete $f1;\n", "toString($m1)")
row("File", "IsMatchFileType", "invoice.pdf (renamed .exe), allow PDF;DOCX",
    fd("f2","exe","invoice.pdf") + "  $m2 = call java action TBNCommon.IsMatchFileType(File = $f2, MimeType = 'PDF;DOCX');\n  delete $f2;\n", "toString($m2)")
row("File", "IsMatchMimeType", "report.xlsx, allow application/pdf;application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
    fd("f3","xlsx","report.xlsx") + "  $m3 = call java action TBNCommon.IsMatchMimeType(File = $f3, MimeType = 'application/pdf;application/vnd.openxmlformats-officedocument.spreadsheetml.sheet');\n  delete $f3;\n", "toString($m3)")
row("File", "CountLineFileExcel", "report.xlsx (5 rows)",
    fd("f4","xlsx","report.xlsx") + "  $c1 = call java action TBNCommon.CountLineFileExcel(ImportExcelDoc = $f4);\n  delete $f4;\n", "toString($c1)")
row("File", "HashFile", "invoice.pdf",
    fd("f5","pdf","invoice.pdf") + "  $h1 = call java action TBNCommon.HashFile(file = $f5);\n  delete $f5;\n", "$h1")
row("String", "MaskEmail", "somchai@tbn.co.th, mask *",
    "  $s1 = call java action TBNCommon.MaskEmail(email = 'somchai@tbn.co.th', mask = '*');\n", "$s1")
row("String", "MaskString", "0812345678, 3..7, mask X",
    "  $s2 = call java action TBNCommon.MaskString(param = '0812345678', start = 3, end = 7, mask = 'X');\n", "$s2")
row("String", "NumberToThaiText", "12345678901234.5",
    "  $t1 = call java action TBNCommon.NumberToThaiText(Amount = 12345678901234.5);\n", "$t1")
row("String", "NumberToThaiBahtText", "1500.75",
    "  $t2 = call java action TBNCommon.NumberToThaiBahtText(Amount = 1500.75);\n", "$t2")
row("Microflow", "TranslateAmount (4.x API)", "2,500",
    "  $t3 = call microflow TBNCommon.TranslateAmount(AmountUnit = '2,500');\n", "$t3")
row("Microflow", "DS_Metadata", "metadata.json",
    "  $md = call microflow TBNCommon.DS_Metadata();\n", "'Mendix ' + $md/RuntimeVersion")
def rule(fn, param, value):
    n[0] += 1; i = n[0]
    rows.append(f"""  -- {fn}
  declare $b{i} Boolean = false;
  if TBNCommon.{fn}({param} = '{value}') then
    set $b{i} = true;
  end if;
  $r{i} = create MyFirstModule."DemoResult" ("Sort" = {i}, "Category" = 'Rule', "FunctionName" = '{fn}', "Input" = '{value}', "Output" = toString($b{i}));
  add $r{i} to $Results;
""")
rule("IsThaiCitizenID", "citizenID", "1-1017-00203-45-0")
rule("IsMobile", "mobileNumber", "0812345678")
rule("IsEmailFormat", "input", "somchai@tbn.co.th")
rule("IsString_TH", "Input", "สวัสดี123")
n[0] += 1
rows.append(f"""  -- Session
  $r{n[0]} = create MyFirstModule."DemoResult" ("Sort" = {n[0]}, "Category" = 'Session', "FunctionName" = 'Signed in as', "Input" = 'LoginUser / Logout', "Output" = $currentUser/Name);
  add $r{n[0]} to $Results;
""")
mdl = f"""mdl 1;

/* Test app showcase for TBNCommon (not part of the TBNCommon module).
   Runs each function live on the home page; used for the Marketplace screenshots. */

/** One line on the showcase page: a TBNCommon function, its input and its live output. */
create or modify non-persistent entity MyFirstModule."DemoResult" (
  "Sort": Integer,
  "Category": String(50),
  "FunctionName": String(100),
  "Input": String(400),
  "Output": String(400)
);

grant read * on entity MyFirstModule."DemoResult" to MyFirstModule."User";

/** Data source of the showcase: calls each TBNCommon function and returns the results. */
create or modify microflow MyFirstModule."DS_TBNCommonShowcase" ()
returns list of MyFirstModule."DemoResult"
folder 'TBNCommon showcase'
begin
  $Results = create list of MyFirstModule."DemoResult";
{''.join(rows)}  return $Results;
end;

grant execute on microflow MyFirstModule."DS_TBNCommonShowcase" to MyFirstModule."User";

create or modify page MyFirstModule."Home" (
  Title: 'TBNCommon',
  Layout: Atlas_UI_Resources.Atlas_Default,
  Class: 'page-dashboard'
) {{
  container cHeader (Class: 'pageheader') {{
    dynamictext tTitle (Content: 'TBNCommon 5.0.0', RenderMode: H2, Class: 'pageheader-title')
    dynamictext tSub (Content: 'Live results from the TBNCommon Java actions, microflows and rules on Mendix 10.24', RenderMode: Paragraph, Class: 'pageheader-subtitle')
  }}
  container cBody (Class: 'card') {{
    layoutgrid gHead {{
      row (Class: 'tbn-head') {{
        column (DesktopWidth: 2, TabletWidth: 2, PhoneWidth: 12) {{ dynamictext hCat (Content: 'Category', RenderMode: H5) }}
        column (DesktopWidth: 3, TabletWidth: 3, PhoneWidth: 12) {{ dynamictext hFn (Content: 'Function', RenderMode: H5) }}
        column (DesktopWidth: 4, TabletWidth: 4, PhoneWidth: 12) {{ dynamictext hIn (Content: 'Input', RenderMode: H5) }}
        column (DesktopWidth: 3, TabletWidth: 3, PhoneWidth: 12) {{ dynamictext hOut (Content: 'Result', RenderMode: H5) }}
      }}
    }}
    listview lvResults (DataSource: MICROFLOW MyFirstModule."DS_TBNCommonShowcase", Class: 'lv-bordered') {{
      layoutgrid gRow {{
        row {{
          column (DesktopWidth: 2, TabletWidth: 2, PhoneWidth: 12) {{ dynamictext vCat (Content: '{{1}}', ContentParams: ({{1}} = Category), RenderMode: Paragraph) }}
          column (DesktopWidth: 3, TabletWidth: 3, PhoneWidth: 12) {{ dynamictext vFn (Content: '{{1}}', ContentParams: ({{1}} = FunctionName), RenderMode: Paragraph) }}
          column (DesktopWidth: 4, TabletWidth: 4, PhoneWidth: 12) {{ dynamictext vIn (Content: '{{1}}', ContentParams: ({{1}} = Input), RenderMode: Paragraph) }}
          column (DesktopWidth: 3, TabletWidth: 3, PhoneWidth: 12) {{ dynamictext vOut (Content: '{{1}}', ContentParams: ({{1}} = Output), RenderMode: Paragraph) }}
        }}
      }}
    }}
  }}
}};

grant view on page MyFirstModule."Home" to MyFirstModule."User";
"""
out.write_text(mdl, encoding="utf-8"); print(n[0], "rows")
