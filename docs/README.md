# Documentation Assets

Repository guides and screenshot sources.

This folder exists to support the main repository docs, not to compete with
them. Use it when you need a quickstart, a deeper setup guide, or stable image
assets that the top-level README files depend on.

## Main Files

- `quickstart.md`: minimum commands for getting the monorepo running locally.
- `advanced-guide.md`: deeper CLI/UI setup, runtime notes, and troubleshooting.
- [AI application assistant](ai-application-assistant.md) covers the proposed application and offer-analysis workflows.
- [Starter prompts](ai-application-prompts.md) provides editable prompts to try before implementation.
- [Job posting regression cases](job-posting-regression-cases.md) documents extraction and scoring checks.
- `screenshots/`: stable assets used by the README files.

## Which Document To Read

- Start with `quickstart.md` when you want the fastest path to a working local
  setup.
- Use `advanced-guide.md` when the quick path is not enough or you need more
  runtime context and troubleshooting detail.
- Use `screenshots/` only when you are updating documentation visuals.

## Screenshot Set

- `screenshots/cli-check.html` and `screenshots/cli-check.png`: sample CLI evaluation render.
- `screenshots/tui-launcher.html` and `screenshots/tui-launcher.png`: terminal launcher render.

## Refreshing Terminal Screenshots

Validate the current commands first:

```bash
cd services/engine
./gradlew installDist
./build/install/go-no-go-engine/bin/go-no-go-engine check examples/raw-job-text.example.txt
./build/install/go-no-go-engine/bin/go-no-go-engine tui
```

Then:

1. Update the matching HTML template if the visible output changed.
2. Keep shared styling in `screenshots/terminal.css`.
3. Export the PNG without browser chrome.

## Capturing Browser Screenshots

Use a fresh checkout and generate reports from the tracked examples. Capture
screens without local profiles, report history, absolute paths, or browser
chrome. Check both the image and its metadata before adding it to Git.

## Finish

1. Check that the affected README files render the new images correctly.
2. Keep file names stable unless there is a clear reason to rename them.
3. Run repository verification:

```bash
./scripts/verify.sh
```
