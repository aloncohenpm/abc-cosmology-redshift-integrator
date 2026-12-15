/**
 * Numerical 1PN Redshift Integrator for the Asynchronously Breathing Cosmos (ABC) Model.
 *
 * Companion implementation for:
 * Alon N. Cohen (2026), "The Asynchronously Breathing Cosmos (ABC) Model: A Static,
 * Anisotropic (Isothermal), Mass-Fluctuating Framework for the Universe"
 * Zenodo Preprint DOI: https://doi.org/10.5281/zenodo.25052414
 */
public class RedshiftIntegrator {

    /**
     * 2D Cartesian coordinate container (in meters) for the photon travel plane
     * centered at the cosmic origin Uc = (0, 0).
     */
    public static class Vector2D {
        public final double x;
        public final double y;

        public Vector2D(double x, double y) {
            this.x = x;
            this.y = y;
        }
    }

    /**
     * Computes dimensionless cosmological redshift (z) in the Asynchronously Breathing Cosmos (ABC) Model
     * using a 1st-order Post-Newtonian (1PN) weak-field Schwarzschild numerical integration.
     *
     * Physical Assumptions:
     * 1. Spatial metric is static (no metric expansion of space).
     * 2. Background matter follows a cored isothermal density profile: M(r) proportional to r.
     * 3. Integration models a monotonic cosmological outflow ("exhale") phase (tau_cycle >> t_Hubble),
     *    avoiding mid-flight ISW blueshift cancellation.
     * 4. Central core (mUc) is non-radiating; mass-loss rate dMdt scales linearly with enclosed mass M(r).
     *
     * @param lightSource 2D coordinates of the photon emitter (meters)
     * @param earth       2D coordinates of the observer / Earth (meters)
     * @param mUc         Mass of the non-radiating central core at origin (in Solar Masses)
     * @param dMdt        Mass outflow rate calibrated at Earth's radius R0 (Solar Masses / sec; negative for loss)
     * @param steps       Number of discrete integration segments along the photon path
     * @return            Dimensionless redshift z = (f_emit / f_obs) - 1, or POSITIVE_INFINITY if strong-field bound exceeded
     */
    public double computeRedshiftInABreathingUniverse(
            Vector2D lightSource,
            Vector2D earth,
            double mUc,
            double dMdt,
            int steps) {

        final double EPS_MAX = 0.1; // Strong-field guardrail: stop if 2GM(r,t)/(r*c^2) > EPS_MAX

        double totalShiftFactor = 1.0;

        // Euclidean coordinate step sizes along the 2D photon trajectory
        double dx = (earth.x - lightSource.x) / steps;
        double dy = (earth.y - lightSource.y) / steps;
        double ds = Math.hypot(dx, dy);

        // Diagnostic accumulators for proper path length, total travel time, and Shapiro delay
        double totalDistance = 0.0;
        double totalTravelTime = 0.0;
        double totalShapiroDelay = 0.0;

        // Observer radial distance R0 and enclosed isothermal sphere mass M0 (excluding central core)
        double rEarth = Math.hypot(earth.x, earth.y);
        double mEarth = (4.0 / 3.0) * Math.PI * Math.pow(rEarth, 3) * Constants.UniverseDensity;

        // Cumulative mass change (kg) accumulated along the photon's flight time during monotonic outflow
        double accumDeltaM = 0.0;

        for (int i = 0; i < steps; i++) {
            double x = lightSource.x + i * dx;
            double y = lightSource.y + i * dy;

            double rStart = Math.hypot(x, y);
            double rEnd   = Math.hypot(x + dx, y + dy);
            double rMid   = Math.hypot(x + dx / 2.0, y + dy / 2.0);

            // Total enclosed mass at segment entry: core mass + radial isothermal mass + cumulative outflow delta
            double mTotalStart = (mUc * Constants.SOLAR_MASS) + (mEarth * (rStart / rEarth)) + accumDeltaM;

            // 1PN gravitational path extension factor (trapezoidal evaluation of 1/r across segment)
            double delta1PN = 1.0 + (2.0 * Constants.G * mTotalStart) / (Constants.C * Constants.C)
                    * 0.5 * ((1.0 / rStart) + (1.0 / rEnd));

            double segmentLength = ds * delta1PN;
            double segmentTime   = segmentLength / Constants.C;

            totalDistance     += segmentLength;
            totalTravelTime   += segmentTime;
            totalShapiroDelay += ds * (delta1PN - 1.0) / Constants.C;

            // Metric time-dilation factor g_tt = 1 - 2GM/(r*c^2) at segment start
            double gttStart = 1.0 - (2.0 * Constants.G * mTotalStart) / (rStart * Constants.C * Constants.C);

            // Linear scaling of mass outflow rate with radius in an isothermal sphere: dM/dt(r) = dM/dt(R0) * (r / R0)
            accumDeltaM += (dMdt * Constants.SOLAR_MASS) * (rMid / rEarth) * segmentTime;

            // Total enclosed mass and metric factor g_tt at segment exit
            double mTotalEnd = (mUc * Constants.SOLAR_MASS) + (mEarth * (rEnd / rEarth)) + accumDeltaM;
            double gttEnd    = 1.0 - (2.0 * Constants.G * mTotalEnd) / (rEnd * Constants.C * Constants.C);

            // Guardrail check: ensure trajectory remains within the weak-to-moderate post-Newtonian regime
            double epsStart = 1.0 - gttStart;
            double epsEnd   = 1.0 - gttEnd;
            if (epsStart > EPS_MAX || epsEnd > EPS_MAX) {
                System.out.printf("Caution: strong-field threshold exceeded (eps=%.3f -> %.3f) at step %d%n",
                        epsStart, epsEnd, i);
                return Double.POSITIVE_INFINITY;
            }

            if (gttStart <= 0.0 || gttEnd <= 0.0) {
                System.out.println("Error: non-positive metric component g_tt encountered: " + gttStart + " / " + gttEnd);
                return Double.POSITIVE_INFINITY;
            }

            // Incremental gravitational frequency ratio (f_end / f_start) across segment i
            double freqShift = Math.sqrt(gttStart / gttEnd);
            totalShiftFactor *= freqShift;

           // Sub-grid replenishment closure (Section 2.3 & Section 6.2):
           // Approximates asynchronous, localized refueling via narrow filamentary infall channels
           // that replenish the core without imparting systematic ISW blueshift along typical photon paths.
           // Note: To alternatively simulate a purely continuous, reset-free global outflow regime (Section 6.1)
           // without depleting the enclosed mass reservoir over t_Hubble, scale DefaultEarthUcDistance
           // and dMdt upward by >= 100x (since M_earth scales as r^3 while dM/dt scales as r).
           if ((i + 1) % Constants.MassDropRate == 0) {
               accumDeltaM = 0.0;
           }

        }

        // Convert cumulative frequency ratio (f_obs / f_emit) into dimensionless redshift z
        return (1.0 / totalShiftFactor) - 1.0;
    }

