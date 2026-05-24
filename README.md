# Reactive Tetris Core & AI Automation Engine

![Language](https://img.shields.io/badge/language-Java-blue.svg)
![Architecture](https://img.shields.io/badge/architecture-Decoupled--OOP-orange.svg)
![Performance](https://img.shields.io/badge/optimization-O(1)--Lookup-green.svg)

**Reactive Tetris Core & AI Automation Engine** is a high-performance, fully decoupled game simulation framework and heuristic solver built in Java. Designed with a strict focus on data encapsulation, structural immutability, and micro-optimization, the architecture features pre-computed structural lookups and a transactional board system capable of processing state transitions with near-zero latency.

The repository includes a decoupled visual matrix processor and an automated algorithmic player utilizing multi-weighted heuristic matrices to execute predictive placements in real time.

---

## Key Design Principles

* **Immutable Structural Archetypes:** Uses memory-cached, circular-linked configurations for spatial transformations (`rotations`), shifting geometry processing costs from runtime to initialization ($O(1)$ lookup complexity).
* **Transactional State Management:** Implements a native, high-speed `backup/undo` mechanism directly within the state grid, allowing the automated heuristic engine to execute speculative placement evaluations without memory allocation overhead.
* **Algorithmic Decoupling:** Strictly segregates core engine mathematics, tracking structures, rendering layers, and programmatic automation controllers via strict object-oriented boundaries.
* **Micro-Optimized Row Caching:** Employs pre-allocated cache arrays tracking row widths and column heights to bypass expensive full-grid scans during high-frequency block cascades.

---

## Technical Architecture & Core Modules

### 1. `Piece` (Immutable Structural Topology)
Represents a geometric composite tracking spatial configurations.
* **Pre-Computed Rotation Graphs:** Automatically generates complete 360-degree transformation variations during boot time, linking configurations in a circular loop to eliminate real-time matrix transformation math.
* **Profile Skirt Resolution:** Dynamically analyzes lower boundary coordinate indices ("skirts") to allow instant bottom-collision validation calculations.

### 2. `Board` (Transactional Memory Grid)
A heavily optimized 2D grid processor tasked with managing spatial bounds and handling grid alterations.
* **Speculative Processing (Commit/Undo):** Designed like a database transaction logs system. The framework can transition to a speculative state, place a piece, score the layout configuration, and instantly run a rollback (`undo()`) to a completely clean snapshot state.
* **Optimized Clearance Pipelines:** Scans grid updates using row-width caching counters. Fully populated segments trigger linear-time shifts, immediately cascading upper rows downward while zeroing out terminal states.

### 3. `Brain / DefaultBrain` (Heuristic Decision Engine)
An analytical module designed to process board data frames to determine optimal structural placement coordinate sets.
* **Linear Score Matrix Synthesis:** Executes concurrent evaluation scoring loops assessing systemic weaknesses in a grid configuration, weighting variables such as maximum pillar height, hidden blank cavities (gaps), and high-depth vertical columns (troughs).
* **Predictive Placement Resolution:** Interacts directly with the board's transactional architecture to model every potential placement index variant across all rotation archetypes before executing the mathematically superior choice.

### 4. `Adversary Driver`
An automated performance-testing module acting as a strategic competitor. It parses the real-time grid landscape and explicitly delivers the lowest-scoring, statistically worst geometric configurations to stress-test the AI engine's defensive heuristics and edge-case error recovery routines.