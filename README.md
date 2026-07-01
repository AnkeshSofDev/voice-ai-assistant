# Voice AI Assistant (Java + OpenAI)

A simple Java project that:
1. Records your voice (or takes an existing `.wav` file)
2. Converts speech to text using **OpenAI Whisper API**
3. Sends the text to **OpenAI Chat Completions API** to generate an answer
4. Prints the answer back to you

## Project Structure
```
voice-ai-assistant/
├── pom.xml
├── README.md
└── src/main/java/com/example/voiceassistant/
    ├── Main.java
    ├── AudioRecorder.java
    └── OpenAIService.java
```

## Requirements
- Java 17+
- Maven
- An OpenAI API key (from https://platform.openai.com/api-keys)

## Setup (only if you ever want to run it)
```bash
export OPENAI_API_KEY=sk-xxxxxxxxxxxxxxxx
mvn clean package
java -jar target/voice-ai-assistant-jar-with-dependencies.jar
```

## How it works
- `AudioRecorder.java` — captures mic audio into a WAV file using `javax.sound.sampled`
- `OpenAIService.java` — sends the WAV file to OpenAI's Whisper endpoint for transcription, then sends the resulting text to the Chat Completions endpoint
- `Main.java` — command-line entry point tying it all together

## Security Note
Never commit your API key to GitHub. It's read from the `OPENAI_API_KEY` environment variable, not hardcoded.

---

# How to Upload This Project to GitHub (without building locally)

Since you just want to upload it (not build/run it yet), here are two ways:

## Option A — Upload directly via GitHub website (no Git needed)
1. Go to https://github.com and log in.
2. Click **New repository** (top right → "+" → "New repository").
3. Name it, e.g. `voice-ai-assistant`, choose Public/Private, click **Create repository**.
4. On the new repo page, click **"uploading an existing file"**.
5. Drag and drop the entire `voice-ai-assistant` folder (or all its files) into the upload box.
6. Scroll down, add a commit message like "Initial commit", click **Commit changes**.

Done — no local build required.

## Option B — Upload using Git command line
```bash
cd voice-ai-assistant

# initialize git
git init

# add a .gitignore so build files don't get uploaded
echo "target/
*.class
.idea/
*.iml" > .gitignore

git add .
git commit -m "Initial commit: Voice AI Assistant"

# create the repo on GitHub first (via website), then link it:
git branch -M main
git remote add origin https://github.com/<your-username>/voice-ai-assistant.git
git push -u origin main
```

That's it — your project is now on GitHub, ready to be built later by you or anyone else.
