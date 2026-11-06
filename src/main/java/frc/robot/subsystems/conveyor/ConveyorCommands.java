package frc.robot.subsystems.conveyor;

import edu.wpi.first.wpilibj2.command.StartEndCommand;
import frc.robot.RobotContainer;

public class ConveyorCommands {
    
public StartEndCommand forwardsConveyor(){
// starrEndCommand is a command that just has OnExecute and OnEnd
    return new StartEndCommand(
    () ->  Convayor.conveyorSetSpeed(ConveyorConstants.forwardConveyorSpeed),
    () -> Convayor.conveyorSetSpeed(ConveyorConstants.stopConveyorSpeed),
        RobotContainer.CONVEYOR //instance of the Convayor class
    );
}

public StartEndCommand otherWayConveyor(){
// starrEndCommand is a command that just has OnExecute and OnEnd
    return new StartEndCommand(
    () ->  Convayor.conveyorSetSpeed(ConveyorConstants.oppisetConveyorSpeed),
    () -> Convayor.conveyorSetSpeed(ConveyorConstants.stopConveyorSpeed),
        RobotContainer.CONVEYOR
    
    );
} 




}
