# SM-S926B (Galaxy S24+ / e2s) 98260 target profile

Status: **root verified, temporary (cleared on reboot)** and **module-reloading
safe soft reboot verified** on Android 17 / One UI 9. The profile constants are
specific to firmware `S926BXXSJEZK1`; do not reuse them for another model,
build, or region without re-deriving them.

Payload refresh (2026-12-30): `libksud.so` / embedded LKM rebuilt from
KernelSU-Next `test` branch `02044c15` (`33786`, UAPI `7`, Samsung
KDP/RKP/DEFEX + `CONFIG_KSU_SAMSUNG_NO_PATCH_TEXT=y`) with the Root-My-Galaxy
hardware compat patch applied (Qualcomm model fallback + late-load `avc_spoof`
arm). Static checks pass (257/257 undefined imports present in the S926B
`vmlinux.elf`, `__versions` empty, official manager cert hash `79e590…` matches).
Device run (2026-12-30): auto-root after reboot succeeded on the S926B Android
17 unit with this payload — KernelSU-Next Manager shows **Working / LKM
(GKI2) / Jailbreak mode**, kernel **v3.4.2 (33786-7)** with manager
**v3.4.2-423-g58093009 (33778-7)**, `su -c id` returns `uid=0(root)`
`u:r:ksu:s0`, `kernelsu 557056 1 - Live` in `/proc/modules`. dmesg shows
Samsung KDP/DEFEX compatibility, `live patching disabled on Samsung EL2`,
late-load RKP syscall fallback, and the late-load `avc_spoof` arm.

## Device and firmware (read from the device on 2026-12-21)

| Field | Value |
|---|---|
| Model / codename | Samsung `SM-S926B` / `e2s` (Galaxy S24+, Exynos 2400) |
| Product / board | `e2sxins` / `s5e9945` |
| Region | India (`ro.csc.country_code=India`, `ro.csc.countryiso_code=IN`) |
| Android / One UI | Android 17 / One UI 9 (`ro.build.version.oneui=90000`), SDK 37 |
| Build | `CP2A.260605.016.S926BXXSJEZK1` (`S926BXXSJEZK1` bootloader) |
| Fingerprint | `samsung/e2sxins/e2s:17/CP2A.260605.016/S926BXXSJEZK1:user/release-keys` |
| Kernel | `6.1.162-android14-11` (`#1 SMP PREEMPT Tue Nov 10 02:05:06 UTC 2026`, built 2026-11-10) |
| Security patch | `2026-11-05` |
| ABI / page size | `arm64-v8a` / 4 KB |

The offsets are derived from the `S926BXXSJEZK1` kernel image (symtab, disasm,
and BTF). Region/build scope is fail-closed: this session verified only this
India `S926BXXSJEZK1` unit.

## Target constants

Authoritative compiled copy: `app/src/main/cpp/offsets.h` (the SM-S926B
constants were added on this branch by commit `8d885eb`). This folder's
`offsets.h` is an archival copy of that file; keep both in sync.

Key values for `S926BXXSJEZK1`:

- `STATIC_TIMER_SITE 0xffffffc008194ffc`, `TIMER_SITE_LOW21 0x194ffc`
  (`do_timer_create+0xa4`)
- `CRED_SITE_STATIC 0xffffffc0080e5e8c` (`prepare_creds+0x1c`)
- `UMH_EXEC_WORK_STATIC 0xffffffc0080d45a0`
- `WQ_DFL_PWQ_OFF 0xb0` (BTF: Samsung `workqueue_struct` with `wq_dev`)
- `TASK_SITE_STATIC 0xffffffc0080acb7c`, `CRED_ALLOC 0xc0`,
  `CRED_REQ 0xb0`, `TASK_ALLOC_BYTES 0x12c0`, `OFF_TASK_CRED 0x838`
- `SELINUX_STATE_STATIC 0xffffffc00a5ea4a8` (zap at `-7` so `initialized` stays
  intact), `PANIC_ON_WARN_STATIC 0xffffffc00a2eac00`
- `ANON_PIPE_BUF_OPS_STATIC 0xffffffc00921eb10`, `KERNEL_VA_BASE
  0xffffffc008000000`, `LINEAR_MAP_BASE 0xffffff7f80000000`,
  `VMEMMAP_BASE 0xfffffffe00000000`, `KERNEL_PHYS_LOAD 0x80000000`

The unchanged `TASK_SITE_STATIC`, `selinux_state`, `panic_on_warn`,
`system_unbound_wq`, `creds_fast_hash`, `root_user`, `init_*`,
`anon_pipe_buf_ops`, and cred/task/pipe/k_itimer layouts were re-verified for
this build.

## Root stack and dependencies

