# Asynchronously Breathing Cosmos (ABC) Model — 1PN Redshift Integrator

[![DOI](https://zenodo.org)](https://doi.org)
[![License: MIT](https://shields.io)](LICENSE)
[![Java](https://shields.io)](#quick-start)

Official numerical reference implementation for the preprint:

> **The Asynchronously Breathing Cosmos (ABC) Model: A Static, Anisotropic (Isothermal), Mass-Fluctuating Framework for the Universe**  
> **Alon N. Cohen** (2026)  
> Preprint DOI (All Versions): https://doi.org

---

## Overview

The **Asynchronously Breathing Cosmos (ABC) Model** explores a non-expanding, static metric universe structured as a rotating, cored isothermal sphere (`ρ(r) ∝ r⁻²`) undergoing cyclical outward mass-energy flux ("exhale") balanced by periodic replenishment ("inhale").

This repository provides the standalone **1st-order Post-Newtonian (1PN)** weak-field Schwarzschild numerical photon trajectory integrator (`computeRedshiftInABreathingUniverse`) used to generate the redshift-distance benchmark table (**Table 1**) and comparison curve (**Chart 1**) in the paper.

### Key Physical Mechanisms Modeled
* **Static Spatial Metric:** No metric expansion of space or dark energy (`Λ`).
* **Redshift-Neutral Isothermal Background:** Because `M(r) ∝ r` in a singular isothermal sphere, the static spatial potential `Φ(r) = -GM(r)/r` imparts zero net spatial shift to radial photons.
* **Time-Dependent Potential Decay:** Monotonic outward mass-energy flux (`dM(r)/dt = [dM(r_earth)/dt] · (r / r_earth)`) weakens the gravitational potential well during photon flight, inducing isotropic cosmological redshift and `(1 + z)` supernova time dilation.
* **Directional Quasar Dipole:** A compact, non-radiating central core (`m_Uc = 1.5 × 10¹⁸ M☉`) at the cosmic center `Uc` introduces a subtle `1/r` potential asymmetry between inbound (`θ = 240°`) and outbound (`θ = 130°`) hemispheres.
* **Sub-Grid Replenishment Closure:** Periodic reset of `ΔM_accum` every `MassDropRate = 100` steps approximates localized, dust-shielded filamentary refueling (Section 2.3 & Section 6.2).

---

## Repository Structure

```text
├── Constants.java            # Physical constants and benchmark calibration parameters
├── RedshiftIntegrator.java   # 1PN numerical photon integrator and Table 1 benchmark runner
├── LICENSE                   # MIT License
└── README.md                 # Documentation and citation details
```

---

## Quick Start

### Prerequisites
* Java Development Kit (**JDK 11** or higher) — zero external libraries required.

### Compile & Run
```bash
javac Constants.java RedshiftIntegrator.java
java RedshiftIntegrator
```

Running `RedshiftIntegrator` reproduces the benchmark redshift values across comoving distances from **1 Mpc to 10,500 Mpc** (`z ≈ 0.00023` to `z ≈ 9.81`) for both the **Coreless** (`m_Uc = 0`, `dM/dt = -68,750 M☉/s`) and **Cored** (`m_Uc = 1.5 × 10¹⁸ M☉`, `dM/dt = -68,745 M☉/s`) configurations at arrival angles `θ = 130°` and `θ = 240°`.

---

## Citation

If you use this code or reference the ABC Model in your work, please cite the Zenodo preprint:

```bibtex
@misc{cohen_2026_abc_model,
  author       = {Cohen, Alon N.},
  title        = {{The Asynchronously Breathing Cosmos (ABC) Model: A Static, Anisotropic (Isothermal), Mass-Fluctuating Framework for the Universe}},
  year         = {2026},
  month        = dec,
  publisher    = {Zenodo},
  doi          = {10.5281/zenodo.25052414},
  url          = {https://doi.org}
}
```
