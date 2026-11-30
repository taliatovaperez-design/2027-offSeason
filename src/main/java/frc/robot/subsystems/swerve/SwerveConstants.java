package frc.robot.subsystems.swerve;

import com.ctre.phoenix6.signals.SensorDirectionValue;
import com.studica.frc.AHRS;
import com.studica.frc.AHRS.NavXComType;

import edu.wpi.first.math.geometry.Translation2d;
import edu.wpi.first.math.kinematics.SwerveDriveKinematics;
import edu.wpi.first.math.kinematics.SwerveDriveOdometry;
import edu.wpi.first.math.kinematics.SwerveModulePosition;
import edu.wpi.first.units.AngleUnit;
import edu.wpi.first.units.DistanceUnit;
import edu.wpi.first.units.Units;
import edu.wpi.first.units.measure.AngularVelocity;
import edu.wpi.first.units.measure.Distance;
import edu.wpi.first.units.measure.LinearVelocity;
import edu.wpi.first.units.measure.Per;
import edu.wpi.first.wpilibj.AnalogGyro;
import edu.wpi.first.wpilibj2.command.SubsystemBase;
//makes sure the senser knows that counterClockWise existes
import static com.ctre.phoenix6.signals.SensorDirectionValue.CounterClockwise_Positive;

public class SwerveConstants {

    public static final SensorDirectionValue CANCODER_INVERSION = CounterClockwise_Positive; // CTRE default - was null, which crashed the code on startup


    //this is the angle pid tune it later
public static final double ANGLE_P=16;
public static final double ANGLE_I= 0;
public static final double ANGLE_D= 0;
//[]\

    //conversion factors []\
  
 public static final LinearVelocity MAX_VELOCITY = Units.Meters.of(4).per(Units.Seconds);
 public static final AngularVelocity MAX_ANGULAR_VELOCITY = Units.RotationsPerSecond.of(2);
 public static final double STEER_GEAR_RATIO = 7/150.0*(16/14.0); //means the motor turns 150 times for every 7 turns of the wheel's steering
 public static final double DRIVE_GEAR_RATIO = 6.75; // motor rotations per wheel rotation

     //feed forward
public static final double DRIVE_S = 0.2;
public static final double DRIVE_V = 1.8;
public static final double DRIVE_A = 0.2; 

    //there are a lot of mistakes here check you gallary to see what claude told you to do again
public static final double WHEEL_CIRCUMFERENCE_METERS = 0.1016;// diamiter?
public static final Distance kWheelDiameter = Units.Meter.of(5.08/100);//raduas?

 //if the wheel spins once, how far does the robot move. this is some kind of couculation
public static final Per<DistanceUnit,  AngleUnit> kRotationToDistance = kWheelDiameter.times(Math.PI).per(Units.Rotation);
       
    //These are each module's position relative to the robot center, in meters is where they are physiclly on the robot. +X is forward, +Y is left. 
    //this need to change since we chamged the robot shape!!!!!
private static final Translation2d m_frontLeftLocation = new Translation2d(0.33, 0.469);
private static final Translation2d m_frontRightLocation = new Translation2d(0.33,-0.469);
private static final Translation2d m_backLeftLocation = new Translation2d(-0.33, 0.469);
private static final Translation2d m_backRightLocation = new Translation2d(-0.33, -0.469);

    // ID -  its if your looking at it from the back

 public static final SwerveModule m_frontRight = new SwerveModule(1, 2, 1, 10, -0.083984*360+180);
 public static final SwerveModule m_frontLeft = new SwerveModule(2, 4, 3, 11, -0.242432*360);
 public static final SwerveModule m_backLeft = new SwerveModule(3, 6, 5, 12,-0.369629*360);
 public static final SwerveModule m_backRight = new SwerveModule(4, 8, 7, 13,-0.420654*360+180);
  // It's a sensor that measures rotation. m_gyro.getRotation2d() returns the angle te robot is at now. Without it, the robot couldn't tell whether it has turned.
public static final AHRS m_gyro = new AHRS(NavXComType.kMXP_SPI);
 
//what each wheel need to do, baysiclly that each wheel needs to do smth else
public static final SwerveDriveKinematics m_kinematics =
       new SwerveDriveKinematics(
            m_frontLeftLocation, m_frontRightLocation, m_backLeftLocation, m_backRightLocation);

//Where the robot on the field - Starting at (0, 0)
     static final SwerveDriveOdometry m_odometry =
            new SwerveDriveOdometry(
                    m_kinematics,
                    m_gyro.getRotation2d(),
                    new SwerveModulePosition[] {
                            m_frontLeft.getPosition(),
                            m_frontRight.getPosition(),
                            m_backLeft.getPosition(),
                            m_backRight.getPosition()
                    });

}
