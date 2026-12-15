public class Constants {
    public static final double G = 6.67430e-11; // m^3 kg^-1 s^-2
    public static final double C = 299792458;   // m/s 
    public static final double SOLAR_MASS = 1.98847E30; // kg
    public static final double DefaultUcMass = 1.5E+12 * 1000000 ; // Non-Radiating Core Mass in Solar Masses 
    public static final double UniverseDensity = 0.49E-27 ; // Estimated Universe Density Kg per cubic meter
    // Default Earth Distance from Universe Center - Note: If you multiply this by X (X<1 || X>1) you should also multiply dMdt by ~X
    public static final double DefaultEarthUcDistance = 4.64772E+25 ; 
    public static final double LY = 299792458.0*60*60*24*365 ;
    public static final double ONEmpc = 3.26e6*299792458.0*60*60*24*365; // m
    public static final double H0 = 68000.0/299792458.0; // In Low (Linear) Redshifts 
    public static final int MassDropRate = 100 ;// Cycles# Between Mass Gains/Drops
    public static final int DefaultSteps=1000000 ;
    // Mass Gain/Loss per second - Negative value means Universe's center is continuousley loosing mass and occasionaly gaining mass back
//    public static final double DefaultdMdt = -68750 ; // Best result for - Non Cored/radiating Core, Isothermal Universe (In Solar Masses / Second) 
    public static final double DefaultdMdt = -68745 ; // Best result for - Cored (Non-radiating) Isothermal Universe (In Solar Masses / Second)
}
