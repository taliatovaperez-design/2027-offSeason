package frc.robot.subsystems.swerve;

import com.ctre.phoenix6.configs.CANcoderConfiguration;
import com.ctre.phoenix6.configs.MotorOutputConfigs;
import com.ctre.phoenix6.configs.TalonFXConfiguration;
import com.ctre.phoenix6.controls.PositionVoltage;
import com.ctre.phoenix6.hardware.CANcoder;
import com.ctre.phoenix6.hardware.TalonFX;
import com.ctre.phoenix6.signals.InvertedValue;
import com.ctre.phoenix6.signals.NeutralModeValue;

import edu.wpi.first.epilogue.Logged;
import edu.wpi.first.math.controller.SimpleMotorFeedforward;
import edu.wpi.first.math.geometry.Rotation2d;
import edu.wpi.first.math.kinematics.SwerveModulePosition;
import edu.wpi.first.math.kinematics.SwerveModuleState;
import edu.wpi.first.units.Units;
import edu.wpi.first.units.measure.Angle;
import edu.wpi.first.units.measure.Distance;
import edu.wpi.first.wpilibj.smartdashboard.SmartDashboard;

@Logged
public class SwerveModule{
      public final int moduleNumber;

    private final TalonFX driveMotor;
//    private final SimpleMotorFeedforward driveFeedforward;

    // the kraken has its own encoder built in, so we don't need a separate encoder object
    private final TalonFX angleMotor;
    // a "request" we send to the angle motor: "go to this position". we reuse the same one every loop
    private final PositionVoltage anglePositionRequest = new PositionVoltage(0);

    //another encoder that knows where the angle is even when the robot is off
    private final CANcoder canCoder;
   //wheels go forwards
    private final double canCoderOffsetDegrees;
    //  Remembers the last angle we told the wheel to point at. (It's not final, so it changes over time.
    private Rotation2d lastAngle;

    public SwerveModule(int moduleNumber, int driveMotorID, int angleMotorID, int canCoderID, double canCoderOffsetDegrees) {
        this.moduleNumber = moduleNumber;

        driveMotor = new TalonFX(driveMotorID);
        SimpleMotorFeedforward driveFeedforward = new SimpleMotorFeedforward(SwerveConstants.DRIVE_S, SwerveConstants.DRIVE_V, SwerveConstants.DRIVE_A);

        //change this since we changed it to a kraken
        angleMotor = new TalonFX(angleMotorID);

       //knows if the wheel has turned or not
        canCoder = new CANcoder(canCoderID);
        this.canCoderOffsetDegrees = canCoderOffsetDegrees;

        configureDevices();
        /*Reads the wheel's current angle and saves it as lastAngle
         * getState() returns the module's current speed and angle,
         * .angle the angle that is already in there (it's already a Rotation2d, so no conversion needed)
         */
        lastAngle = getState().angle;

        //prints out to you the angle number (in wheel rotations)
        SmartDashboard.putNumber("Module" + moduleNumber + " encoder", angleMotor.getPosition().getValueAsDouble());
        //
        SmartDashboard.putNumber("Module" + moduleNumber + " cancoder", getCanCoder().in(Units.Rotations));
    }

    public void setState(SwerveModuleState state, boolean isOpenLoop) {
        System.out.println(
                "setState angle=" +
                        state.angle.getDegrees() +
                        "speed=" +
                        state.speedMetersPerSecond
        );

        // optimize- finds the best way to get to the desired angle
        state.optimize(getState().angle);


        if (isOpenLoop) {
            double percentOutput =
                    state.speedMetersPerSecond
                            / SwerveConstants.MAX_VELOCITY.in(Units.MetersPerSecond);

            driveMotor.set(percentOutput);
        }// you a closed loop!!!!!!!!!!


//        } else {
//
//            double wheelRPS =
//                    state.speedMetersPerSecond
//                            / SwerveConstants.WHEEL_CIRCUMFERENCE_METERS;
//
//            double motorRPS =
//                    wheelRPS * SwerveConstants.DRIVE_GEAR_RATIO;
//
//            driveMotor.setControl(
//                    new VelocityVoltage(motorRPS)
//                            .withFeedForward(
//                                    driveFeedforward.calculate(state.speedMetersPerSecond)
//                            )
//            );
//        }

        // angle= type angle=name math.abs=absolute state state= the state that its in speedMetersPerSecond=how fast wheel need go
        //the max speed with units *0.01 // this is a bool question
        Rotation2d angle = Math.abs(state.speedMetersPerSecond) <= SwerveConstants.MAX_VELOCITY.in(Units.MetersPerSecond) * 0.01
              /*iftrue */  ? lastAngle //keep last angle
               /*if false */ : state.angle; // makes the old angle type to the new angle type

        // telling the kraken to turn until its encoder says the wheel is at this many rotations
        angleMotor.setControl(anglePositionRequest.withPosition(angle.getRotations()));
        lastAngle = angle; //saves this angle into the lastAngle
    }

public double getLastAngleDegrees(){
    return lastAngle.getDegrees();
}

public double getAngleDegrees(){
    return this.getAngle().getDegrees();
}

public SwerveModuleState getState() {
    //how many rotations perseconed
    Angle anglePerSecond = driveMotor.getVelocity() /*asks how fast its spinning */.getValue() /*rotations persocend */.times(Units.Second.one());

    //ver is telling java to figer out the type alone
    var distancePerSecond =
            SwerveConstants.kRotationToDistance
             //.timesDivisor(): multiplies the wheel rotations by distance-per-rotation, giving meters.
             // turning motor rotations into wheel rotations
                 .timesDivisor(anglePerSecond.div(SwerveConstants.DRIVE_GEAR_RATIO));

        // where the wheel is pointing right now
        Rotation2d rot = getAngle();

        //Builds the answer object: speed as a plain number of meters per second, plus the direction rot, and hands it back.
    return new SwerveModuleState(distancePerSecond.in(Units.Meters), rot);
}

