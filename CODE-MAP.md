# Code Map: FRC 11131 (2027)

The code has signpost comments in it so you can always find **where to write** and **where to look when something breaks**.

## How to search
In VS Code press **Ctrl+Shift+F** (search all files) and type one of these:

| Search for | What it finds |
|---|---|
| `MAP:` | The top of every file, with what that file is for. Start here if you're lost. |
| `WRITE-HERE` | Every place you're expected to add code. |
| `DEBUG-CHECK` | Every place to look when the robot misbehaves, plus what to check. |
| `HANDS-OFF` | Code that must not be changed, and why. |
| `#drive-motors` (any tag) | Every comment about that one topic, in every file. |

## How the files connect
```
Main.java ──► Robot.java  (creates every mechanism + controller ONCE)
                 │
                 ├─► ExampleTeleop.java   buttons/sticks ──► commands   (driver mode)
                 ├─► ExampleAuto.java     commands with no driver       (auto mode)
                 │
                 ├─► mechanisms/   what each part of the robot can DO (motors, sensors, commands)
                 └─► constants/    the NUMBERS (CAN IDs, ports, sizes from CAD)
```
Every mechanism has a matching constants file: `DriveMechanism.java` ↔ `DriveConstants.java`.

## Tag index

| Tag | Where it lives | What goes there |
|---|---|---|
| `#drive-mechanism` | `Robot.java`, `mechanisms/ExampleMechanism.java` | Create `DriveMechanism.java`, then create it in Robot |
| `#drive-motors` | `mechanisms/DriveMechanism.java` *(you create it)* | The 4 REV SPARK motor controllers |
| `#drive-invert` | `DriveMechanism.java`, `DriveConstants.java` | Which motors spin "backwards" |
| `#mecanum` | `DriveMechanism.java` | WPILib `MecanumDrive` |
| `#gyro` | `DriveMechanism.java` | Gyro for field-oriented drive |
| `#gyro-reset` | `ExampleTeleop.java` | Button that re-zeros the gyro |
| `#odometry` | `DriveMechanism.java` | Tracking the robot's position on the field |
| `#drive-commands` | `DriveMechanism.java` | Drive / stop / reset commands |
| `#drive-constants` | `constants/ExampleConstants.java` | Create `DriveConstants.java` |
| `#drive-can-ids` | `DriveConstants.java` | CAN ID per motor (must match REV Hardware Client) |
| `#drive-geometry` | `DriveConstants.java` | Wheel size and positions from CAD |
| `#drive-teleop` | `ExampleTeleop.java` | Make the drivetrain follow the sticks |
| `#controller` | `Robot.java`, `DriverConstants.java`, `ExampleTeleop.java` | The gamepad and its port |
| `#driver-settings` | `DriverConstants.java` | Deadband, max speed |
| `#teleop` / `#auto` | `ExampleTeleop.java` / `ExampleAuto.java` | Button bindings / autonomous routines |
| `#telemetry` | `Robot.java` | Dashboard values, Field2d |
| `#sim` | `Robot.java` | Simulation-only code |
| `#new-mechanism` | `Robot.java`, `ExampleMechanism.java` | Adding intake, arm, etc. |
| `#commands` | `ExampleMechanism.java` | Checking whether a command is running |
| `#loop-overrun` | `Robot.java` | Robot code running too slowly |
| `#scheduler` / `#main` | `Robot.java` / `Main.java` | HANDS-OFF |
| `#vision` | `Robot.java`, `mechanisms/VisionMechanism.java` | PhotonVision cameras: AprilTag data and robot position. Full guide: `VISION.md` |
| `#camera-names` / `#camera-mount` | `constants/VisionConstants.java` | Camera names (must match the PhotonVision web page) and where each camera sits on the robot |
| `#vision-trust` / `#vision-filter` | `constants/VisionConstants.java` | How much to trust vision, and which readings to throw away |
| `#vision-telemetry` | `mechanisms/VisionMechanism.java` | Dashboard values under `Vision/<camera>/` and what they mean when vision misbehaves |
| `#vision-sim` | `Robot.java`, `mechanisms/VisionSim.java`, `constants/VisionConstants.java` | Fake cameras in the simulator, driven with the gamepad |
| `#vision-to-drive` | `Robot.java`, `VISION.md` | Feeding vision positions into the drivetrain once it exists |
| `#field-layout` / `#vision-read` | `VisionConstants.java` / `VisionMechanism.java` | HANDS-OFF |

**Rule for new files:** when you create a new file, copy the `MAP:`, `WRITE-HERE` and `DEBUG-CHECK` comments that belong to it, so search keeps working for the next student.

## Files outside `src/main/java`
- `vendordeps/`: vendor libraries. Add REVLib with **WPILib: Manage Vendor Libraries** in VS Code. Don't hand-edit these files.
  `photonlib.json` (vision) needs `AprilTag.json` and `CameraServer.json` next to it. Don't remove those two.
- `VISION.md`: how vision works, how to try it in the simulator, and how to set up the real cameras.
- `src/main/deploy/`: data files copied to the robot (for example auto paths).
- `.wpilib/wpilib_preferences.json`: team number (11131).
- `build.gradle`: build settings. Leave it alone unless a mentor says otherwise.
