package frc.robot.subsystems.swerve;

import com.ctre.phoenix6.configs.CANcoderConfiguration;
import com.ctre.phoenix6.configs.MotorOutputConfigs;
import com.ctre.phoenix6.configs.TalonFXConfiguration;
import com.ctre.phoenix6.hardware.CANcoder;
import com.ctre.phoenix6.hardware.TalonFX;
import com.ctre.phoenix6.signals.NeutralModeValue;
import com.ctre.phoenix6.sim.TalonFXSimState.MotorType;

import edu.wpi.first.math.controller.SimpleMotorFeedforward;
import edu.wpi.first.math.geometry.Rotation2d;
import edu.wpi.first.math.kinematics.SwerveModulePosition;
import edu.wpi.first.math.kinematics.SwerveModuleState;
import edu.wpi.first.units.Units;
import edu.wpi.first.units.measure.Angle;
import edu.wpi.first.units.measure.Distance;
import edu.wpi.first.wpilibj.smartdashboard.SmartDashboard;
import static com.ctre.phoenix6.signals.SensorDirectionValue.Clockwise_Positive;
public class swerveModule {
      public final int moduleNumber;

    private final TalonFX driveMotor;
//    private final SimpleMotorFeedforward driveFeedforward;

    private final SparkMax angleMotor;
   // the encoder mesures how much the motor has rotated
    private final RelativeEncoder angleEncoder;
   // moves the motor(wheel) until the encoder is in the right place
    private final SparkClosedLoopController anglePID;

    //another encoder that knows where the angle is even when the robot is off
    private final CANcoder canCoder;
   //wheels go forwards
    private final double canCoderOffsetDegrees;
    //  Remembers the last angle we told the wheel to point at. (It’s not final, so it changes over time.
    private Angle lastAngle;

    public void SwerveModule(int moduleNumber, int driveMotorID, int angleMotorID, int canCoderID, double canCoderOffsetDegrees) {
        this.moduleNumber = moduleNumber;

        driveMotor = new TalonFX(driveMotorID);
        SimpleMotorFeedforward driveFeedforward = new SimpleMotorFeedforward(SwerveConstants.DRIVE_KS, SwerveConstants.DRIVE_KV, SwerveConstants.DRIVE_KA);

        //change this since we changed it to a kraken
        angleMotor = new SparkMax(angleMotorID, MotorType.kBrushless);
       //built-in to the sparkmax
        angleEncoder = angleMotor.getEncoder();
        anglePID = angleMotor.getClosedLoopController();

       //knows if the wheel has turned or not
        canCoder = new CANcoder(canCoderID);
        this.canCoderOffsetDegrees = canCoderOffsetDegrees;

        configureDevices();
        /*Reads the wheel’s current angle and saves it as lastAngle
         * getState() returns the module’s current speed and angle,
         * .angle the angle that is already in there
         * .getMesured makes them =
         */
        lastAngle = getState().angle.getMeasure();

        //prints out to you the angle number
        SmartDashboard.putNumber("Module" + moduleNumber + " encoder", angleEncoder.getPosition());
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

            System.out.println("percentOutput=" + percentOutput);

            System.out.println(
                    " targetAngle=" + state.angle.getDegrees() +
                            " targetSpeed=" + state.speedMetersPerSecond
            );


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

        // angle= type anle=name math.abs=absolute state state= the state that its in speedMetersPerSecond=how fast wheel need go
        //the max speed with units *0.01 // this is a bool question
        Angle angle = Math.abs(state.speedMetersPerSecond) <= SwerveConstants.MAX_VELOCITY.in(Units.MetersPerSecond) * 0.01
              /*iftrue */  ? lastAngle //keep last angle
               /*if false */ : state.angle.getMeasure(); // makes the old angle type to the new angle type

        anglePID.setReference(angle.in(Units.Rotations), SparkMax.ControlType.kPosition); //basycly telling the sparkMax to turn until the encoder says is in the right spot
        lastAngle = angle; //saves this angle into the lastAngle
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

                //telling the wheel to spin where i told it to be
                 Rotation2d rot = Rotation2d.fromRotations(angleEncoder.getPosition());

        //Builds the answer object: speed as a plain number of meters per second, plus the direction rot, and hands it back.
    return new SwerveModuleState(distancePerSecond.in(Units.Meters), rot);
}

    public Angle getCanCoder() {
       // returns the absalute value of the canCoder where it curantly is at
        return canCoder.getAbsolutePosition().getValue();
    }

    public Rotation2d getAngle() {
      //Reads the steering encoder’s position.Wraps it in a Rotation2d and returns it.
        turn new Rotation2d(angleEncoder.getPosition());
    }

    public SwerveModulePosition getPosition() {

        Angle motorAngle = driveMotor.getPosition().getValue();
        var distance = SwerveConstants.kRotationToDistance.timesDivisor(motorAngle.div(SwerveConstants.DRIVE_GEAR_RATIO));
        Rotation2d rot = new Rotation2d(angleEncoder.getPosition());
        return new SwerveModulePosition((Distance) distance, rot); //tells it its a distance
    }

    private void configureDevices() {
        // Drive motor configuration.

        TalonFXConfiguration driveMotorConfig = new TalonFXConfiguration().withMotorOutput( //creates the motor then starts addint the output of it
                new MotorOutputConfigs() //A new bundle of settings about how the motor outputs power.
                        .withNeutralMode(NeutralModeValue.Brake) //no power to break it the motor just stops
                        .withInverted(Clockwise_Positive) // which way is forward for the motor

        );

        driveMotor.getConfigurator().apply(driveMotorConfig); //apllies the config to the motor

        driveMotor.setPosition(0); //sets the position to 0 and starts counting from when it starts to drive


        // Angle motor configuration.
        SparkMaxConfig angleConfig = new SparkMaxConfig();

        angleConfig
                .inverted(true) //flips forward and backward
                .idleMode(SparkBaseConfig.IdleMode.kBrake); //makes the moter stop spinning when there is no power on it

        angleConfig.encoder //setting fot config encoder
                .positionConversionFactor(SwerveConstants.STEER_GEAR_RATIO); //moter rotations into how many full circles the wheel’s pointing direction has turned
//                .velocityConversionFactor(SwerveConstants.ANGLE_RPM_TO_RADIANS_PER_SECOND);

      
            // starts the settings for the closed loop
        angleConfig.closedLoop
                .p(SwerveConstants.ANGLE_P)
                .i(SwerveConstants.ANGLE_I)
                .d(SwerveConstants.ANGLE_D)
                .positionWrappingEnabled(true)
                .positionWrappingMinInput(0)
                .positionWrappingMaxInput(1);

        angleMotor.configure(
                angleConfig,
                SparkBase.ResetMode.kResetSafeParameters,
                SparkBase.PersistMode.kPersistParameters
        );


        // CanCoder configuration.
        CANcoderConfiguration canCoderConfiguration = new CANcoderConfiguration();
        canCoderConfiguration.MagnetSensor.SensorDirection = SwerveConstants.CANCODER_INVERSION;

        canCoder.getConfigurator().apply(canCoderConfiguration);

        angleEncoder.setPosition(getCanCoder().minus(Units.Degrees.of(canCoderOffsetDegrees)).in(Units.Rotations));

    }
}
