package frc.robot.subsystems.shooter;

import edu.wpi.first.wpilibj2.command.StartEndCommand;
import frc.robot.RobotContainer;
import frc.robot.subsystems.conveyor.Convayor; 
import frc.robot.subsystems.conveyor.ConveyorConstants;

public class ShooterCommands {

    public StartEndCommand startShooter(){
       // starrEndCommand is a command that just has OnExecute and OnEnd
        return new StartEndCommand(
            () -> Shooter.shooterSetSpeed(ShooterConstants.spinShooterSpeed),
            () -> Shooter.shooterSetSpeed(0),
                RobotContainer.SHOOTER
             );
         } 
        }
    
  