    /**
     * Helper to construct emitter 2D coordinates given distance (Mpc) and polar arrival angle (degrees)
     * in the rotated coordinate plane where Earth sits at (0, DefaultEarthUcDistance).
     */
    private static Vector2D emitterPosition(double distanceMpc, double angleDegrees) {
        double distanceMeters = distanceMpc * Constants.ONEmpc;
        double thetaRad = Math.toRadians(angleDegrees);
        double x = distanceMeters * Math.cos(thetaRad);
        double y = Constants.DefaultEarthUcDistance + distanceMeters * Math.sin(thetaRad);
        return new Vector2D(x, y);
    }

    /**
     * Reproduces the benchmark redshift table (Table 1) across 1 Mpc to 10,500 Mpc
     * for both the Coreless (mUc = 0) and Cored (Constants.DefaultUcMass) configurations.
     */
    public static void main(String[] args) {
        RedshiftIntegrator integrator = new RedshiftIntegrator();
        Vector2D earth = new Vector2D(0.0, Constants.DefaultEarthUcDistance);

        double[] distancesMpc = {1.0, 44.0, 217.9, 840.7, 1944.2, 4492.0, 5332.2, 6542.0, 8004.0, 10500.0};
        double[] anglesDeg = {130.0, 240.0};

        // Benchmark parameters from Table 1 & Constants.java
        double mUcCoreless = 0.0;
        double dMdtCoreless = -68750.0; // Solar Masses / s

        double mUcCored = Constants.DefaultUcMass; // 1.5e18 Solar Masses
        double dMdtCored = Constants.DefaultdMdt;  // -68745.0 Solar Masses / s

        System.out.println("=== ABC Model 1PN Redshift Benchmark (Table 1 Reproduction) ===");
        System.out.printf("%-14s | %-10s | %-18s | %-18s%n",
                "Distance (Mpc)", "Angle (deg)", "Coreless (z)", "Cored (z)");
        System.out.println("---------------------------------------------------------------------");

        for (double dist : distancesMpc) {
            for (double angle : anglesDeg) {
                Vector2D source = emitterPosition(dist, angle);

                double zCoreless = integrator.computeRedshiftInABreathingUniverse(
                        source, earth, mUcCoreless, dMdtCoreless, Constants.DefaultSteps);

                double zCored = integrator.computeRedshiftInABreathingUniverse(
                        source, earth, mUcCored, dMdtCored, Constants.DefaultSteps);

                System.out.printf("%-14.1f | %-10.0f | %-18.8f | %-18.8f%n",
                        dist, angle, zCoreless, zCored);
            }
        }
    }
}
