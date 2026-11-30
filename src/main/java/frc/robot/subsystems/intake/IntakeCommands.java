package frc.robot.subsystems.intake;

import edu.wpi.first.wpilibj2.command.StartEndCommand;
import frc.robot.RobotContainer;
import frc.robot.subsystems.conveyor.Convayor;
import frc.robot.subsystems.conveyor.ConveyorConstants;

public class IntakeCommands {
   
    public static StartEndCommand startIntake(){
// starrEndCommand is a command that just has OnExecute and OnEnd
    return new StartEndCommand(
    () ->  Intake.intakeSetSpeed(IntakeConstants.intakespinSpeed),
    () -> Intake.intakeSetSpeed(0),
        RobotContainer.INTAKE //instance of the Convayor class
    );
}
}
