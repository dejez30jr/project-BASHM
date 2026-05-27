# CharacterAI Lite Wrapper — Manual Translate Feature Spec

## Overview

Feature:
Manual translation for Character.AI chat messages inside Android WebView.

Translation is triggered only when the user interacts with a message bubble.

Purpose:
- Lightweight
- Minimal API usage
- Better UX
- No realtime processing overhead
- Preserve app performance

---

# Translation Flow

```text id="9m6l5a"
User long presses chat bubble
    ↓
Injected JavaScript detects message element
    ↓
Message text extracted
    ↓
Text sent to Android bridge
    ↓
Android sends translation request
    ↓
Translated result returned
    ↓
Bottom sheet popup displayed