// Copyright (c) FIRST and other WPILib contributors.
// Open Source Software; you can modify and/or share it under the terms of
// the WPILib BSD license file in the root directory of this project.

// MAP: constants/DriverConstants.java -- settings for the HUMAN side: controller ports, joystick
//      deadband, speed limits. Changing a number here changes it everywhere it's used.

package first.robot.constants;

public final class DriverConstants {
  // DEBUG-CHECK #controller
  //      Must match the controller's slot in the Driver Station or simulator "Joysticks" list.
  public static final int DRIVER_CONTROLLER_PORT = 1;

  // WRITE-HERE #driver-settings
  //      Add driver tuning values here, for example:
  //        STICK_DEADBAND  (ignore tiny stick drift, e.g. 0.1)
  //        MAX_DRIVE_SPEED (0.0 to 1.0, lower for practice drivers)
  //        an operator/second-driver controller port, if the team uses two drivers
}
