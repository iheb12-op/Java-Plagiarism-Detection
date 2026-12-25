# Java Plagiarism Detection System

A desktop application for comparing two text documents and identifying potential plagiarism using **Levenshtein edit distance**, **Rabin–Karp**, and **Knuth–Morris–Pratt (KMP)** string-matching algorithms.

Developed as **Subject 3 – Plagiarism Detection** for the Advanced Algorithms course, academic year **2026–2027**.

![Java](https://img.shields.io/badge/Java-11%2B-orange?logo=openjdk)
![Interface](https://img.shields.io/badge/GUI-Java%20Swing-blue)
![Algorithms](https://img.shields.io/badge/Algorithms-3-success)
![Status](https://img.shields.io/badge/Project-Academic-informational)

## Overview

The application compares an original document with a suspected document. It calculates text similarity, finds shared passages, highlights matching content, and reports execution times. The repository also includes automated tests, a plagiarism evaluation corpus, benchmark tools, result datasets, charts, and project reports.

## Key Features

- Compare an original text with a suspected text using direct input or `.txt` files.
- Calculate **Levenshtein edit distance** and a normalized similarity percentage.
- Detect common passages with **Rabin–Karp**, including their positions in both texts.
- Highlight matching passages in the graphical interface.
- Estimate the percentage of the suspected text covered by matching passages.
- Display algorithm execution times measured with `System.nanoTime()`.
- Produce a simple assessment: *Likely Plagiarism*, *Suspicious Similarity*, or *Low Similarity*.
- Run automated algorithm tests and reproducible performance benchmarks.
- Evaluate detection performance against a prepared corpus and export results to CSV.
- Compare KMP and Rabin–Karp for pattern-searching tasks.

## Screenshots

| Modified text | Unrelated text |
|:---:|:---:|
| ![Interface showing modified text](screenshots/interface_texte_modifie.png) | ![Interface showing unrelated text](screenshots/interface_sans_rapport.png) |

## Algorithms

### 1. Levenshtein Edit Distance

Computes the minimum number of **insertions, deletions, and substitutions** required to transform one string into another, using dynamic programming.

The normalized similarity is calculated as:

```text
Similarity = (1 - editDistance / max(lengthA, lengthB)) * 100
```

- Time complexity: **O(n × m)**
- Space complexity: **O(min(n, m))** in the optimized implementation using two rows.

### 2. Rabin–Karp

Uses a rolling hash to locate matching text windows efficiently. When two hashes match, the actual characters are compared to avoid false matches caused by hash collisions. Consecutive matching windows are merged into common passages.

- Average time complexity: **O(n + m)**
- Worst-case time complexity: **O(n × m)**
- Auxiliary space: **O(n)** for the original text's hash table.

Hash parameters used in the implementation: base **256**, modulus **1,000,000,007**.

### 3. Knuth–Morris–Pratt (KMP)

Implements pattern searching using the prefix-function / failure information to avoid rechecking characters unnecessarily. KMP is included as an additional algorithm for tests, corpus evaluation, and comparison with Rabin–Karp. The graphical interface uses Levenshtein and Rabin–Karp.

## Evaluation

The project includes a prepared corpus containing **55 document pairs**:

- 30 intentionally plagiarized pairs.
- 25 non-plagiarized pairs.
- Scenarios include exact copying, additions, partial copying, reordered sentences, synonym substitutions, heavy paraphrasing, and independent texts.

Measured results from the included evaluation run:

| Method and threshold | Plagiarism detected | False positives | Accuracy | Time per pair |
|---|---:|---:|---:|---:|
| Levenshtein (similarity ≥ 60%) | 16/30 (53.3%) | 0/25 | 74.5% | 2.72 ms |
| Rabin–Karp (coverage ≥ 20%, k = 20) | 25/30 (83.3%) | 0/25 | 90.9% | 0.25 ms |
| KMP sentence matching (coverage ≥ 20%) | 20/30 (66.7%) | 0/25 | 81.8% | 0.17 ms |

**Interpretation:** on this prepared corpus, Rabin–Karp achieved the highest measured detection rate and accuracy among the three tested configurations. None of the methods detected heavy paraphrasing reliably. The corpus is limited in size and these measurements should not be interpreted as general performance guarantees for real-world documents.

Additional CSV results and charts are available in `results/`.

## Technology Stack

- **Java 11+** (developed and tested with OpenJDK 21)
- **Java Swing** for the desktop interface
- **Python 3** and **Matplotlib** for optional chart generation
- CSV files for benchmark and evaluation outputs
- No external Java libraries are required for the algorithms or GUI.

## Requirements

- JDK 11 or later (`javac -version`)
- Python 3 and Matplotlib (optional, only for generating charts)
- VS Code with Extension Pack for Java (optional)

## Getting Started

Clone the repository:

```bash
git clone https://github.com/iheb12-op/Java-Plagiarism-Detection.git
cd Java-Plagiarism-Detection
```

### Compile

**Linux / macOS**

```bash
mkdir -p out
javac -encoding UTF-8 -d out src/*.java
```

**Windows PowerShell**

```powershell
New-Item -ItemType Directory -Force out
javac -encoding UTF-8 -d out src\*.java
```

### Run the application

```bash
java -cp out Main
```

On Windows, you can also use the provided `run.bat`. On Linux / macOS, use `./run.sh`.

## Additional Commands

Run these commands from the repository root:

| Command | Purpose |
|---|---|
| `java -cp out TestAlgorithmes` | Run the 26 automated algorithm tests |
| `java -cp out Benchmark` | Benchmark execution time by input size; exports CSV files to `results/` |
| `java -cp out EvaluationCorpus` | Evaluate detection performance on the test corpus |
| `java -cp out BenchmarkMotif` | Compare KMP and Rabin–Karp pattern searching |
| `python scripts/plot_results.py` | Generate charts from the CSV results |
| `python scripts/generer_corpus.py` | Regenerate the prepared test corpus |

To compile the simplified educational examples as well:

```bash
javac -encoding UTF-8 -d out src/*.java simple/*.java
java -cp out DemoSimple
java -cp out VerifierSimple
```

## Repository Structure

```text
.
├── src/          # Main Java application, algorithms, tests and benchmarks
├── simple/       # Short educational implementations and demonstrations
├── tests/        # Test documents and plagiarism evaluation corpus
├── results/      # CSV measurements and generated charts
├── screenshots/  # Application screenshots
├── scripts/      # Python corpus-generation and plotting scripts
├── docs/         # LaTeX source and supplementary report
├── Rapport_ABBES_Iheb_Sujet3.pdf
├── run.bat
├── run.sh
└── README.md
```

## Design Notes and Limitations

- Text normalization converts text to lowercase and standardizes whitespace. Rabin–Karp preserves text length so highlighted positions remain aligned with the displayed text.
- The Levenshtein comparison compacts repeated spaces so formatting differences do not dominate the score.
- The interface uses pedagogical decision thresholds: *Likely Plagiarism* when coverage is at least 60% or similarity at least 85%; *Suspicious Similarity* when coverage is at least 20% or similarity at least 60%. These thresholds are configurable design choices, not proof of plagiarism.
- The current approach is primarily character-based. It does not reliably identify full semantic paraphrases or translated content.
- Levenshtein's O(n × m) time complexity can become expensive for very large documents.
- Comparison currently runs on the GUI thread, so the interface may briefly become unresponsive with very large inputs.

## Project Report

The repository includes the main PDF report at the root and supplementary LaTeX/PDF documentation in `docs/`.

## AI Assistance

This project was developed with assistance from **Claude (Anthropic)** for code generation, test-corpus generation, documentation, and supporting materials. The full declaration is included in the project report.
