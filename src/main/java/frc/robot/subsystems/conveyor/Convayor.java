package frc.robot.subsystems.conveyor;

import edu.wpi.first.wpilibj2.command.SubsystemBase;

public class Convayor extends SubsystemBase{

public static void conveyorSetSpeed(double conveyorSpeed){
  ConveyorConstants.mainConveyorMotor.set(conveyorSpeed); 
}   //function that sets the speed of the mainConveyorMotor to the speed i will set for it in the parameters
}

