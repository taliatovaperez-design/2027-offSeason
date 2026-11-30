package frc.robot.subsystems.shooter;

import com.ctre.phoenix6.hardware.TalonFX;

public class ShooterConstants {
    
    public static final TalonFX mainShooterMotor = new TalonFX(40); //change ID later

    public static final double spinShooterSpeed= 12; // change speed later 

    //feedforward
public static final double kS = 0.15;  // volts i can give without it moving
public static final double kV = 0.12;  // speed for each rotation per second
// public static final double kA (not needed bc its a fly wheel)
public static final double kP = 0.1;   // corrects whatever error feedforward leaves over (need to be very little)

  }