- Build: Gradle 8.13 wrapper, AGP 8.7.0, Kotlin 2.0.21, JDK 17 bytecode (local
  validation used JDK 21), Android SDK platform 34, NDK `27.2.12479018`.
- App: `com.roottimer.app` (SamTimer fork), version `1.2` (`versionCode 3`).
  Built with `gradle assembleDebug`; APK at
  `app/build/outputs/apk/debug/app-debug.apk`.
- Shizuku: running via wireless debugging; SamTimer has Shizuku permission.
  `RootService` runs as shell uid 2000 (`com.roottimer.app:roottimer`,
  `u:r:shell:s0`).
- KernelSU-Next manager: `com.rifsxd.ksunext`, a UAPI 7 build — latest
  `dev`/CI manager APK `v3.4.2-423-g58093009` (`versionCode 33778`).
- Late-load daemon: prebuilt `app/src/main/jniLibs/arm64-v8a/libksud.so`
  (`ksud v3.4.2-431-g02044c15 (33786-7, uapi: 7)`, 4,419,024 B, SHA-256
  `eb9fc62c…`), built from KernelSU-Next `test` branch `02044c15` plus the
  Root-My-Galaxy test-line compat patch and embedding
  `android14-6.1_kernelsu.ko` (`33786`, Samsung KDP/RKP/DEFEX +
  `NO_PATCH_TEXT`, 667,120 B, SHA-256 `495f250d…`, `__versions` size 0). Staged
  by the app to `/data/local/tmp/samtimer/ksud` and
  `/data/local/tmp/.ksud-stage`.
- Exploit: `libtimer.so umhpipe` (CVE-2026-98260 timer UAF) -> forged uid-0
  context -> `/system/bin/logcat` bind-mounted to ksud in a private mount
  namespace -> `ksud late-load --allow-shell --package-name com.rifsxd.ksunext`
  -> `KSU_LOADED`.
- Root is temporary: `ksud`'s kernel module sets SELinux back to enforcing;
  `kernelsu` stays loaded until reboot and every hard reboot restores stock.
- Installed Zygisk modules used for validation:
  - Zygisk Next `1.5.3 (880-22a1bf5-release)`, id `zygisksu`
  - HMA-OSS Zygisk `future-dc0a642b`, id `hma_oss_zygisk` (requires Zygisk)
  - Vector `v2.2 (3120-5005798eb+fedora)`, id `zygisk_vector` (requires Zygisk)

`--allow-shell` is required so the shell-domain app UserService (and adb shell)
can run `/data/local/tmp/samtimer/ksud debug su` for root actions. `su` is not
present at `/system/bin/su` on this setup.

## Issues found and fixes

### 1. Soft reboot via the stock paths crashed or did nothing

- **Unsuccessful:** the original stage test ran `svc power reboot userspace` /
  `setprop sys.powerctl reboot,userspace`. Android 17 rejects it; dmesg shows
  `Unable to set property 'sys.powerctl' ...: Userspace reboot is deprecated.`
- **Confirmed root cause of the 10:33 crash:** the KernelSU-Next manager's
  **Soft reboot** button runs ksud's emulated soft reboot: it resets
  `sys.boot_completed=0`, clears only `crashrecovery.rescue_boot_count`, runs
  `stop`, then `start`. On this Samsung build CrashRecovery counts each
  `system_server` start; four seconds after the new `system_server` came up
  `crashrecovery.attempting_reboot=true` fired and RescueParty issued
  `WARM_REBOOT`. Captured in `/data/local/tmp/srb.dmesg` (also copied into
  `/data/local/tmp/diag` dropouts from the earlier run). This was not caused by
  the late-loaded module itself.
- **Fix / verified sequence:** clear **both** counter names
  (`crashrecovery.rescue_boot_count` and `sys.rescue_boot_count`), re-run the
  module stages, then `setprop ctl.restart zygote`. This avoids RescueParty and
  keeps the kernel/module live. The manager's own button remains unsafe because
  it uses its embedded ksud and cannot be patched from this repo.

### 2. Stage probe never ran and a detached watcher lost permissions

- **Confirmed:** `ksu_stage.sh` stops making progress after `ksud late-load`
  (the log ends at `bind mount active, exec via logcat path`, `cleanup.ok`
  stays `pending`). A test block placed after late-load therefore never ran.
  Forensics dumping was moved before late-load so `SYSTEM_RESTART` /
  `SYSTEM_LAST_KMSG` files are copied while the forged root is alive.
- **Unsuccessful:** launching a detached `setsid` watcher from the stage shell
  also failed. ksud restores SELinux enforcing right after module load; the
  watcher stayed in `u:r:toolbox:s0` and was denied `/proc/modules` reads and
  root-only operations (`avc: denied { read } ... name="modules"
  scontext=u:r:toolbox:s0 tcontext=u:object_r:proc_modules:s0`).
