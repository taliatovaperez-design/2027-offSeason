package frc.robot.subsystems.intake;

import edu.wpi.first.wpilibj2.command.SubsystemBase;

public class Intake  extends SubsystemBase{
   
    public static void intakeSetSpeed(double intakeSpeed){
      IntakeConstants.mainIntakeMotor.set(intakeSpeed);  
    }
}
