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

      

        public static StartEndCommand hubTill75(){
               // starrEndCommand is a command that just has OnExecute and OnEnd
         return new StartEndCommand(
    () -> Shooter.shooterSetVelocity(ShooterConstants.againsthub_75),
    () -> Shooter.shooterSetVelocity(0),
    RobotContainer.SHOOTER
    );}


    
        public static StartEndCommand idkfornow(){
               // starrEndCommand is a command that just has OnExecute and OnEnd
         return new StartEndCommand(
    () -> Shooter.shooterSetVelocity(ShooterConstants.spinShooterSpeed),
    () -> Shooter.shooterSetVelocity(0),
    RobotContainer.SHOOTER
    );}


    //change later
        public static StartEndCommand driverstationTill(){
               // starrEndCommand is a command that just has OnExecute and OnEnd
         return new StartEndCommand(
    () -> Shooter.shooterSetVelocity(ShooterConstants.spinShooterSpeed),
    () -> Shooter.shooterSetVelocity(0),
    RobotContainer.SHOOTER
    );}



    //change later
        public static StartEndCommand halfwaypoint(){
               // starrEndCommand is a command that just has OnExecute and OnEnd
         return new StartEndCommand(
    () -> Shooter.shooterSetVelocity(ShooterConstants.spinShooterSpeed),
    () -> Shooter.shooterSetVelocity(0),
    RobotContainer.SHOOTER
    );}

        }
    
  
