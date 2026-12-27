# v0.6 initial security review
- No new permissions, TLS bypass, startup network calls, DB schema changes, secrets, signing parameters, CI costs or production releases. The repository is public; no credentials written to it.
- Selected images are locally decoded with bounded dimensions; QR text is never auto-opened or sent to Open Food Facts. Product lookup retains explicit prior consent and GTIN validation. Image result is not implicitly stored.
- OCR retains explicit opt-in pinned byte/SHA-256 model download and atomic installation from v0.5.1; no new download endpoints. Cancellation and memory cleanup are explicit in new panel. Full resume/space/version manager not completed.
- Original encrypted `madar.db` and separate `madar-room.db` unchanged; migration on physical Android untested. SQLCipher native compatibility, native page-size, data-at-rest and key recovery remain production blockers.
- Root LICENSE/NOTICE hashes reviewed on 12 shallow source trees; Git connectivity only, not full security auditing. Transitive SBOM/CVE scan, Play SDK privacy review, web API policies, content license and device acceptance not completed. Retain `config/recovery-readiness.json` all false.

## Follow-up direct dependency query
OSV `https://api.osv.dev/v1/querybatch` returned HTTP 200 for 19 explicit versioned Maven declarations. The 19 responses contained no vulnerability IDs. Scope and exact query list: reference/v06-direct-osv.json. This does not establish that components are secure; transitive resolution, native libraries, unversioned BOM-resolved modules, privacy and CVE coverage remain open.

Latest build: debug v2 signature and package/ABI/size verified; all four recovery gates remain false. Native strip warnings (NDK strip absent), compatibility/page alignment, encrypted migration, full content and privacy review remain open. No APK or signing key exported.

### Latest resolved dependency screening
Generated CycloneDX 1.6-compatible debug runtime graph (162 components, 161 external Maven coordinates; local :core is the remaining component). No unresolved dependencies in that graph. Queried all 161 Maven coordinates including transitive runtime modules against OSV; HTTP 200 and no returned vulnerability IDs. Exact inventories in reference/v06-debug-runtime-bom.cdx.json and reference/v06-runtime-osv.json. This excludes native subdependencies and plugin/compiler/test graphs and is not full artifact/license/CVE or security certification.

### Advanced round safeguards
CSV import is bounded to 2 MB/1000 rows, strict UTF-8/header/record canonicalization and duplicate rejection; spreadsheet formula-leading strings escaped on export. Export is explicitly unencrypted and requires confirmation via the system document picker. Import preview contains count; existing IDs are never replaced; shared insertMissing is transactional and uses existing Keystore AES-GCM encryption, no schema changes. Recurrence only produces bounded all-day dates and deterministic IDs, no alarms or new permission. Grocy JSON bounded to 2 MB/1000 entries, read-only and in memory, never sends data or credentials.
Six newly introduced Maven coordinates queried via OSV (reference/v06-advanced-osv.json): no IDs returned. This is not a full resolved runtime rescan or device security certification. Existing security/recovery gates unchanged.
Follow-up full resolved debug Maven runtime scan: 167 external coordinates queried and no IDs returned. SBOM updated to 168 components. No Android or native security assurance implied.