- **Fix:** the stage places a one-shot hook at
  `/data/adb/late-load.d/samtimer-softboot.sh` (only when the opt-in marker
  `/data/local/tmp/samtimer/softreboot_test` exists). ksud itself executes it
  after module load in `u:r:ksu:s0` (verified in
  `/data/local/tmp/diag/softreboot_test.log`); it deletes itself, clears the
  counters, waits 8 s, re-runs module stages, and restarts zygote.

### 3. Bare zygote restart kept root but left Zygisk modules unloaded

- **Confirmed:** clearing the counters and running only
  `setprop ctl.restart zygote` kept `kernelsu` live and avoided RescueParty,
  but Zygisk Next showed `User requested to exit!` / `inject_state` missing.
  `.abort_msg` is stale output written when the manager's
  `emulated-soft-reboot.sh` ran `zygiskd exit`. The real cause is that
  KernelSU's late-load skips `post-fs-data` (`KernelSU: post-fs-data skipped
  (late load)`), so Zygisk Next's `post-fs-data.sh` (which starts
  `zygiskd daemon`) never ran.
- **Fix / verified:** run `/data/local/tmp/samtimer/ksud post-fs-data`, then
  `services`, then `boot-completed`, then `setprop ctl.restart zygote` (after
  clearing both rescue counters). `znctl status` then reports `inject_state:1`,
  `modules64:2,zygisk_vector,hma_oss_zygisk`, `modules_with_issue:0`, with the
  new zygote PID and a fresh `zn-nsdaemon-zygote`.

### 4. App UI toggle and helper

- New switch **Soft reboot (load modules)** in `RootScreen.kt` (below Safe boot,
  enabled only while rooted and idle).
- `IRootService.aidl` adds `runSoftRestart(IRootCallback)`; `RootService.kt`
  writes the helper `/data/local/tmp/samtimer/soft_restart.sh` and feeds it to
  `/data/local/tmp/samtimer/ksud debug su`; UserService version was bumped
  `2 -> 3` in `MainActivity.kt` and `AutoRootWorker.kt` so an old service
  process cannot serve the new AIDL.
- The helper content is the verified sequence from issue 3.
- Manual adb command (works while rooted):
  `adb shell "echo 'sh /data/local/tmp/samtimer/soft_restart.sh' | /data/local/tmp/samtimer/ksud debug su"`.

### 5. Windows NDK build fix

`app/build.gradle.kts` now detects the host (`windows-x86_64` /
`darwin-x86_64` / `linux-x86_64`), uses `clang.exe` on Windows, and passes
`--target=aarch64-linux-android34` to clang. Previously the task hard-coded the
Linux `aarch64-linux-android34-clang` path and could not build on Windows.

### 6. SU compatibility (`su_compat`) disabled: apps could not access root

- **Symptom:** KernelSU-Next showed `SUCOMPAT DISABLED` and apps granted `ROOT`
  in Superuser still failed to obtain root. There is no `/system/bin/su` file on
  this setup.
- **Cause:** KernelSU-Next's `su_compat` feature was **supported but disabled**
  (`ksud feature get su_compat` -> `Value: 0`). This feature intercepts an
  app's `/system/bin/su` call and redirects it to ksud; with it off only the
  KernelSU-native root path (`/data/local/tmp/samtimer/ksud debug su`) worked.
  The saved feature state/config had it turned off.
- **Fix (verified):**
  `/data/local/tmp/samtimer/ksud feature set su_compat 1` followed by
  `/data/local/tmp/samtimer/ksud feature save` (the manager's
  **Settings -> SU compatibility** toggle does the same and saves the config).
  `feature get su_compat` then reports `Value: 1, Status: enabled`, and
  `su -c id` from shell returns `uid=0(root) ... context=u:r:ksu:s0`. The value
  is persisted in `/data/adb/ksu/.feature_config`; on a fresh re-root verify it
  is still enabled, as the manager's setting is the source of truth for an
  interactive manager session.

## Verification record (2026-12-21)

### Verified

- Local clean build: `gradle clean assembleDebug --offline` succeeded with
  `BUILD SUCCESSFUL` (39 tasks); APK produced. Only the expected "Unable to
  strip ... libtimer.so/libksud.so/..." packaging note.
- Exploit runs reached `KSU_LOADED`; `/proc/modules` contains
  `kernelsu 512000 ... Live`; `sys.boot_completed=1`.
- Manual safe restart (11:04 IST): uptime `759.88 -> 825.87 s`, same kernel
  boot ID `6ffa5b27-06cc-4f56-9bee-969a8d6cea3c`, new zygote64/system_server
  PIDs, kernelsu live, no RescueParty; `znctl status` shows 2 injected modules
  and 0 with issues.
- App switch test (11:14 IST): tapping **Soft reboot (load modules)** made adb
  drop during the framework restart; device returned with the same boot ID
  `6ffa5b27-...`, uptime `1344.54 -> 1408.87 s`, new `zygote64` PID `25630` and
  `zn-nsdaemon-zygote` PID `25841`, `inject_state:1`,
  `modules64:2,zygisk_vector,hma_oss_zygisk`, `modules_with_issue:0`, and the
  switch reset to unchecked after the app relaunched.
- SU compatibility fix (11:28 IST): `su_compat` was enabled and saved; `su -c
  id` from shell returned `uid=0(root) ... u:r:ksu:s0` and the manager badge no
  longer reflects disabled after refreshing.
- Earlier manual safe restart (10:41 IST) likewise preserved the kernel boot
  ID and uptime across the zygote restart, confirming that `ctl.restart zygote`
  with both counters cleared does not trip RescueParty.
- Root dmesg/logcat checks showed no `RescueParty` or
  `crashrecovery.attempting_reboot=true` during the verified safe restarts.
- Device-side helper script `/data/local/tmp/samtimer/soft_restart.sh` matches
  the app's generated script; `/data/adb/late-load.d` is removed after tests and
  the opt-in marker was removed after validation.

### Unsuccessful attempts (kept for reference, do not repeat)

- `svc power reboot userspace` / `sys.powerctl reboot,userspace` — deprecated
  and rejected on Android 17.
- KernelSU-Next manager Soft reboot button — triggers RescueParty warm reboot.
- Post-late-load test block in `ksu_stage.sh` — never reached.
- Detached stage watcher in `u:r:toolbox:s0` — loses access after ksud enforces
  SELinux.
- Bare `ctl.restart zygote` — keeps root but does not load Zygisk modules.
- Direct `/data/local/tmp/samtimer/ksud late-load` without
  `/data/local/tmp/.ksud-stage` — fails with `Failed to stage ksud ... rename
  /data/local/tmp/.ksud-stage to /data/adb/ksud`.

### Assumptions / unverified

- The updated opt-in `late-load.d` hook in `timer.c` (with the three module
  stages added) has **not** been re-run end-to-end after the final edit. The
  same five-step sequence was verified live through `/data/local/tmp` helper
  execution and through the app's UI toggle.
- Exact CrashRecovery threshold/algorithm was inferred from dmesg and the
  AOSP CrashRecovery/Vector deliberate-restart implementation notes; only the
  empirical rule "clear both counters before a deliberate restart" is verified
  here.
- No soak test of many repeated soft reboots; several restarts were performed
  without rescue on this boot (counters re-read as 1 after boot; no rescue
  observed). One stale `zn-nsdaemon-zygote` process from an earlier restart was
  observed alongside the new one; module injection still reported healthy.
  Not investigated further.
- No test on other modules or other Zygisk modules that may have their own
  stage requirements.
- Kernel panic traces for failed exploit attempts are unavailable: `/sys/fs/pstore`
  had no entries and Samsung's `SYSTEM_LAST_KMSG`/`SYSTEM_RESTART` dropbox
  files are post-boot snapshots, not the crashing boot's log. The exploit
  remains probabilistic and a failed attempt can leave the phone unstable until
  hard reboot.
- CI workflow (`.github/workflows/ci.yml`, JDK 17 + NDK 27.2.12479018 on
  Ubuntu) was not run from here; the equivalents were validated locally with
  JDK 21 and the same NDK.

## Remaining limitations and workarounds

- **Temporary root only:** hard reboot removes `kernelsu` and all loaded
  Zygisk modules. Run **Root now**, then tap **Soft reboot (load modules)**
  (or run the helper via adb) once per boot if Zygisk modules are needed.
- **Never use the KernelSU-Next manager's Soft reboot button** on this build;
  its stop/start emulation trips RescueParty. Use the app switch or helper
  command instead.
- **Module stage order matters:** `post-fs-data` must run before zygote restart
  for Zygisk Next (it starts `zygiskd daemon`), followed by `services` and
  `boot-completed`. A bare zygote restart leaves all Zygisk modules unloaded
  with `User requested to exit!` in the manager.
- **App root access needs `su_compat` enabled:** keep Settings -> SU
  compatibility on (or run `ksud feature set su_compat 1` + `ksud feature
  save`) so authorized apps can use `su`; the manager's saved feature config
  is `/data/adb/ksu/.feature_config`.
- **`--allow-shell` trade-off:** while the module is live, adb-authorized shell
  uid 2000 can obtain root with `/data/local/tmp/samtimer/ksud debug su`; keep
  the device physically trusted or hard-reboot when done.
- **Samsung key/attestation state:** nothing here changes bootloader/warranty
  bits; root is in-memory and disappears on reboot.
