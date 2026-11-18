package frc.robot.subsystems.shooter;

import edu.wpi.first.wpilibj2.command.SubsystemBase;

public class Shooter extends SubsystemBase{
     
    public static void shooterSetSpeed(double shooterSpeed){
        ShooterConstants.mainShooterMotor.set(shooterSpeed);
    }//function that sets the speed of the mainShooterMotor to the speed type that i gave it in the 
}
