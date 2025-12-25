# TraceToy - Perfetto Test App

A minimal Android Compose app designed to generate Perfetto traces for testing the perfetto-agent analyzer.

## Features

The app includes several features designed to create interesting trace data:

1. **Startup Initialization** - Simulates app startup work with `StartupInit` trace marker
2. **UI Stall Button** - Intentionally blocks UI thread for 200ms with `UI#stall_button_click` marker
3. **Background Load Toggle** - Optional background processing with `BG#churn` markers
4. **Scrollable List** - Generates frame rendering events for frame analysis

## Building

### Prerequisites

- Android Studio (latest version)
- Android SDK (API 24+)
- Gradle wrapper (will be auto-downloaded by Android Studio)

### Build Steps

1. Open this project in Android Studio
2. Sync Gradle files
3. Build and run on a connected device or emulator

Alternatively, from command line:

```bash
./gradlew assembleDebug
./gradlew installDebug
```

## Recording a Trace

1. Build and install the app
2. Use Android Studio's Profiler or command-line tools to record a system trace
3. Perform the following actions while recording:
   - Cold start the app (observe `StartupInit` marker)
   - Tap the "UI Stall" button (observe `UI#stall_button_click` marker)
   - Toggle background load on
   - Scroll the list
   - Toggle background load off
4. Stop recording
5. Save the trace file

## Trace Markers

The app uses Android's `Trace` API to add custom markers:

- `StartupInit` - Startup initialization work
- `UI#stall_button_click` - UI thread stall event
- `BG#churn` - Background processing work

These markers will be visible in the Perfetto UI and can be analyzed by the perfetto-agent CLI tool.

## Testing with perfetto-agent

After recording a trace, analyze it with:

```bash
python3 -m perfetto_agent.cli analyze --trace /path/to/trace.pb --out analysis.json
```

The analyzer should detect:
- Trace duration
- Processes (including TraceToy)
- Startup time (if cold start was captured)
- Long tasks (including the 200ms UI stall)
- Frame rendering summary
