# FINDINGS

## 2026-12-18: Mendix 10.24.16 upgrade, dependencies, CVEs

**Toolchain on macOS.** The Mendix CDN only ships a Linux mxbuild, and there is no Studio Pro 10.24 on this Mac.
`mxcli docker check` falls back to Studio Pro **11.17**'s `mx`, which is fine for a check on a temp copy but
NOT for anything that writes (marketplace diff/update refuse: "reference project was built at 11.17").
What worked, all against the exact 10.24.16 toolchain in `~/.mxcli/mxbuild/10.24.16.96987`:
- `mx check`: `docker run mcr.microsoft.com/dotnet/runtime-deps:8.0 /mx/modeler/mx check /app/TBNCommon.mpr`
- full build incl. Java compile: image `eclipse-temurin:21-jdk` + `libicu-dev`, run
  `mxbuild --java-home=/opt/java/openjdk --java-exe-path=/opt/java/openjdk/bin/java --target=package`
  (`DOTNET_SYSTEM_GLOBALIZATION_INVARIANT=1` does not work: mxbuild needs the en-us culture)
- marketplace update/install/package: the **Linux** mxcli (`mxcli-linux-arm64`, v0.38.0; v0.36.0 has no
  linux-arm64 asset) inside that container. `package`/`sync-java-deps` need a JDK in the container (Gradle).
