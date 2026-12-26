# v0.6 initial security review
- No new permissions, TLS bypass, startup network calls, DB schema changes, secrets, signing parameters, CI costs or production releases. The repository is public; no credentials written to it.
- Selected images are locally decoded with bounded dimensions; QR text is never auto-opened or sent to Open Food Facts. Product lookup retains explicit prior consent and GTIN validation. Image result is not implicitly stored.
- OCR retains explicit opt-in pinned byte/SHA-256 model download and atomic installation from v0.5.1; no new download endpoints. Cancellation and memory cleanup are explicit in new panel. Full resume/space/version manager not completed.
- Original encrypted `madar.db` and separate `madar-room.db` unchanged; migration on physical Android untested. SQLCipher native compatibility, native page-size, data-at-rest and key recovery remain production blockers.
- Root LICENSE/NOTICE hashes reviewed on 12 shallow source trees; Git connectivity only, not full security auditing. Transitive SBOM/CVE scan, Play SDK privacy review, web API policies, content license and device acceptance not completed. Retain `config/recovery-readiness.json` all false.
