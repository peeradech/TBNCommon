# TBNCommon 5.0.0: ส่ง release ขึ้น Mendix Marketplace

ไฟล์ที่จะ upload: **`DIST/TBNCommon_5.0.0.mpk`**
(export ด้วย mx 10.24.16, module version 5.0.0, มีเฉพาะไฟล์ของโมดูล TBNCommon + Java dependencies ที่จัดการด้วย Gradle, ไม่มี jar ใน userlib)

- เอกสารสำหรับผู้ใช้: `README.md` (function reference, installation, upgrade จาก 4.x, release notes)
- บันทึกทางเทคนิคของการอัปเกรด: `FINDINGS.md`

**ประกาศเดิมบน Marketplace:** "TBN Commons" (content ID 117815, TBN Corporation PLC., Apache 2.0) ล่าสุดคือ 4.0.0 (2025-05-27, Mendix 10.18.4+)
- ตรวจแล้วว่า 4.0.0 เป็นโมดูลเดียวกัน (Java actions, microflows และ rules ชุดเดียวกัน) แต่ยังเป็นโค้ดเดิม และมี jar ที่มีช่องโหว่ (log4j 1.2.8, POI 5.3.0, jmimemagic 0.1.5)
- เวอร์ชันนี้จึงต้องเป็น **5.0.0** (Marketplace ไม่รับเลขที่ต่ำกว่าเดิม และมี breaking change)
- ต้อง upload เป็น **Add new version** ของประกาศเดิม ไม่ใช่สร้างใหม่

---

## 1. Checklist ก่อนส่ง

| # | รายการ | สถานะ |
|---|---|---|
| 1 | โปรเจกต์เป็น Mendix 10.24.16, `mx check` 0 errors | ✅ |
| 2 | Build เต็ม (mxbuild 10.24.16 + JDK 21) compile Java ผ่าน | ✅ |
| 3 | Community Commons 11.5.2 | ✅ |
| 4 | Java dependencies: `poi-ooxml 6.0.1`, `joda-time 2.15.2` | ✅ |
| 5 | trivy: ไม่มีช่องโหว่ใน vendorlib, ใน .mda และใน mpk | ✅ |
| 6 | ทดสอบ helper Java (`tests/java/TBNCommonHelpersTest.java`) 25/25 | ✅ |
| 7 | Module version 5.0.0 และ module documentation | ✅ |
| 8 | Import mpk เข้าแอปเปล่า 10.24.16 + Community Commons 11.5.2: 0 errors, build ผ่าน | ✅ |
| 9 | ลบไฟล์ release เก่าที่มี jar มีช่องโหว่ (`packages/TBNCommon.mpk`, `releases/TBNCommon_1.0.0.5.mda`) | ✅ |
| 10 | ทดสอบ runtime 10.24.16 (Production security): microflow tests 79/79 + ทดสอบ LoginUser ใน browser | ✅ |
| 11 | License เปลี่ยนเป็น Apache-2.0 | ✅ |
| 12 | Screenshot ใหม่ใน `SCREENSHOT/` (จากแอปที่รันจริง) | ✅ |
| 13 | Security ของแอปทดสอบเป็น Production | ✅ |
| 14 | (แนะนำ) ตั้ง password policy ขั้นต่ำ 8 ตัวใน Studio Pro (mxcli ยังตั้งไม่ได้) | ⬜ ไม่บังคับ |

## 2. ผลทดสอบ runtime (ทำแล้ว 2026-12-18)
รันบน runtime Mendix 10.24.16 ตัวจริง (ใน Docker, JDK 21), security level Production, database ใหม่

- **Microflow tests `tests/tbncommon.test.mdl`: 79/79 ผ่าน**
  file-type ด้วยไฟล์จริง (PDF, PNG, XLSX, XLS, DOCX, ZIP, .exe ที่ปลอมเป็น .pdf, HTML, ข้อความไทย), CountLineFileExcel (.xls/.xlsx), HashFile, MoveFile* (กัน path traversal), วันที่ th-TH/en-US, Mask*, rules ทั้ง 8 ตัว, NumberToThaiText / NumberToThaiBahtText / TranslateAmount (รวม 11 กรณีที่ต้องได้ผลเหมือน 4.0.0), DS_Metadata
- **LoginUser ใน browser จริง (Playwright):**
  - user ที่ถูก block ถูกปฏิเสธ ("User is blocked or inactive")
  - สร้าง user ใหม่แล้ว login ได้ (ต้อง EndTransaction ก่อน ดู README) หลัง reload เป็น `tbn_demo`
  - cookie `XASSESSIONID` และ `XASID` เป็น HttpOnly (Secure จะติดเมื่อใช้ HTTPS)
  - หลักฐาน: `tests/evidence/loginuser-signed-in-as-tbn_demo.png`
- **หน้า showcase** (`MyFirstModule.Home`) รันทุกฟังก์ชันสดๆ ผลถูกต้องทั้ง 20 แถว
- log: มี `Log4j API could not find a logging provider` หนึ่งครั้ง (ไม่มีผล ดู README "Known messages")
  และ client error `reading 'loggedIn'` จาก widget Atlas 2 เก่าของแอปทดสอบ (ไม่เกี่ยวกับ TBNCommon)

ถ้าจะลองเองใน Studio Pro: เปิดโปรเจกต์ → Run locally → ตั้งรหัส MxAdmin (Production ไม่มี demo user) → login แล้วดูหน้าแรก

## 3. ข้อมูลที่ต้องกรอกบน Marketplace (คัดลอกได้เลย)

