// Copyright (c) FIRST and other WPILib contributors.
// Open Source Software; you can modify and/or share it under the terms of
// the WPILib BSD license file in the root directory of this project.

// MAP: constants/ExampleConstants.java -- a TEMPLATE for a mechanism's numbers. Each mechanism
//      gets a matching constants file: ExampleMechanism <-> ExampleConstants,
//      DriveMechanism <-> DriveConstants.
//
// WRITE-HERE #drive-constants
//      Copy this file to constants/DriveConstants.java. Fill it in FROM THE CAD and the wiring:
//        #drive-can-ids  CAN ID of each SPARK (front-left, front-right, back-left, back-right).
//                        The ID set in REV Hardware Client must match the number here.
//        #drive-invert   true/false per motor: which motors are mounted "backwards"
//        #drive-geometry wheel diameter, and each wheel's position from the robot's center
//                        (meters, measured in CAD). Odometry needs these.
//        gear ratio      motor turns per wheel turn (from the gearbox in CAD)
//
// DEBUG-CHECK #drive-can-ids
//      Wrong wheel moves, or a "CAN device not found" error? Compare the IDs here to the labels on
//      the robot and to REV Hardware Client. Two devices with the SAME ID is a classic bug.

package first.robot.constants;

import first.robot.mechanisms.ExampleMechanism;

/** Constants for the {@link ExampleMechanism}. */
public final class ExampleConstants {}