- `mxcli sync-java-deps` on the host works (it uses 11.17's Gradle sync) and leaves the .mpr byte-identical.

**CommunityCommons 10.0.5 → 11.5.2.** `marketplace diff` cannot run (needs 10.24 mx). Verified "no local edits"
by diffing `javasource/communitycommons` against the published 10.0.5 .mpk: only whitespace differs.
11.x declares its libraries as managed dependencies, so all 29 files in `userlib` (old guava, commons-io 2.11,
commons-lang3 3.12, owasp-java-html-sanitizer 20211018, pdfbox 2.0.30, …) were removed.
After the update the CC proxies are missing until mxbuild regenerates them (plain `javac` fails, mxbuild passes).

**Java deps.** TBNCommon declares `poi-ooxml 6.0.1` (Java 17 bytecode, OK for 10.24) and `joda-time 2.15.2`.
Resolved transitive set (log4j-api 2.26.1, commons-lang3 3.20.0, commons-io 2.22.0, …) is trivy-clean, so the
log4j-api / commons-lang3 pins planned earlier are unnecessary. `sync-java-deps` reports commons-io 2.21.0 "missing"
because Gradle picked 2.22.0: correct conflict resolution, not a fault.

**Verified:** 10.24.16 `mx check` 0 errors; mxbuild BUILD SUCCEEDED; trivy 0 vulns on vendorlib and on the
jars in the built .mda; `tests/java/TBNCommonHelpersTest.java` 25/25; exported `DIST/TBNCommon_2.0.0.mpk`
imported into a blank 10.24.16 app + CC 11.5.2 → 0 errors, BUILD SUCCEEDED.
Run the Java test: compile `javasource/tbncommon/{FileTypeDetector,LocaleUtils}.java`,
`javasource/tbncommon/actions/MaskUtils.java` and the test with `vendorlib/*` on the classpath, then
`java TBNCommonHelpersTest <any png>`.

**Not verified:** the app was not run, so `LoginUser`, POI's log4j-api inside the Mendix runtime, and the
microflows were not exercised at runtime.

**Rolled back: Atlas 2 → 3 and Administration.** Installing Atlas Core 3.22.1 / Atlas Web Content 3.9.0 /
Data Widgets 3.11.11 headlessly works, but Administration was hand-imported (no recorded marketplace version),
so `marketplace update` refuses even with `--no-baseline --force`. Drop + reinstall would lose entity GUIDs.
Left for Studio Pro (see MARKETPLACE_RELEASE.md). These are test-app modules, not TBNCommon dependencies.

**Headless import leaves duplicate jars.** Installing the .mpk with `mxcli marketplace install --file` into a blank
app left both commons-io 2.21/2.22 and commons-lang3 3.18/3.20 in its `vendorlib`. Studio Pro's Gradle sync
(or `rm -rf vendorlib && mxcli sync-java-deps`) resolves them to one version each.

**Stale build output.** `deployment/model/lib/userlib` still held jars from 2025 builds (POI 4, guava 27/32,
pdfbox 2.0.13, …) that trivy flagged; replaced with the output of the fresh 10.24.16 build. `deployment/data`
was not touched. `app.launch` written by the container build (paths under /app) was deleted.
trivy also flags the `mxcli` binary itself (Go stdlib): a dev tool, not part of the app.

## 2026-12-18: release documentation
README.md rewritten as the Marketplace documentation (function reference with parameters taken from the model,
recognised file types from FileTypeDetector, install and upgrade-from-1.x steps, release notes).
Checked against the code: allow lists split on `;`, `,` or spaces and accept a leading dot; IsMobile accepts
06–09 (regex `[6-9]`); IsThaiCitizenID strips non-digits; `Redirect` ignores its `location` parameter (always
`../index.html`); TranslateAmount returns '' above 14 digits; Thai date example verified (`18 ธันวาคม 2569`).
Module documentation set in `mdlsource/tbncommon-version.mdl`; DIST/TBNCommon_2.0.0.mpk re-exported with it
(mx check 0 errors).

## 2026-12-18: Production security, runtime tests, screenshots
- `mdlsource/app-security.mdl`: SecurityLevel PRODUCTION, demo users off → 10.24.16 `mx check` 0 errors.
  Password policy has no MDL statement in mxcli 0.36/0.38 (lint SEC002 suggests one that does not parse):
  set "minimum length 8" in Studio Pro.
- **The 10.24 runtime runs on this Mac** through the Linux mxcli in the `mxbuild-jdk21` container:
  `mxcli test tests/ -p TBNCommon.mpr --local --db-type hsqldb` and
  `mxcli run --local --db-type hsqldb --listen-addr 0.0.0.0` (default binds 127.0.0.1 inside the container;
  host port 8080 was taken by another app, so it was published on 8188).
  At Production the runtime does NOT create MxAdmin: call the M2EE action `create_admin_user` on the admin
  port (mxcli local admin password `mxcli-local-dev`).
- `tests/tbncommon.test.mdl` (generated by `tests/gen_tests.py` from `tests/fixtures/*.b64`): 54/54 pass.
  Runtime messages differ from the Java wrapper text: a CoreException's root-cause message is what the
  test sees. Accounts need a password at Production (validation error otherwise).
- **LoginUser** (browser, Playwright): blocked user refused; HttpOnly XASSESSIONID/XASID; works for an
  existing user. A user created in the same microflow is NOT found: `Core.getUser` with a system context
  and `Core.initializeSession` both run outside the caller's transaction. A sudo clone of the caller's
  context finds the user but `initializeSession` then fails ("UserObject must not be null"). 1.x had the
  same limitation. Fix: error message now says to commit + CommunityCommons.EndTransaction/StartTransaction
  first; verified that pattern signs in `tbn_demo`. Inside the test endpoint LoginUser refuses (no HTTP
  response), so the browser test is the only coverage for it.
- Log: `Log4j API could not find a logging provider` once (POI's log4j-api in vendorlib does not see the
  runtime's own log4j-to-slf4j bundle) — harmless, documented in README. Client error `reading 'loggedIn'`
  comes from the test app's Atlas 2 widgets.
- Screenshots: `SCREENSHOT/01-*`, `02-*` of `MyFirstModule.Home` (showcase, `mdlsource/demo-showcase.mdl`),
  test buttons and the dev feedback bar hidden with CSS at capture time. Test-only LoginUser buttons and a
  known MxAdmin password were applied to the scratch copy only, never to this project.
- DIST/TBNCommon_2.0.0.mpk re-exported (LoginUser message), trivy 0, imported into a blank 10.24.16 app:
  0 errors, BUILD SUCCEEDED.

## 2026-12-18: Thai number text in Java
- Captured the 1.x `TranslateAmount` output on the 10.24 runtime for 32 inputs first.
  - Wrong in 1.x: `0`→'' ; 14 digits→wrong words ; >14→'' ; `2,500`→สองหมื่นพันห้าร้อย ; `12.50`→หนึ่งหมื่นสองพันร้อยห้าสิบ ; `-5`→สิบห้า ; `abc`→ร้อยสิบ.
  - Right in 1.x: every plain integer up to 13 digits (เอ็ด rule incl. 1000001→หนึ่งล้านเอ็ด, 101000000→หนึ่งร้อยเอ็ดล้าน).
- New `javasource/tbncommon/ThaiNumberText.java` (BigInteger groups of 6 joined by ล้าน). Java actions `NumberToThaiText` and `NumberToThaiBahtText` (HALF_UP to satang, BAHTTEXT style).
- `TranslateAmount` keeps its signature: strip `[,\s]`, `parseDecimal(x, empty)`, then the Java action. `NumberString` (75 activities, 3 lint warnings) is dropped.
- mxcli refuses `create or replace` of an existing microflow whose path shape changes (MDL-V1-REBUILD). Fix: a one-time drop+create in a scratch script, then keep `create or modify` in `mdlsource/` (exec twice → unchanged). The same was needed for the showcase microflow (decision calling a rule).
- Verified:
  - `tests/java/ThaiNumberTextTest.java` 54/54 (`javac -encoding UTF-8`).
  - Runtime tests 79/79, including 11 inputs that must equal 1.x output.
  - `mx check` 0 errors.
  - mpk re-exported (41 files) and imported into a blank 10.24.16 app: 0 errors, BUILD SUCCEEDED.
  - lint module warnings: QUAL001/QUAL003 gone; report 80→82.

## 2026-12-18: Marketplace listing already at 4.0.0 → release is 5.0.0
- `mxcli marketplace search TBNCommon`: listing "TBN Commons", content 117815, TBN Corporation PLC., Apache 2.0, latest 4.0.0 (2025-05-27, Mendix 10.18.4).
- Downloaded 4.0.0 and checked it. It is the same module: same 13 Java actions, 4 microflows and 8 rules, and the user code is the pre-upgrade code. It ships 17 jars in vendorlib, including:
  - `log4j-1.2.8` (end-of-life);
  - POI 5.3.0;
  - jmimemagic 0.1.5;
  - `commons-lang3-3.14.0`, which trivy reports with 1 vulnerability.
- Renumbered to **5.0.0**, because Marketplace needs a higher number and this release has breaking changes. Upgrade docs now say "from 4.x".
- Upgrade test in a blank 10.24.16 app:
  - Installed 4.0.0, dropped the module, installed 5.0.0 (as a Studio Pro replace would): BUILD SUCCEEDED, but the .mda shipped POI 5.3.0 **and** 6.0.1, plus log4j 1.2.8. The 4.x vendorlib jars are not removed by a module update.
  - Deleting all 17 jars (the list is in the README) gives BUILD SUCCEEDED and trivy 0 on vendorlib.
- `mxcli marketplace install --file` does not overwrite an installed module; it points to `marketplace update`, which only takes an online version.
- mxcli has no publish or upload command. The Mendix Marketplace has no upload API, so the upload is done in the Marketplace portal.
- `DIST/TBNCommon_5.0.0.mpk` (18.5 MB):
  - mx check: 0 errors;
  - tests: 79/79;
  - trivy: 0;
  - installs as module version 5.0.0.

  `DIST/TBNCommon_2.0.0.mpk` is removed.
