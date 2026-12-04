// Copyright (c) FIRST and other WPILib contributors.
// Open Source Software; you can modify and/or share it under the terms of
// the WPILib BSD license file in the root directory of this project.

// MAP: Robot.java -- the robot's "parts list". Every mechanism (drivetrain, intake, ...) and every
//      controller is created ONCE here. Teleop and Auto modes receive this Robot object and use
//      the parts stored on it (robot.drive, robot.driverController, ...).
//
//      How the pieces connect:
//        Main.java -> Robot.java (creates parts) -> ExampleTeleop / ExampleAuto (use the parts)
//                         |
//                         +-> mechanisms/*.java  (what each part can DO)
//                         +-> constants/*.java   (the numbers: ports, IDs, sizes)

package first.robot;

import org.wpilib.command3.Scheduler;
import org.wpilib.command3.button.CommandGamepad;
import org.wpilib.framework.OpModeRobot;
import org.wpilib.framework.RobotBase;
import first.robot.constants.DriverConstants;
import first.robot.mechanisms.ExampleMechanism;
import first.robot.mechanisms.VisionMechanism;
import first.robot.mechanisms.VisionSim;

public class Robot extends OpModeRobot {
  // WRITE-HERE #drive-mechanism
  //      Create the mecanum drivetrain here, next to the example, once
  //      mechanisms/DriveMechanism.java exists. One line, same pattern as the example below:
  //        final DriveMechanism drive = new DriveMechanism();
  //
  // WRITE-HERE #new-mechanism
  //      Every future mechanism from the CAD (intake, arm, shooter...) gets ONE line here too.
  final ExampleMechanism exampleMechanism = new ExampleMechanism();

  // #vision: the PhotonVision cameras. Camera names and mounts live in constants/VisionConstants.
  //      Full guide: VISION.md. Once DriveMechanism exists, connect them in the constructor below
  //      with: vision.setPoseListener(drive::addVisionMeasurement);   (#vision-to-drive)
  final VisionMechanism vision = new VisionMechanism();

  // #vision-sim: fake cameras for the simulator. Stays null on the real robot.
  private final VisionSim visionSim = RobotBase.isSimulation() ? new VisionSim(vision) : null;

  // WRITE-HERE #controller
  //      The driver's gamepad. The port number lives in constants/DriverConstants.java.
  //      Rename "exampleController" to "driverController" when you start real code.
  // DEBUG-CHECK #controller
  //      Robot ignores the sticks? Check the port in DriverConstants matches the slot the
  //      controller is in (Driver Station, or the "Joysticks" panel in the simulator).
  final CommandGamepad exampleController =
      new CommandGamepad(DriverConstants.DRIVER_CONTROLLER_PORT);

  public Robot() {
    // WRITE-HERE #telemetry
    //      One-time setup for dashboards, e.g. putting a Field2d
    //      (org.wpilib.smartdashboard.Field2d) on the dashboard so you can watch the robot drive
    //      around the field in the simulator.
  }

  @Override
  public void robotPeriodic() {
    // HANDS-OFF #scheduler
    //      This line runs every command, about 50 times per second, in EVERY mode. If you delete
    //      it, no command will ever run, and the robot will just sit there with no error.
    Scheduler.getDefault().run();

    // #vision: read the newest camera frames every loop. Keep it right after the scheduler.
    vision.update();

    // WRITE-HERE #telemetry
    //      Values you want to watch ALL the time (gyro angle, battery voltage) can be sent here.
    // DEBUG-CHECK #loop-overrun
    //      Never put slow code (sleep, long loops, file reading) in a periodic method. If the
    //      console prints a loop overrun warning, look here and in each mechanism's commands.
  }

  // WRITE-HERE #sim
  //      Simulation-only code goes in a method you add here:
  //        @Override
  //        public void simulationPeriodic() { ... }
  //      It runs ONLY on the laptop simulator, never on the real robot. It's where you'd fake
  //      what the hardware would do (for example, turning the simulated gyro as the robot spins).
  @Override
  public void simulationPeriodic() {
    // #vision-sim: drive the PRETEND robot with the gamepad so the fake cameras see different tags.
    //      Gamepad Y is NEGATIVE when pushed forward, and X is POSITIVE when pushed right, so both
    //      get a minus sign to become "forward +" and "left +".
    //      Once DriveMechanism exists, replace this with: visionSim.update(drive.getSimPose());
    visionSim.update(
        -exampleController.getLeftY(), -exampleController.getLeftX(), -exampleController.getRightX());
  }
}
