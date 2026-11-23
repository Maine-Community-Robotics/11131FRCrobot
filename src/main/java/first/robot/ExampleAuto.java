// Copyright (c) FIRST and other WPILib contributors.
// Open Source Software; you can modify and/or share it under the terms of
// the WPILib BSD license file in the root directory of this project.

// MAP: ExampleAuto.java -- an AUTONOMOUS mode (no driver). The "@Autonomous" tag makes it show up
//      as an auto choice in the Driver Station. Make ONE file per auto routine
//      (e.g. DriveForwardAuto.java, ScoreAndLeaveAuto.java) by copying this one.

package first.robot;

import org.wpilib.opmode.Autonomous;
import org.wpilib.opmode.OpMode;

@Autonomous
public class ExampleAuto implements OpMode {
  public ExampleAuto(Robot robot) {
    // WRITE-HERE #auto
    //      Start the auto's commands here, or with triggers like the example below. A first
    //      mecanum auto: "drive forward 2 meters, then stop" using the drive mechanism.
    //
    // DEBUG-CHECK #auto
    //      Auto does nothing? 1) Was THIS auto selected in the Driver Station before enabling?
    //      2) The example below waits for exampleCondition, which is ALWAYS false
    //         (see mechanisms/ExampleMechanism.java), so this example never runs anything.
    robot.exampleMechanism.exampleCondition.whileTrue(robot.exampleMechanism.exampleCommand());
  }
}
