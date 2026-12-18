# TBNCommon

Reusable Java actions, microflows and rules for Mendix apps: dates with locale (Thai Buddhist calendar included), file type validation by content, Excel row counting, file storage helpers, string masking, Thai validation rules and Thai amount wording.

## Compatibility

| | |
|---|---|
| Studio Pro | **10.24.16** or later (Mendix 10 and 11) |
| Java | 17 or 21 |
| Module version | 5.0.0 |
| License | Apache-2.0 (see `LICENSE` and `NOTICE`) |

## Dependencies

**Modules**
- [Community Commons](https://marketplace.mendix.com/link/component/170) **11.x** (used by `DS_Metadata`; tested with 11.5.2). Install it before TBNCommon.

**Java libraries** (managed dependencies of the module; Studio Pro downloads them into `vendorlib` with Gradle)

| Library | Version | Used by |
|---|---|---|
| `org.apache.poi:poi-ooxml` | 6.0.1 | `CountLineFileExcel`, legacy Office detection in the file-type checks |
| `joda-time:joda-time` | 2.15.2 | `IsValidDate` |

Gradle also resolves their transitive libraries (log4j-api 2.26.1, commons-io 2.22.0, commons-compress 1.28.0, xmlbeans 5.4.1, …). A trivy scan of the resolved set found no known vulnerabilities (December 2026). Nothing is shipped in `userlib`. All other functions use only the JDK.

## Installation

1. Install **Community Commons 11.x** from the Marketplace.
2. Install **TBNCommon** from the Marketplace. Studio Pro synchronises the Java dependencies; let it finish.
3. Press **F4** (Check for errors): there should be no errors.
4. The module has no module roles, pages or snippets. Call its actions, microflows and rules from your own microflows, and secure those microflows with your own module roles.

### Upgrading from 4.x or earlier

1. Upgrade the app to Studio Pro 10.24.16 or later, and update Community Commons to 11.x.
2. Delete the jars that earlier TBNCommon versions installed, if nothing else in your app uses them. Two POI versions on the classpath break `CountLineFileExcel`.
   - **From 4.x**, delete all 17 jars that 4.x put in `vendorlib`. Updating the module does not remove them, and a build then ships two POI versions and old jars with known CVEs (`log4j-1.2.8`, `commons-lang3-3.14.0`). Studio Pro downloads the versions 5.0.0 needs again when it synchronises the managed dependencies. The jars: `commons-codec-1.17.0.jar`, `commons-collections4-4.4.jar`, `commons-compress-1.26.2.jar`, `commons-io-2.16.1.jar`, `commons-lang3-3.14.0.jar`, `commons-logging-1.0.4.jar`, `commons-math3-3.6.1.jar`, `curvesapi-1.08.jar`, `jmimemagic-0.1.5.jar`, `joda-time-2.13.1.jar`, `log4j-1.2.8.jar`, `log4j-api-2.23.1.jar`, `poi-5.3.0.jar`, `poi-ooxml-5.3.0.jar`, `poi-ooxml-lite-5.3.0.jar`, `SparseBitSet-1.3.jar`, `xmlbeans-5.2.1.jar`.
   - **From 3.x or older**, in `userlib` (with their `.RequiredLib` files): `jmimemagic-0.1.0.jar`, `oro-2.0.8.jar`, `poi-4.0.0.jar`, `poi-ooxml-4.0.0.jar`, `poi-ooxml-schemas-4.0.0.jar`, `poi-scratchpad-3.8-beta3.jar`, `commons-codec-1.11.jar`, older `joda-time` jars.
3. Update TBNCommon, press F4 and run your tests.
4. Read **Behaviour changes** under release notes 5.0.0: the file-type checks are stricter now.

## Function reference

### Date and time (`Java/Date Time`)

| Action | Parameters | Returns |
|---|---|---|
| **FormatDateTimeWithLocale** | `date`, `pattern`, `timeZone`, `defaultValue`, `language`, `country` | String |
| **ParseDateTimeWithLocale** | `date` (String), `pattern`, `language`, `country`, `defaultValue` | DateTime |
| **IsValidDate** | `strDate`, `format` | Boolean |

- **FormatDateTimeWithLocale** formats `date` (or `defaultValue` when `date` is empty) with a `java.text.SimpleDateFormat` pattern in the given locale and time zone (e.g. `Asia/Bangkok`; empty uses the server time zone). Language `th` + country `TH` gives Buddhist-era years (2569). It returns an empty string when both dates are empty.
  Example: pattern `d MMMM yyyy`, language `th`, country `TH` → `18 ธันวาคม 2569`.
- **ParseDateTimeWithLocale** parses a string with a `SimpleDateFormat` pattern in the given locale and returns `defaultValue` when it cannot be parsed. The input value is not written to the log.
- **IsValidDate** returns true when `strDate` matches `format` (Joda-Time pattern syntax, e.g. `dd/MM/yyyy`). Impossible dates such as `30/02/2023` return false.

### Files (`Java/File`)

| Action | Parameters | Returns |
|---|---|---|
| **IsMatchFileType** | `File` (FileDocument), `MimeType` (allow list) | Boolean |
| **IsMatchMimeType** | `File` (FileDocument), `MimeType` (allow list) | Boolean |
| **CountLineFileExcel** | `ImportExcelDoc` (FileDocument) | Integer |
| **HashFile** | `file` (FileDocument) | String |
| **MoveFileDocumentToLocalStorage** | `file` (FileDocument) | Boolean |
| **MoveFileToLocalStorage** | `sourcePath` (String) | Boolean |

**IsMatchFileType / IsMatchMimeType** detect the real type of an uploaded file from its content (magic bytes), not from its name, and check it against an allow list separated by `;`, `,` or spaces.
- `IsMatchFileType` accepts extensions and/or MIME types: `PDF;DOCX;XLSX` or `application/pdf;image/png`.
- `IsMatchMimeType` is meant for MIME types: `application/pdf;application/msword;text/plain;application/zip;image/jpeg;image/png`.
- Entries are matched whole and case-insensitively, not as substrings. A leading dot is allowed (`.pdf`).
- They **fail closed**: unknown content, an empty allow list or an empty file returns `false`. An `.exe` renamed to `.pdf` is rejected.
- HTML, SVG, XML and RTF content is never reported as `text/plain`. Plain text is recognised in UTF-8, UTF-16 (with BOM) and single-byte encodings such as Windows-874/TIS-620.
- For backward compatibility, DOCX/XLSX/PPTX also match `application/zip`, and XLS/PPT also match `application/msword`.

Recognised types:

| Type | Extensions | MIME types |
|---|---|---|
| PDF | pdf, ai | application/pdf |
| PNG / JPEG / GIF / BMP / TIFF / WEBP / HEIC | png; jpg, jpeg, jpe; gif; bmp; tif, tiff; webp; heic, heif | image/png, image/jpeg, image/gif, image/bmp, image/tiff, image/webp, image/heic, image/heif |
| MP4 / MOV / M4A | mp4, m4v; mov; m4a | video/mp4, video/quicktime, audio/mp4 |
| DOCX / XLSX / PPTX | docx, docm, dotx; xlsx, xlsm, xltx; pptx, pptm, potx | the OpenXML MIME types, plus application/zip |
| DOC / XLS / PPT | doc, dot; xls, xlt; ppt, pot, pps | application/msword, application/vnd.ms-excel, application/vnd.ms-powerpoint |
| MSG / VSD / other OLE2 | msg; vsd; msi | application/vnd.ms-outlook, application/vnd.visio, application/x-ole-storage |
| ZIP | zip | application/zip, application/x-zip-compressed |
| RTF / SVG / HTML / XML | rtf; svg; html, htm; xml | application/rtf, text/rtf; image/svg+xml; text/html; application/xml, text/xml |
| Text | txt, csv, log | text/plain, text/csv |

Any other content (MP3, RAR, executables, …) is unknown and never matches.

- **CountLineFileExcel** returns the last row number of the first sheet (0-based), or -1 when the sheet is empty. It supports `.xls` and `.xlsx` and detects the format from the content. Rows that once had content may still be counted (Apache POI behaviour).
- **HashFile** returns the MD5 checksum of the file contents as upper-case hex. Use it for checksums and duplicate detection only, not for security.
- **MoveFileDocumentToLocalStorage** copies a FileDocument's contents (e.g. stored in S3) to local storage in the Mendix folder layout `<app>/data/files/xx/yy/<uuid>`.
- **MoveFileToLocalStorage** reorganises the UUID-named files in a folder into the Mendix layout. The folder must be inside `<app>/data/files`; other files, folders and symbolic links are skipped.

### String (`Java/String`)

| Action | Parameters | Returns |
|---|---|---|
| **MaskEmail** | `email`, `mask` | String |
| **MaskString** | `param`, `start`, `end`, `mask` | String |
| **NumberToThaiText** | `Amount` (Decimal) | String |
| **NumberToThaiBahtText** | `Amount` (Decimal) | String |

- **MaskEmail** masks the part before `@` with the first character of `mask`, keeping its first and last character when it has 4 or more: `somchai@tbn.co.th` → `s*****i@tbn.co.th`. A value without `@` is masked as a whole.
- **MaskString** replaces the characters from `start` (inclusive, 0-based) to `end` (exclusive): `MaskString('0812345678', 3, 7, '*')` → `081****678`.
- **NumberToThaiText** reads a number as Thai words, with any number of digits: `1250000` → หนึ่งล้านสองแสนห้าหมื่น, `101` → หนึ่งร้อยเอ็ด, `1000000000000` → หนึ่งล้านล้าน, `0` → ศูนย์, `-5` → ลบห้า. A fraction is read digit by digit after จุด: `12.5` → สิบสองจุดห้า. Empty input returns an empty string.
- **NumberToThaiBahtText** writes an amount as on a receipt or cheque, like Excel `BAHTTEXT`. It rounds half-up to satang: `21.25` → ยี่สิบเอ็ดบาทยี่สิบห้าสตางค์, `100` → หนึ่งร้อยบาทถ้วน, `0.50` → ห้าสิบสตางค์. Empty input returns an empty string.

### Session (`Java/Other`)

| Action | Parameters | Returns |
|---|---|---|
| **LoginUser** | `user` (System.User) | Boolean |
| **Logout** | – | Boolean |

- **LoginUser** signs in the given user from a web request: it creates a new session and sets the session cookie (name taken from the runtime configuration) and the `XASID` cookie as HttpOnly. It ends the caller's anonymous session, refuses blocked or inactive users and logs each sign-in. Secure and SameSite follow your runtime and proxy configuration; check them on your deployment.
- **Logout** signs out the current session.

**Just-in-time provisioning:** the session is created in its own transaction, so a user created in the same microflow is not visible to it yet (`User not found`). Commit the new user, call `CommunityCommons.EndTransaction` and `CommunityCommons.StartTransaction`, then call `LoginUser`.

> **Security warning: LoginUser does not check a password.** Only call it after your own authentication step (SSO callback, OTP, signed token, …) has verified who the user is. Never pass a user chosen by the client, and never expose a microflow that calls it to anonymous users without that check.

### Microflows

| Microflow | Parameters | Returns | Description |
|---|---|---|---|
| **DS_Metadata** | – | `TBNCommon.Metadata` | Reads `metadata.json` of the running app (runtime version, project ID and name, model version, …). Use it as a data source to show the app version. |
| **TranslateAmount** | `AmountUnit` (String) | String | Kept for 4.x and earlier. Reads a number given as text (`'1250'`, `'2,500'`) as Thai words by calling **NumberToThaiText**. Returns an empty string when the text is not a number. In new code, call **NumberToThaiText** or **NumberToThaiBahtText** directly. |
| **Redirect** | `location` (String), `HttpResponse` | – | Sets HTTP `302` with `Location: ../index.html` on a published REST/web service response. The `location` parameter is currently not used. |

### Rules (`Rules`)

All rules take one String and return Boolean.

| Rule | Validates |
|---|---|
| **IsThaiCitizenID** | Thai citizen ID: 13 digits with a valid check digit (dashes and spaces are ignored) |
| **IsDecimal** | a decimal number, e.g. `-12.50` |
| **IsEmailFormat** | an e-mail address |
| **IsHexColor** | a hex colour, `RGB` or `RRGGBB` |
| **IsMobile** | a Thai mobile number: 10 digits starting with `06`–`09` |
| **IsNumber** | digits `0-9` only |
| **IsString_EN** | `a-z`, `A-Z`, `0-9` only |
| **IsString_TH** | Thai characters `ก-๙` and `0-9` only |

## Known messages

- On the first Excel or legacy Office file, the runtime log shows `Log4j API could not find a logging provider` once. Apache POI logs through Log4j, and its log messages are discarded. It does not affect the result.

## Tests

`tests/tbncommon.test.mdl` holds 79 runtime tests (file-type checks with real files, Excel, dates, masking, Thai number text, rules, microflows); `tests/java/` holds plain-Java tests of the helpers. Run them on a local runtime with `mxcli test tests/ -p TBNCommon.mpr --local --db-type hsqldb`. The test app's home page (`MyFirstModule.Home`) runs every function live; see `SCREENSHOT/`.

## Release notes

### 5.0.0
Security release for Mendix 10.24+. All users should upgrade.

**Security fixes**
- `IsMatchMimeType` returned `true` when the content type could not be determined, so any file passed the check. It now returns `false`.
- `IsMatchFileType` returned `true` for unrecognised content (an empty type matched every allow list) and accepted any ZIP as DOCX/XLSX/PPTX. It now fails closed and checks the OOXML package structure.
- `MoveFileToLocalStorage` accepted any server path (path traversal, arbitrary file move). It is now restricted to `<app>/data/files` and UUID-named files; symbolic links are ignored.
- `MoveFileDocumentToLocalStorage` validates the UUID before using it in a path and writes atomically.
- `LoginUser` sets HttpOnly cookies, takes the session cookie name from the runtime configuration, refuses blocked or inactive users, ends the caller's anonymous session and logs each sign-in.
- `CountLineFileExcel` uses Apache POI 6.0.1 (fixes CVE-2019-12415 XXE and CVE-2025-31672) and closes the workbook and stream.
- Removed vulnerable or unmaintained libraries: POI 4.0.0, poi-scratchpad 3.8-beta3 (CVE-2012-0213, CVE-2022-26336), jmimemagic 0.1.0, oro 2.0.8 and commons-codec 1.11. joda-time is updated to 2.15.2.
- The file-type checks cap the bytes decompressed while inspecting ZIP files (zip-bomb protection).
- `ParseDateTimeWithLocale` no longer writes the input value to the log.

**New**
- Java actions `NumberToThaiText` and `NumberToThaiBahtText` (Thai baht text with satang, like Excel `BAHTTEXT`).

**Improvements**
- Thai number reading is now Java (`tbncommon.ThaiNumberText`). It replaces the `NumberString` microflow, which is removed. `TranslateAmount` keeps its signature and calls the new action.
- `LoginUser` explains how to sign in a user created in the same microflow when it cannot find the user.
- Java libraries are declared as managed dependencies of the module instead of jars in `userlib`.
- The date actions no longer use the `Locale(String, String)` constructor, which is deprecated from Java 19. Locales are unchanged and `th`/`TH` still formats Buddhist-era years.
- `HashFile` streams the file through the JDK's `DigestInputStream` and `HexFormat`; the output is unchanged.

**Licensing**
- Apache License 2.0, as on the Marketplace listing. The source now carries the Apache `LICENSE` text and a `NOTICE` file; the old GPL-3.0 file in the source repository is replaced.

**Behaviour changes**
- Requires Studio Pro 10.24.16 or later, Java 17 or later, and Community Commons 11.x.
- `IsMatchFileType` / `IsMatchMimeType` match whole entries (extension or MIME type) instead of substrings, and return `false` for unknown content (e.g. MP3 or RAR, which earlier versions let through). Check your allow lists.
- `MoveFileToLocalStorage` only accepts folders inside `<app>/data/files`.
- `TranslateAmount` fixes the results of 4.x and earlier that were wrong:
  - `0` returns ศูนย์ (was empty);
  - 14 digits or more are read correctly (14 digits gave wrong words, 15 or more gave empty);
  - commas are accepted (`2,500` gave สองหมื่นพันห้าร้อย);
  - decimals are read after จุด (`12.50` gave หนึ่งหมื่นสองพันร้อยห้าสิบ);
  - a negative number starts with ลบ (`-5` gave สิบห้า);
  - text that is not a number returns empty (`abc` gave ร้อยสิบ).

  Every other whole number gives the same words as 4.x.
- The internal microflow `NumberString` is removed. Call `NumberToThaiText` if you called it directly.
- `MaskEmail` uses the `mask` parameter (it always used `*` before) and no longer fails on values without `@`.

### 1.0.0.5
Previous release, for Mendix 9.24.
