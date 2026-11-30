package frc.robot.subsystems.conveyor;

import edu.wpi.first.wpilibj2.command.StartEndCommand;
import frc.robot.RobotContainer;

public class ConveyorCommands {
    
public static StartEndCommand forwardsConveyor(){
// starrEndCommand is a command that just has OnExecute and OnEnd
    return new StartEndCommand(
    () ->  Convayor.conveyorSetSpeed(ConveyorConstants.forwardConveyorSpeed),
    () -> Convayor.conveyorSetSpeed(0),
        RobotContainer.CONVEYOR //instance of the Convayor class
    );
}

public static StartEndCommand otherWayConveyor(){
// starrEndCommand is a command that just has OnExecute and OnEnd
    return new StartEndCommand(
    () ->  Convayor.conveyorSetSpeed(ConveyorConstants.oppisetConveyorSpeed),
    () ->  Convayor.conveyorSetSpeed(0),
   RobotContainer.CONVEYOR
    
    );
} 
}
