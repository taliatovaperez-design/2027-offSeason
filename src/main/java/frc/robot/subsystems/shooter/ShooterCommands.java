package frc.robot.subsystems.shooter;

import edu.wpi.first.wpilibj2.command.StartEndCommand;
import frc.robot.RobotContainer;
import frc.robot.subsystems.conveyor.Convayor; 
import frc.robot.subsystems.conveyor.ConveyorConstants;

public class ShooterCommands {

        public static StartEndCommand startShooter(){
               // starrEndCommand is a command that just has OnExecute and OnEnd
         return new StartEndCommand(
    () -> Shooter.shooterSetVelocity(ShooterConstants.spinShooterSpeed),
    () -> Shooter.shooterSetVelocity(0),
    RobotContainer.SHOOTER
    );}


        }
    
  
