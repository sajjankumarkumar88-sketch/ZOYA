# ZOYA Android Voice Assistant — Starter Project

This is a starter Android Studio project for a personal voice assistant named **ZOYA**.

## Included
- Voice input using Android speech recognition
- Spoken replies using Android Text-to-Speech
- Basic commands: open supported apps, YouTube search/play intent, Google/Chrome web search, camera, phone dialer, email compose, SMS compose
- Android share/intent handoff for actions that require user confirmation
- Simple conversational fallback response
- Accessibility service declaration stub (not enabled; add only after understanding Android accessibility rules)

## Important limits
This is **not a finished Jarvis/Gemini-level assistant** and does not get unrestricted control of the phone.
- Android does not let ordinary apps secretly unlock the screen, power the phone on, or turn it off remotely. Screen lock/security must remain under Android's control.
- Calls, SMS, email sending, social comments, and other sensitive actions should open the relevant app for you to review and confirm.
- Reading notifications/messages requires explicit notification access and privacy-sensitive permissions; this starter does not silently read them.
- AI web answers require connecting an AI API/backend and providing your own API key securely. Do not hardcode a secret key into a public GitHub repo.
- Always review any text before posting or sending.

## Build
1. Open this folder in Android Studio.
2. Let Gradle sync.
3. Build > Build APK(s).
4. Install the debug APK on your own Android phone.

## GitHub cloud build
The `.github/workflows/android.yml` workflow can build a debug APK with GitHub Actions.
Upload the **contents** of this project folder to your repository (not the ZIP itself), including the hidden `.github/workflows` folder.
Then open Actions and run the workflow. Download the `zoya-debug-apk` artifact ZIP and extract the APK.

## Commands to try
- "Open YouTube"
- "Search YouTube for Punjabi songs"
- "Search Google for weather tomorrow"
- "Open camera"
- "Call 9876543210" (opens dialer; you confirm)
- "Write email to ..."
- "Send message to ..." (opens SMS app; you confirm)
