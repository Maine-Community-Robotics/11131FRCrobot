// Copyright (c) FIRST and other WPILib contributors.
// Open Source Software; you can modify and/or share it under the terms of
// the WPILib BSD license file in the root directory of this project.

// MAP: mechanisms/ExampleMechanism.java -- a TEMPLATE for one physical part of the robot.
//      A mechanism OWNS its hardware (motors, sensors) and offers COMMANDS (things it can do).
//      Only one command can use a mechanism at a time, so two commands can never fight over the
//      same motors.
//
// WRITE-HERE #drive-mechanism
//      Copy this file to mechanisms/DriveMechanism.java (rename the class to DriveMechanism).
//      That new file is where ALL mecanum drivetrain code lives:
//        #drive-motors   the 4 REV SPARK motor controllers (front-left, front-right,
//                        back-left, back-right), using CAN IDs from constants/DriveConstants.java
//        #drive-invert   motor inversions (one side's motors usually spin "backwards")
//        #mecanum        a WPILib MecanumDrive (org.wpilib.drive.MecanumDrive) built from the
//                        four motors
//        #gyro           the gyro for field-oriented driving. The SystemCore has one built in:
//                        org.wpilib.hardware.imu.OnboardIMU
//        #odometry       MecanumDriveOdometry (org.wpilib.math.kinematics), which tracks where
//                        the robot is on the field
//        #drive-commands commands such as "drive with joysticks", "stop", "reset gyro"
//      Put the same "#tag" comments in DriveMechanism.java so searching still finds them.
//
// WRITE-HERE #new-mechanism
//      Every other part of the robot in the CAD (intake, arm, ...) gets its own copy of this file.
//
// DEBUG-CHECK #mecanum
//      Mecanum symptoms and where to look:
//        - drives forward but spins or curves:    one motor's inversion is wrong (#drive-invert)
//        - strafing goes diagonal / wrong way:    front and back motors swapped (#drive-motors),
//                                                 or a CAN ID mismatch (#drive-can-ids)
//        - stick forward drives the robot BACKWARD: the gamepad Y axis is NEGATIVE when pushed
//                                                 forward, so the stick value needs a minus sign
//        - field-oriented goes the wrong way after turning: the gyro angle direction is
//                                                 reversed (#gyro)
//      WPILib's convention: X = forward, Y = LEFT, rotation = counter-clockwise is positive.

package first.robot.mechanisms;

import org.wpilib.command3.Command;
import org.wpilib.command3.Mechanism;
import org.wpilib.command3.Trigger;

/** An example class demonstrating basic use of mechanisms and commands. */
public class ExampleMechanism implements Mechanism {
  // A Trigger is a true/false condition that can start or stop commands. This one is always false.
  public final Trigger exampleCondition = new Trigger(() -> false);

  /**
   * An example command that requires this mechanism. Only one command that requires this mechanism
   * may run at a time - if a command is already running, this command will interrupt it.
   *
   * <p>This example runs indefinitely and prints a message every time it executes.
   *
   * @return An example command.
   */
  public Command exampleCommand() {
    // HOW A COMMAND RUNS: everything inside run(...) is one command. coroutine.yield() means
    //      "pause here until the next loop (about 20 ms)". A while(true) loop WITHOUT yield()
    //      would freeze the whole robot.
    // DEBUG-CHECK #commands
    //      Is your command actually running? Add a println like the one below and watch the
    //      console (the simulator's terminal, or the Driver Station console on the real robot).
    //      The name given to .named(...) is what dashboards show for this command.
    return run(coroutine -> {
          int runCount = 0;
          while (true) {
            runCount++;
            System.out.println("Example command run #" + runCount);
            coroutine.yield();
          }
        })
        .named("Example Command");
  }
}
