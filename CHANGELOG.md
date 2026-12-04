# Changelog

What changed in the robot code, newest first. Add an entry whenever you change how the robot works.

## 2026-12-04: Vision (PhotonVision) with a simulated camera

**What it does:** the robot code can now read AprilTags from PhotonVision cameras: which tag, where
it is in the picture, and where the robot is on the field. We don't have cameras yet, so the
simulator has one **fake camera** (`front_camera`) that sees the real field's tags.

**Try it:** Simulate Robot Code → Sim GUI → NetworkTables → **Vision → front_camera**.
Watch the camera at **http://localhost:1182**. Drive the pretend robot with the gamepad on port 1.
Full guide: [VISION.md](VISION.md).

**Added**
- `mechanisms/VisionMechanism.java`: reads the cameras (tag data for aiming, robot position for odometry)
- `mechanisms/VisionSim.java`: simulator-only fake coprocessor and cameras
- `constants/VisionConstants.java`: camera names, mounts (**placeholders**), trust/filter values, sim camera settings
- `vendordeps/photonlib.json` (Dev build `dev-v2027.0.0-alpha-2-90-g36248706`), `AprilTag.json`, `CameraServer.json`
- `VISION.md`: how vision works, simulator guide, real camera setup

**Changed**
- `Robot.java`: creates vision, calls `vision.update()` every loop, runs the vision sim in `simulationPeriodic()`
- `CODE-MAP.md`: new `#vision...` tags

**Still to do**
- Replace placeholder camera name/mount/specs in `VisionConstants` once we pick the cameras (`#camera-mount`, `#vision-sim`)
- Connect vision to the drivetrain once `DriveMechanism` exists (`#vision-to-drive` in VISION.md)
- Update PhotonLib when PhotonVision publishes a newer 2027 build

**Known issues**
- PhotonLib needs the **AprilTag** and **CameraServer** vendordeps on 2027 alpha-8, or it crashes. Don't remove them.
- In the simulator, an occasional "Watchdog not fed" warning comes from drawing the fake camera video.
  It's laptop-only. Set `SIM_DRAW_CAMERA_VIDEO = false` to stop it.
