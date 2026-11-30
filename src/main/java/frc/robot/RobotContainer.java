// Copyright (c) FIRST and other WPILib contributors.
// Open Source Software; you can modify and/or share it under the terms of
// the WPILib BSD license file in the root directory of this project.

package frc.robot;

import frc.robot.Constants.OperatorConstants;
import frc.robot.commands.Autos;
import frc.robot.commands.ExampleCommand;
import frc.robot.subsystems.ExampleSubsystem;
import frc.robot.subsystems.conveyor.Convayor;
import frc.robot.subsystems.conveyor.ConveyorCommands;
import frc.robot.subsystems.intake.Intake;
import frc.robot.subsystems.intake.IntakeCommands;
import frc.robot.subsystems.shooter.Shooter;
import frc.robot.subsystems.shooter.ShooterCommands;
import frc.robot.subsystems.swerve.Swerve;
import frc.robot.subsystems.swerve.SwerveConstants;

import java.nio.file.StandardWatchEventKinds;

import edu.wpi.first.epilogue.Logged;
import edu.wpi.first.units.Units;
import edu.wpi.first.wpilibj2.command.Command;
import edu.wpi.first.wpilibj2.command.Commands;
import edu.wpi.first.wpilibj2.command.button.CommandXboxController;
import edu.wpi.first.wpilibj2.command.button.Trigger;

/**
 * This class is where the bulk of the robot should be declared. Since Command-based is a
 * "declarative" paradigm, very little robot logic should actually be handled in the {@link Robot}
 * periodic methods (other than the scheduler calls). Instead, the structure of the robot (including
 * subsystems, commands, and trigger mappings) should be declared here.
 */
@Logged
public class RobotContainer {
  // The robot's subsystems and commands are defined here...
  private final ExampleSubsystem m_exampleSubsystem = new ExampleSubsystem();

  public static final Convayor CONVEYOR = new Convayor();
  public static final Intake INTAKE = new Intake();
  public static final Shooter SHOOTER = new Shooter();
 public static final Swerve SWERVE = new Swerve();
  // instances of all our subsystems

  public double gyroAngle(){
    return SwerveConstants.m_gyro.getRotation2d().getDegrees();
  }

  
  // Replace with CommandPS4Controller or CommandJoystick if needed
  
 public static final CommandXboxController driverController = 
      new CommandXboxController(Constants.driverControllerPort);

  public static final CommandXboxController operaterController =
      new CommandXboxController(Constants.operatorControllerPort);

  /** The container for the robot. Contains subsystems, OI devices, and commands. */
  public RobotContainer() {
    // Configure the trigger bindings
    configureBindings();
  }

  /**
   * Use this method to define your trigger->command mappings. Triggers can be created via the
   * {@link Trigger#Trigger(java.util.function.BooleanSupplier)} constructor with an arbitrary
   * predicate, or via the named factories in {@link
   * edu.wpi.first.wpilibj2.command.button.CommandGenericHID}'s subclasses for {@link
   * CommandXboxController Xbox}/{@link edu.wpi.first.wpilibj2.command.button.CommandPS4Controller
   * PS4} controllers or {@link edu.wpi.first.wpilibj2.command.button.CommandJoystick Flight
   * joysticks}.
   */
  private void configureBindings() {
    // Schedule `ExampleCommand` when `exampleCondition` changes to `true`
    new Trigger(m_exampleSubsystem::exampleCondition)
        .onTrue(new ExampleCommand(m_exampleSubsystem));

    
        driverController.leftTrigger().whileTrue(IntakeCommands.startIntake().alongWith(ConveyorCommands.forwardsConveyor()));
        driverController.rightTrigger().whileTrue(IntakeCommands.startIntake().alongWith(ConveyorCommands.otherWayConveyor().alongWith(ShooterCommands.startShooter())));
        driverController.x().whileTrue(ConveyorCommands.otherWayConveyor());
        driverController.y().whileTrue(ConveyorCommands.forwardsConveyor());
        driverController.a().whileTrue(ShooterCommands.startShooter());
        driverController.b().whileTrue(IntakeCommands.startIntake());
        driverController.rightBumper().onTrue(Commands.runOnce(SwerveConstants.m_gyro::reset).ignoringDisable(true));
        driverController.leftBumper().whileTrue(ShooterCommands.startShooter().alongWith(ConveyorCommands.otherWayConveyor()));
       //shooter stuff
       /*  operaterController.x().whileFalse(ShooterCommands.hubTill75());
        operaterController.a().whileTrue(ShooterCommands.driverstationTill());
        operaterController.b().whileTrue(ShooterCommands.halfwaypoint());
        operaterController.y().whileTrue(ShooterCommands.idkfornow()); */



        // somthing is wrong with forwards convayor
        
         SWERVE.setDefaultCommand(Swerve.getDriveCommand(
                        () -> -driverController.getLeftY() * SwerveConstants.MAX_VELOCITY.in(Units.MetersPerSecond) / 2.5,
                        () -> -driverController.getLeftX() * SwerveConstants.MAX_VELOCITY.in(Units.MetersPerSecond) / 2.5,
                        () -> -driverController.getRightX() * SwerveConstants.MAX_ANGULAR_VELOCITY.in(Units.RadiansPerSecond) /3.3,
                        true
                )
        );
  }
  
  /**
   * Use this to pass the autonomous command to the main {@link Robot} class.
   *
   * @return the command to run in autonomous
   */
  public Command getAutonomousCommand() {
    // An example command will be run in autonomous
    return Autos.exampleAuto(m_exampleSubsystem);
  }
}
