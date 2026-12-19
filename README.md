# Senior Java Backend Engineer — preparation course

A self-study course for senior Java backend interviews: 22 chapters from modern Java to Spring, Kafka, databases, system design, Kubernetes and AWS. Every section has four parts:

1. **Recap video** — recall questions on the previous lesson, a short recap, and today's plan.
2. **Theory video** — a voiced lecture. The matching slide stays readable under the video and the full transcript is below it.
3. **Lab** — a written, step-by-step build in the `labs` Maven project, with tests that tell you when you are done.
4. **Self-check** — interview questions to answer out loud before opening the model answer.

**Open the course:** https://petrgch.github.io/java-backend-course/

Sections 1.1–1.8 (Modern Java Core) are ready; the rest follow.

## Repository layout

| Path | What it holds |
| --- | --- |
| `docs/` | The published site (GitHub Pages serves this folder): pages, styles, scripts, built sections and videos. |
| `course-src/sections/` | Section sources (`s1-1.src.html` …). Slides, narration (`<aside class="say">`), labs and self-check live here. |
| `course-src/narration/` | Narration text per slide, used to voice the videos. |
| `labs/` | The `java-course-labs` Maven project: one package per section, production code plus JUnit tests. |
| `tools/` | `build.py` builds `docs/sections`, `check.py` checks every slide for overflow, `render.py` renders slide images, `build_videos.py` assembles the videos. |

## Run the labs

Needs JDK 25 and Maven.

```sh
cd labs
mvn test
```

## Rebuild the site after editing a section

```sh
python3 tools/build.py      # course-src/sections -> docs/sections
python3 tools/check.py s1-1,s1-2   # optional: slide overflow check (needs Playwright + Chrome)
```

Preview locally with any static server from `docs/`, for example `python3 -m http.server -d docs 8000`.