    // sends live numbers to SmartDashboard every loop so you can see what each module thinks
    public void updateDashboard() {
        // the raw cancoder reading (in rotations) - use THIS number for the offset when the wheel points straight forward
        SmartDashboard.putNumber("Module" + moduleNumber + " cancoder", canCoder.getAbsolutePosition().getValueAsDouble());
        // the angle the code thinks the wheel is at (in degrees) - should be 0 when the wheel points forward
        SmartDashboard.putNumber("Module" + moduleNumber + " angle", getAngle().getDegrees());
    }

    public Angle getCanCoder() {
       // returns the absalute value of the canCoder where it curantly is at
        // waitForUpdate makes sure we get a REAL reading from the cancoder (up to 0.25 sec wait).
        // without it, right when the robot turns on we got an old/zero value, so the offset was calculated wrong
        return canCoder.getAbsolutePosition().waitForUpdate(0.25).getValue();
    }

    public Rotation2d getAngle() {
      // Reads the kraken's built-in encoder (already in wheel rotations because of SensorToMechanismRatio)
      // fromRotations because the number is in rotations, not radians
        return Rotation2d.fromRotations(angleMotor.getPosition().getValueAsDouble());
    }

    public SwerveModulePosition getPosition() {

        Angle motorAngle = driveMotor.getPosition().getValue();
        var distance = SwerveConstants.kRotationToDistance.timesDivisor(motorAngle.div(SwerveConstants.DRIVE_GEAR_RATIO));
        Rotation2d rot = getAngle();
        return new SwerveModulePosition((Distance) distance, rot); //tells it its a distance
    }

    private void configureDevices() {
        // Drive motor configuration.

        TalonFXConfiguration driveMotorConfig = new TalonFXConfiguration().withMotorOutput( //creates the motor then starts addint the output of it
                new MotorOutputConfigs() //A new bundle of settings about how the motor outputs power.
                        .withNeutralMode(NeutralModeValue.Brake) //no power to break it the motor just stops
                        .withInverted(InvertedValue.Clockwise_Positive) // which way is forward for the motor

        );

        driveMotor.getConfigurator().apply(driveMotorConfig); //apllies the config to the motor

        driveMotor.setPosition(0); //sets the position to 0 and starts counting from when it starts to drive


        // Angle motor configuration.
        TalonFXConfiguration angleConfig = new TalonFXConfiguration();

        angleConfig.MotorOutput.Inverted = InvertedValue.Clockwise_Positive; //flips forward and backward
        angleConfig.MotorOutput.NeutralMode = NeutralModeValue.Brake; //makes the moter stop spinning when there is no power on it

        // the motor turns 150/7 times for every 1 turn of the wheel's steering.
        // the kraken wants "motor rotations per wheel rotation", which is the flip of STEER_GEAR_RATIO (7/150)
        // after this, angleMotor.getPosition() gives WHEEL rotations instead of motor rotations
        angleConfig.Feedback.SensorToMechanismRatio = 1.0 / SwerveConstants.STEER_GEAR_RATIO;

        // PID settings for the closed loop (slot 0 is the default slot PositionVoltage uses)
        angleConfig.Slot0.kP = SwerveConstants.ANGLE_P;
        angleConfig.Slot0.kI = SwerveConstants.ANGLE_I;
        angleConfig.Slot0.kD = SwerveConstants.ANGLE_D;

        // position wrapping: 0.95 rotations and 0.05 rotations are right next to each other,
        // so the wheel takes the short way around instead of spinning almost a full circle
        angleConfig.ClosedLoopGeneral.ContinuousWrap = true;

        angleMotor.getConfigurator().apply(angleConfig); //apllies the config to the motor


        // CanCoder configuration.
        CANcoderConfiguration canCoderConfiguration = new CANcoderConfiguration();
        canCoderConfiguration.MagnetSensor.SensorDirection = SwerveConstants.CANCODER_INVERSION;

        canCoder.getConfigurator().apply(canCoderConfiguration);

        // the kraken's encoder starts at 0 when the robot turns on, so we tell it where the wheel really is
        // using the cancoder (which remembers its angle even when the robot is off)
        angleMotor.setPosition(getCanCoder().minus(Units.Degrees.of(canCoderOffsetDegrees)).in(Units.Rotations));

    }
}
