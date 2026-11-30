package frc.robot.subsystems.shooter;

import com.ctre.phoenix6.configs.TalonFXConfiguration;
import com.ctre.phoenix6.controls.VelocityVoltage;
import com.ctre.phoenix6.controls.VoltageOut;

import edu.wpi.first.wpilibj2.command.SubsystemBase;

public class Shooter extends SubsystemBase{
     
   
     private static final VelocityVoltage velocityRequest = new VelocityVoltage(0).withSlot(0);

    public Shooter() {
        TalonFXConfiguration config = new TalonFXConfiguration();
        config.Slot0.kS = ShooterConstants.kS;
        config.Slot0.kV = ShooterConstants.kV;
        config.Slot0.kP = ShooterConstants.kP;
        ShooterConstants.mainShooterMotor.getConfigurator().apply(config);
    }

    public static void shooterSetVelocity(double rps) {
        ShooterConstants.mainShooterMotor.setControl(velocityRequest.withVelocity(rps));
    }

    public static void stopShooter() {
        ShooterConstants.mainShooterMotor.setControl(new VoltageOut(0));
    }

     public static void shooterSetSpeed(double shooterSpeed){
        ShooterConstants.mainShooterMotor.set(shooterSpeed);
    }//function that sets the speed of the mainShooterMotor to the speed type that i gave it in the 

}
