package frc.robot.subsystems.swerve;

import java.security.PublicKey;
import java.util.function.DoubleSupplier;

import edu.wpi.first.epilogue.Logged;
import edu.wpi.first.math.kinematics.ChassisSpeeds;
import edu.wpi.first.math.kinematics.SwerveDriveKinematics;
import edu.wpi.first.math.kinematics.SwerveModulePosition;
import edu.wpi.first.math.kinematics.SwerveModuleState;
import edu.wpi.first.units.Units;
import edu.wpi.first.wpilibj.smartdashboard.SmartDashboard;
import edu.wpi.first.wpilibj2.command.FunctionalCommand;
import edu.wpi.first.wpilibj2.command.StartEndCommand;
import edu.wpi.first.wpilibj2.command.SubsystemBase;
import frc.robot.Constants;
import frc.robot.RobotContainer;
@Logged
public class Swerve  extends SubsystemBase {
 
    /* constracter- Whatever direction the robot is facing at that moment becomes heading 0 degrees,
    which is what "forward" means for field-relative driving.*/  
        public Swerve() {
                SwerveConstants.m_gyro.enableBoardlevelYawReset(false);
        SwerveConstants.m_gyro.reset();}

         public static FunctionalCommand getDriveCommand(
           //DoubleSupplier is a function that returns a fresh number each time you call .getAsDouble()
                DoubleSupplier x, DoubleSupplier y, DoubleSupplier theta, boolean isFieldRelative) {
        return new FunctionalCommand(
                () -> {}, //nothing
                () -> drive(x.getAsDouble(), y.getAsDouble(), theta.getAsDouble(), isFieldRelative), //reads the joystick
                (interrupted) -> stopDrive(), //nothing can inturaped it
                () -> false, //always false bc it can always ran
                 RobotContainer.SWERVE
        );
    }
   

      public static void drive(double xSpeed, double ySpeed, double rot, boolean fieldRelative) {

        ChassisSpeeds rawSpeeds =
                fieldRelative
                        ? ChassisSpeeds.fromFieldRelativeSpeeds(
                        xSpeed, ySpeed, rot,
                        SwerveConstants.m_gyro.getRotation2d())
                        : new ChassisSpeeds(xSpeed, ySpeed, rot);

        ChassisSpeeds discretizedSpeeds =
                ChassisSpeeds.discretize(
                        rawSpeeds,
                        Constants.LOOP_PERIOD_SECONDS
                );


        SwerveModuleState[] moduleStates =
                SwerveConstants.m_kinematics.toSwerveModuleStates(discretizedSpeeds);

        SwerveDriveKinematics.desaturateWheelSpeeds(
                moduleStates,
                SwerveConstants.MAX_VELOCITY.in(Units.MetersPerSecond)
        );

        System.out.println("x=" + xSpeed + " y=" + ySpeed + " rot=" + rot);




        SwerveConstants.m_frontLeft.setState(moduleStates[0], true);
        SwerveConstants.m_frontRight.setState(moduleStates[1], true);
        SwerveConstants.m_backLeft.setState(moduleStates[2], true);
        SwerveConstants.m_backRight.setState(moduleStates[3], true);

    }
    @Logged
    public SwerveModuleState[] getModuleStates(){
        return new SwerveModuleState[]{SwerveConstants.m_frontLeft.getState(),SwerveConstants.m_frontRight.getState(),SwerveConstants.m_backLeft.getState(),SwerveConstants.m_backRight.getState()};
    }


    /**
     * Updates the field relative position of the robot.
     */
    public void updateOdometry() {
        SwerveConstants.m_odometry.update(
                SwerveConstants.m_gyro.getRotation2d(),
                new SwerveModulePosition[]{
                        SwerveConstants.m_frontLeft.getPosition(),
                        SwerveConstants.m_frontRight.getPosition(),
                        SwerveConstants.m_backLeft.getPosition(),
                        SwerveConstants.m_backRight.getPosition()
                });
    }

    // runs every loop (20ms) automatically - puts each module's numbers on SmartDashboard
    @Override
    public void periodic() {
        SwerveConstants.m_frontLeft.updateDashboard();
        SwerveConstants.m_frontRight.updateDashboard();
        SwerveConstants.m_backLeft.updateDashboard();
        SwerveConstants.m_backRight.updateDashboard();
    }

    public static void stopDrive() {

    }


}




//dont know if to use this
      /**
     * Method to drive the robot using joystick info.
     *
     * @param xSpeed        Speed of the robot in the x direction (forward).
     * @param ySpeed        Speed of the robot in the y direction (sideways).
     * @param rot           Angular rate of the robot.
     * @param fieldRelative Whether the provided x and y speeds are relative to the field.
     */
//    public static void drive(
//            double xSpeed, double ySpeed, double rot, boolean fieldRelative) {
//        var swerveModuleStates =
//                SwerveConstants.m_kinematics.toSwerveModuleStates(
//                        ChassisSpeeds.discretize(
//                                fieldRelative
//                                        ? ChassisSpeeds.fromFieldRelativeSpeeds(
//                                        xSpeed, ySpeed, rot, SwerveConstants.m_gyro.getRotation2d())
//                                        : new ChassisSpeeds(xSpeed, ySpeed, rot),
//                                Constants.LOOP_PERIOD_SECONDS));
//        SwerveDriveKinematics.desaturateWheelSpeeds(swerveModuleStates, SwerveConstants.MAX_VELOCITY.in(Units.MetersPerSecond));
//        SwerveConstants.m_frontLeft.setState(swerveModuleStates[0], false);
//        SwerveConstants.m_frontRight.setState(swerveModuleStates[1], false);
//        SwerveConstants.m_backLeft.setState(swerveModuleStates[2], false);
//        SwerveConstants.m_backRight.setState(swerveModuleStates[3], false);
//
//
//    }

