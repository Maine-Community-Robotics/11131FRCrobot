// Copyright (c) FIRST and other WPILib contributors.
// Open Source Software; you can modify and/or share it under the terms of
// the WPILib BSD license file in the root directory of this project.

// MAP: ExampleTeleop.java -- a TELEOP (driver-controlled) mode. The "@Teleop" tag below makes it
//      show up as a choice in the Driver Station. The constructor runs when the mode is selected.
//      This is where we connect BUTTONS/STICKS -> COMMANDS. It should NOT talk to motors
//      directly; it asks the mechanisms (robot.drive, ...) to do things.
//
//      Tip: copy this file to make more teleop modes (e.g. a slow "PracticeTeleop" for new drivers).

package first.robot;

import org.wpilib.opmode.OpMode;
import org.wpilib.opmode.Teleop;

@Teleop
public class ExampleTeleop implements OpMode {
  public ExampleTeleop(Robot robot) {
    // WRITE-HERE #teleop
    //      Button bindings go here, the same way as the example line below:
    //        robot.<controller>.<button>().<when>(robot.<mechanism>.<command>());
    //
    // WRITE-HERE #drive-teleop
    //      Make the drivetrain follow the sticks: give the drive mechanism a command that reads
    //      the left stick (move/strafe) and the right stick X (turn) every loop.
    //
    // WRITE-HERE #gyro-reset
    //      Bind one button to "reset the gyro", so the driver can re-zero field-oriented "forward"
    //      if the robot gets bumped during a match.
    //
    // DEBUG-CHECK #controller
    //      A button does nothing? 1) Is this the teleop mode selected in the Driver Station?
    //      2) Is the robot ENABLED? 3) Are you pressing the button you bound (rightStick() is the
    //      stick CLICK, not moving the stick)?
    robot.exampleController.rightStick().whileTrue(robot.exampleMechanism.exampleCommand());
  }

  // WRITE-HERE #teleop
  //      Optional. Add "public void periodic() { ... }" to run code every loop while this mode is
  //      enabled, or "start()" / "end()" for code that runs once when the mode begins or ends.
}
