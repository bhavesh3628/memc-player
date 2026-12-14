# MEMC Video Player — Plan

Android video player for Samsung S24 FE (Exynos 2400e, Xclipse GPU, 1080p 120Hz screen) that recreates Xiaomi-style MEMC: live frame interpolation while playing local files, plus subtitles and video profiles.

Terms explainer (3D): https://claude.ai/artifact/1xNhrJ4rRZh8rq1PaqndP3

## Goals

- Live frame interpolation (24/30fps → 60/120fps), no pre-processing, ~100ms start buffer only
- Works for 1080p and 4K local files
- Subtitles: embedded tracks, customizable styling, online search + download with auto-match
- Video profiles (look + MEMC strength), like Mi 11X "Style"

## Non-goals (v1)

- Streaming apps (Netflix/YouTube/Prime): DRM blocks frame access
- Full-resolution 4K interpolation or 4K60 export
- OCR of hardcoded (burned-in) subtitles
- Rare/legacy video codecs the hardware decoder can't handle (old DivX/Xvid etc.)

## Decision: ExoPlayer route (not mpv)

| | ExoPlayer + own Vulkan engine (chosen) | libmpv (SVPlayer's base) |
|---|---|---|
| Decoder → GPU | Zero-copy via AHardwareBuffer, works today | Copy-back on Android; zero-copy would have to be built into mpv/FFmpeg |
| Where MEMC lives | Our own Vulkan stage, fully tunable for Exynos | Fork of libplacebo's frame mixer |
| Formats | Hardware codecs (H.264, HEVC incl. 10-bit, VP9, AV1) + FFmpeg audio | Almost everything |
| Styled subtitles | Add libass | Built in |
| Effort | ~6–10 weeks v1 | ~4–6 months + ongoing fork upkeep |
| Licence | Apache 2.0 (Media3) + LGPL libs | GPL by default, LGPL build required to keep app code private |

Reason: smooth, efficient MEMC is the core of the app. mpv's extra format coverage only helps codecs that are software-decoded, where MEMC is slow on either engine. libass and the FFmpeg extension close most of the remaining gap. An FFmpeg video decoder can be added later if rare formats matter.

**Status: confirmed (14 Dec 2026).** The library research below (smoothmotion-android, libass-android) only strengthens it: both are Media3/ExoPlayer extensions.

## Tech stack

### App
| Area | Choice |
|---|---|
| Language | Kotlin (app), C++ via NDK (frame engine), JNI bridge |
| UI | Jetpack Compose + Material 3 |
| Architecture | Hilt (DI), Coroutines/Flow, Navigation Compose |
| Build | Gradle Kotlin DSL, version catalog, CMake for native, minSdk 31 |

### Playback
| Area | Choice |
|---|---|
| Player | Media3 ExoPlayer (demux MKV/MP4, audio, subtitle tracks, seeking, master clock) |
| Video decode | MediaCodec hardware decoder (via ExoPlayer) |
| Extra audio codecs | Media3 FFmpeg extension (AC3, E-AC3, DTS, TrueHD), **built from source** (see below) |
| Display | SurfaceView |

**FFmpeg extension (Dec 2026 finding):** Google does not publish it to Maven ([README](https://github.com/androidx/media/blob/1.11.1/libraries/decoder_ffmpeg/README.md)). The only prebuilt one, Jellyfin's `org.jellyfin.media3:media3-ffmpeg-decoder`, is GPLv3 and built for Media3 1.9.0, so it breaks both our licence goal and our Media3 version. We build it ourselves with Media3's `build_ffmpeg.sh` at the tag matching our Media3 version (1.11.1):
- Decoders: `ac3 eac3 dca truehd mlp` only. Without `--enable-gpl`, FFmpeg stays LGPL.
- FFmpeg branch: Media3 recommends `release/6.0`. Whether a newer branch builds with Media3's JNI wrapper is unverified.
- ABI: `arm64-v8a` only. A one-time build needs ~1–1.5 GB of temporary space; the output (a few MB) is kept and pinned to the Media3 version, with a script so it can be rebuilt.

### Frame engine
| Area | Choice |
|---|---|
| Frame handoff | ExoPlayer → ImageReader (AHardwareBuffer, GPU_SAMPLED_IMAGE) → Vulkan import (`VK_ANDROID_external_memory_android_hardware_buffer`) |
| Compute | Vulkan compute shaders, GLSL → SPIR-V via `glslc` |
| Frame pacing | Swappy (Android Frame Pacing) + `Surface.setFrameRate` for 60/120Hz |
| Thermals | ADPF: `PerformanceHintManager` + thermal status listener |

Correction (Dec 2026): Media3's effects pipeline is not strictly one-frame-in/one-frame-out. The `GlShaderProgram` contract lets a stage produce output frames on its own schedule ([source](https://github.com/androidx/media/blob/1.11.1/libraries/effect/src/main/java/androidx/media3/effect/GlShaderProgram.java)), and smoothmotion-android uses this to add frames during playback. But relying on it during playback is undocumented behaviour (smoothmotion's own docs say a Media3 update can break it), and the pipeline is OpenGL ES, not Vulkan. Default plan: we own the stage between decoder and display and keep ExoPlayer for everything else. Milestone 1b decides whether to build on smoothmotion instead.

### Subtitles
| Area | Choice |
|---|---|
| Embedded tracks (SRT, VTT, PGS, basic SSA) | Media3 text tracks |
| Full ASS/SSA styling | [libass-android](https://github.com/peerless2012/libass-android) `ass-media` (MIT, Media3 extension; used by Jellyfin Android TV) in v1. `0.6.0-rc01` (10 Dec 2026) targets Media3 1.11.1; last stable is `0.5.1`. Use an `OVERLAY_*` render mode only: the `EFFECTS_*` modes burn subtitles into the video frames, which MEMC would then warp |
| Online search/download | Own small client for the OpenSubtitles REST API (`https://api.opensubtitles.com/api/v1`), Retrofit + OkHttp + kotlinx.serialization. No maintained Kotlin/Android client exists: the only Android library ([open-subtitles-android](https://github.com/masterwok/open-subtitles-android)) targets the old API and was last updated in 2018. Scope: search (hash, title, language), download link, login token, quota handling |
| Exact match | OpenSubtitles movie hash, computed in Kotlin |

### Data
| Area | Choice |
|---|---|
| Watch history, resume position | Room |
| Settings, video profiles | DataStore; profiles stored as JSON data |
| Library | MediaStore + Storage Access Framework, `READ_MEDIA_VIDEO` |
| Thumbnails | Coil + video frame decoder |

### Testing and profiling
- JUnit, Compose UI tests
- Golden-image tests: fixed sample clips, generated frames compared against reference images
- Perfetto traces on the S24 FE for frame timing, drops and thermals

### v2
- RIFE via ncnn-Vulkan (Quality mode)
- HDR10+ (10-bit P010 through the engine)
- Audio-based subtitle auto-sync
- Optional FFmpeg video decoder for rare codecs

## Interpolation pipeline

1. Hardware-decode frame (any resolution, incl. 4K) into an AHardwareBuffer, imported into Vulkan without copying
2. Downscale to ~960×540 for motion estimation
3. Block-matching motion estimation (hierarchical, coarse → fine) in compute shaders, producing a motion-vector field
4. Vector cleanup: median filter, occlusion detection, fall back to blending where confidence is low
5. Warp + blend the two real frames at display resolution (1080p) to produce the in-between frame(s)
6. Present real + generated frames at the target rate via Swappy, with audio as the master clock

Rate mapping: 24fps → 120Hz (4 generated per real) or 60Hz (generated at true time positions, avoiding 3:2 judder). 30fps → 60/120Hz.

### Why 4K works
- Decode in hardware: near-zero cost
- Zero-copy handoff: no per-frame memory copies
- Motion estimated at 540p: ~16× less work than at 4K
- Output rendered at screen resolution (1080p): 4× less than 4K
- Net load ≈ a 1080p video

### Artifact protection
- Subtitle/overlay zones (bottom band, static high-contrast text) detected and kept static, no warping
- Scene-cut detection: skip interpolation on hard cuts
- Low-confidence motion: blend instead of warp

### Prior art: smoothmotion-android (evaluate in milestone 1b)

[smoothmotion-android](https://github.com/Ivorisnoob/smoothmotion-android) (Apache-2.0) is a Media3/ExoPlayer library for live interpolation: 24/25/30 fps → 60/90/120, GPU block matching (OpenGL ES 3.2), display-rate timing, thermal/battery back-off and a status API. Tested with Media3 1.11.0. That covers roughly steps 1–6 above.

| For | Against |
|---|---|
| Already solves capture, motion, warp, pacing and heat control | Very new: 12 stars, 3 commits, all on 1 Oct 2026; the actively updated copy lives in the author's GPL-3.0 app [Koda](https://github.com/Ivorisnoob/Koda) |
| Plugs into ExoPlayer, our chosen player | Relies on undocumented Media3 behaviour; a Media3 update can break it |
| Apache-2.0 licence | OpenGL ES, not Vulkan; above ~2.2 MP output per frame it steps down to 90/60 fps |
| | Algorithm is a port of [open-svpflow](https://github.com/Z1xus/open-svpflow), **reverse engineered** from SVP's paid SVPFlow: legal grey area |
| | No security review history (no advisories exist because nobody has looked) |

Decision rule for 1b: if quality, heat and 4K behaviour pass on the S24 FE, fork it and own the code (no live dependency), and get the reverse-engineering question answered before any public release. Otherwise keep the Vulkan engine (milestones 2–4) and use smoothmotion only as a reference for timing and thermal logic.

## Subtitles

**v1**
- Embedded tracks in MKV/MP4: track picker
- Styling: font, size, colour, outline, shadow, background box, vertical position
- Full ASS/SSA rendering (fonts, positioning, karaoke effects) via libass-android in overlay mode
- Timing offset control (+/- ms)
- External file load (.srt/.ass/.vtt)
- Online search: OpenSubtitles movie hash (exact release match), then title/filename search; language filter; download and auto-attach
- Rendered as an overlay above the interpolated video, never interpolated themselves
- Burned-in subtitles: protected from warping only

**v2**
- Audio-based auto-sync
- OCR of burned-in subtitles to restyle/hide them

## Video profiles

Each profile = colour settings + MEMC settings, applied in the same GPU pass.

| Profile | Look | MEMC |
|---|---|---|
| Natural | neutral | Low |
| Vivid | +saturation, +contrast | High |
| Cinema | warm, softer contrast | Low |
| Smooth | neutral | High |
| Off | neutral | Off |

Adjustable: brightness, contrast, saturation, warmth, sharpness, MEMC strength (Off/Low/High). Profiles are JSON data; users can create their own.

## Modes

- **Fast** (default): GPU block-matching, live up to 4K source
- **Quality** (v2): RIFE, live at ≤720p only
- **Off**: plain playback

## Milestones

1. Player shell: Compose app, file browser (MediaStore/SAF), ExoPlayer playback to SurfaceView, 120Hz display mode, FFmpeg audio extension (built from source, audio decoders only)
   - **1b. MEMC spike** (1–2 days): run smoothmotion-android's sample app on the S24 FE with 1080p and 4K clips at 24/30 fps. Check artifacts on pans and edges, dropped frames, heat over 30–60 min, and whether 120 Hz holds. Decide: fork it, or build our own Vulkan engine (milestones 2–4)
2. GPU pipeline: decoder → AHardwareBuffer → Vulkan import, passthrough render, Swappy pacing at 60/120Hz
3. Motion estimation + warp at 1080p, scene-cut and low-confidence fallbacks
4. 4K path: downscaled motion estimation, display-res output
5. Subtitle overlay, styling, embedded tracks, offset, libass-android (overlay mode) for ASS/SSA
6. OpenSubtitles search/download with hash match (own Retrofit client)
7. Video profiles + settings persistence (DataStore, Room history)
8. Tuning: ADPF thermals, battery, artifact protection, golden-image tests, Perfetto profiling on device
9. v2: RIFE mode, audio auto-sync, HDR10+, burned-in subtitle OCR

## Risks

- Thermal throttling on long movies: keep GPU load low, ADPF-driven adaptive quality (drop to blend mode when hot)
- Artifacts on fast motion/edges: occlusion handling and fallbacks
- A/V sync with generated frames: audio as master clock; drop generated frames before real ones
- Vulkan import of decoder buffers varies by vendor: verify formats/usage flags on Exynos early (milestone 2)
- OpenSubtitles API limits: cache downloads, let the user add their own API key. Never hardcode a key in the app (anyone can extract it from the APK) and never log keys or login tokens
- FFmpeg security: it parses untrusted files, and new CVEs appear regularly. Keep the decoder list minimal and rebuild when the FFmpeg branch gets security fixes
- FFmpeg extension build: must be redone for every Media3 upgrade (the JNI wrapper is version-matched). Keep the build scripted
- smoothmotion-android (if adopted in 1b): young single-author code, undocumented Media3 behaviour, reverse-engineered algorithm. Fork and own it, pin Media3, and cover it with golden-image tests
- libass-android: 0.6.x is a release candidate. Pin the version that matches Media3 and check the licences of its bundled native libraries (FreeType, HarfBuzz, FriBidi) before release (unverified so far)

## Effort (rough)

- Milestones 1–4 (core MEMC): 3–5 weeks, plus 1–2 days for the 1b spike. If 1b adopts smoothmotion, milestones 2–4 shrink to integration and tuning (new estimate after the spike)
- Milestones 5–7 (subtitles + profiles): 2–3 weeks
- Milestone 8 (tuning): 1–2 weeks
