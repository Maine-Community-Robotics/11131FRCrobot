// Copyright (c) FIRST and other WPILib contributors.
// Open Source Software; you can modify and/or share it under the terms of
// the WPILib BSD license file in the root directory of this project.

// MAP: Main.java -- the program's "on switch". Java starts here, and this file immediately
//      hands control to Robot.java. Nothing about OUR robot lives in this file.
//
// HANDS-OFF #main
//      Do not write robot code here. If a build error points at this file, the real mistake is
//      almost always in Robot.java (for example, Robot no longer compiles), not here.

package first;

import org.wpilib.framework.RobotBase;

/**
 * Do NOT add any static variables to this class, or any initialization at all. Unless you know what
 * you are doing, do not modify this file except to change the parameter class to the startRobot
 * call.
 */
public final class Main {
  private Main() {}

  /**
   * Main initialization function. Do not perform any initialization here.
   *
   * <p>If you change your main robot class, change the parameter type.
   */
  public static void main(String... args) {
    RobotBase.startRobot(first.robot.Robot::new);
  }
}