**Name:** TBN Commons (ชื่อเดิมของประกาศ; ชื่อโมดูลในแอปยังเป็น TBNCommon)
**Version:** 5.0.0
**Minimum Studio Pro version:** 10.24.16
**Category:** Utility

**License:** Apache-2.0 (ไฟล์ `LICENSE` และ `NOTICE`)

**Short description:**
> Reusable Java actions, microflows and rules: dates with Thai locale, file type validation by content, Excel row counting, string masking, Thai number and baht text, and Thai validation rules.

**Description:**
> TBNCommon adds reusable building blocks to your Mendix app:
> - **Dates:** format and parse dates with a locale and time zone (Thai Buddhist calendar supported), validate date strings.
> - **Files:** validate the real type of an upload from its content (fails closed, so a renamed .exe is rejected), count rows in .xls/.xlsx, MD5 checksum, move files into Mendix local storage.
> - **Strings:** mask e-mail addresses and parts of strings; read numbers as Thai words and write Thai baht text (like Excel BAHTTEXT).
> - **Session:** sign a user in after your own authentication step (SSO, OTP), sign out.
> - **Rules:** Thai citizen ID, Thai mobile number, e-mail, decimal, number, hex colour, English/Thai characters.
> - **Microflows:** app version metadata, HTTP redirect.
>
> Requires Community Commons 11.x. Java libraries are managed dependencies, so nothing is added to userlib.

**Documentation:** วางเนื้อหา `README.md` ตั้งแต่หัวข้อ "Compatibility" ถึง "Rules"

**Release notes (5.0.0):**
> Security release for Mendix 10.24+. All users should upgrade.
>
> Security fixes:
> - IsMatchMimeType and IsMatchFileType now fail closed: unknown content no longer passes, and a plain ZIP is no longer accepted as DOCX/XLSX/PPTX.
> - MoveFileToLocalStorage is restricted to `<app>/data/files` (path traversal fixed); MoveFileDocumentToLocalStorage validates the UUID.
> - LoginUser sets HttpOnly cookies, refuses blocked or inactive users and ends the anonymous session.
> - Apache POI 6.0.1 (CVE-2019-12415, CVE-2025-31672). Removed POI 4.0.0, poi-scratchpad 3.8-beta3 (CVE-2012-0213, CVE-2022-26336), jmimemagic, oro and commons-codec 1.11.
> - Zip-bomb protection in the file-type checks; ParseDateTimeWithLocale no longer logs its input.
>
> New: NumberToThaiText and NumberToThaiBahtText Java actions.
>
> Improvements: Thai number reading rewritten in Java (any length; the NumberString microflow is removed). Java libraries are managed dependencies (no userlib jars); no deprecated Java APIs.
>
> Behaviour changes: requires Studio Pro 10.24.16+, Java 17+ and Community Commons 11.x. File-type allow lists match whole entries, not substrings: check your allow lists. MoveFileToLocalStorage only accepts folders inside data/files. MaskEmail uses the mask parameter. TranslateAmount now reads 0, numbers of 14 digits or more, commas, decimals and negative numbers correctly, and returns empty for text that is not a number.
>
> Upgrading from 4.x: update Community Commons to 11.x first and delete the 17 jars 4.x put in vendorlib: updating the module does not remove them, and they include POI 5.3.0 and log4j 1.2.8 (the list is in the documentation).

**Screenshots:** `SCREENSHOT/01-TBNCommon-showcase-full.png` และ `SCREENSHOT/02-TBNCommon-showcase-top.png` (หน้า showcase ที่รันบน 10.24.16 จริง) รูปของ 1.x ย้ายไป `SCREENSHOT/1.x/` แล้ว
(ยังไม่มีภาพ App Explorer / Toolbox จาก Studio Pro เพราะเครื่องนี้ไม่มี Studio Pro 10.24 ถ้าต้องการให้ capture เองแล้วใส่เพิ่ม)

## 4. ขั้นตอน upload
1. เข้า https://marketplace.mendix.com/link/component/117815 ด้วยบัญชีที่เป็น publisher ของ TBN Corporation PLC. → **Manage** / My Content → TBN Commons → **Add new version**
2. Upload `DIST/TBNCommon_5.0.0.mpk`
3. กรอกข้อมูลตามข้อ 3
4. Submit for review

## 5. ถ้าต้อง export mpk ใหม่
- Studio Pro: App Explorer → คลิกขวา **TBNCommon** → **Export module package…** → ไม่ต้องติ๊ก jar ใดๆ
- หรือ headless: ดูคำสั่งใน `FINDINGS.md` (ต้องใช้ mx 10.24.16 + JDK ใน Docker)
- เวอร์ชันโมดูลและคำอธิบายตั้งไว้ใน `mdlsource/tbncommon-version.mdl` ถ้าจะออกเวอร์ชันใหม่ให้แก้ที่นั่นแล้ว exec
- ทุกครั้งที่แก้โมดูล ให้ลอง import เข้าแอปเปล่าก่อนส่ง

## แอปทดสอบ (ไม่ใช่ส่วนของ release)
`TBNCommon.mpr` ยังใช้ Atlas 2 (`Atlas_UI_Resources`) และ Administration เวอร์ชันเก่า (security level เป็น Production แล้ว)
ไม่มีผลกับโมดูลที่ส่ง Marketplace ถ้าจะอัปเกรดต้องทำใน Studio Pro (Administration อัปเดตแบบ headless ไม่ได้ ดู `FINDINGS.md`)

Backup: `../TBNCommon_backup_9.24_20261218-0741/` (ก่อนแปลง) และ `../TBNCommon_backup_10.24_converted_20261218-0807/` (หลังแปลง ก่อนอัปเกรดโมดูล)
