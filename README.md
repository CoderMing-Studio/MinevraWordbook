<div align="center">
  <h1>Minevra Wordbook</h1>
  <p><strong>A fast, native, offline-first English vocabulary notebook for Android.</strong></p>

  <p>
    <a href="https://github.com/CoderMing-Studio/MinevraWordbook/releases/latest">
      <img src="https://img.shields.io/github/v/release/CoderMing-Studio/MinevraWordbook?style=flat-square&color=1D1C1A" alt="Latest Release" />
    </a>
    <a href="https://github.com/CoderMing-Studio/MinevraWordbook/blob/main/LICENSE">
      <img src="https://img.shields.io/github/license/CoderMing-Studio/MinevraWordbook?style=flat-square&color=5B5850" alt="License" />
    </a>
    <img src="https://img.shields.io/badge/Platform-Android%208.0%2B-1D1C1A?style=flat-square" alt="Android 8.0+" />
    <img src="https://img.shields.io/badge/Built%20With-Kotlin%20%26%20Jetpack%20Compose-5B5850?style=flat-square" alt="Kotlin & Jetpack Compose" />
  </p>
</div>

---

## Overview

**Minevra Wordbook** is a free, ad-free, open-source Android application crafted by [CoderMing](https://www.coderming.com/) for English learners who want a calm, distraction-free, and deeply structured personal vocabulary notebook.

Unlike bloated flashcard apps, Minevra Wordbook focuses on **fast capture, rich word families, Markdown portability, and offline reliability**.

---

## Features

- **Offline-First 370,000+ Word Engine** — Instant offline autocomplete and automatic word-form detection (*noun, verb, adjective, adverb*), plus built-in **Phrasal Verbs** and **Irregular Verbs (V1–V2–V3)**.
- **Rich Entry Structure** — Store **multiple meanings**, **multi-form variants** (e.g., `satisfied, satisfying`), **prepositions**, **example sentences**, **synonyms**, **antonyms**, and **multi-tag categories**.
- **One-Tap Online Auto-Fill & Web Search** — Pull definitions, examples, synonyms, and antonyms online when adding a word, or open a quick web search directly from the preview sheet.
- **Categorized Vocabulary Lists** — Browse curated `.txt` word lists from GitHub via the minimal 2-dot page switcher, multi-select words, and import them with online data or manual edits.
- **Smart Import Center** — Import/export `.md` (Obsidian-compatible) and `.json` backups with pre-import preview, recent upload history, and selective merging when existing words arrive with new example sentences.
- **Bulk Text Extractor & Share Integration** — Paste or share any article/paragraph from another app to extract unknown English words in seconds.
- **Customizable Home Screen Widgets** — *Word of the Day* (with instant refresh & hide-meaning quiz mode) and *Wordbook Stats* widgets in warm Light and Dark monochrome themes.
- **Built-in AI Study Prompts & Offline TTS** — Pronounce words/examples offline or send single/batch study prompts directly to your installed AI apps.
- **Auto-Update Checker & Changelog** — Automatically detects new GitHub Releases and shows what's new after every update.

---

## Installation

### GitHub Releases (Recommended)
1. Go to the [Latest Release](https://github.com/CoderMing-Studio/MinevraWordbook/releases/latest) page.
2. Download `Minevra-Wordbook-vX.Y.Z.apk`.
3. Install the APK on your Android device (Android 8.0+).

### F-Droid / IzzyOnDroid
Minevra Wordbook is 100% Free and Open-Source Software (FOSS) with zero trackers, zero ads, and reproducible signed builds. Fastlane metadata is included in `fastlane/metadata/android/` for F-Droid and IzzyOnDroid compatibility.

---

## Building from Source

```bash
git clone https://github.com/CoderMing-Studio/MinevraWordbook.git
cd MinevraWordbook
gradle assembleDebug
```

For signed release builds, provide `key.properties` in the project root (or configure `KEYSTORE_BASE64`, `KEYSTORE_PASSWORD`, `KEY_ALIAS`, and `KEY_PASSWORD` in GitHub Actions Secrets).

---

## Contributing & Support

- **Report a bug or request a feature:** [GitHub Issues](https://github.com/CoderMing-Studio/MinevraWordbook/issues)
- **Website:** [https://www.coderming.com/](https://www.coderming.com/)
- If you find Minevra Wordbook helpful, consider giving the repository a **Star**!

---

## License

This project is licensed under the **MIT License** — see the [LICENSE](LICENSE) file for details.
