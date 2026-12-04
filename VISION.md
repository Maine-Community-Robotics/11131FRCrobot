# Vision (PhotonVision + AprilTags)

How the robot sees AprilTags, how to try it in the **simulator** with no cameras, and how to
set up the real cameras when we get them.

| File | What it's for |
|---|---|
| `constants/VisionConstants.java` | Camera **names**, where each camera is **mounted**, how much to **trust** vision, simulator camera settings |
| `mechanisms/VisionMechanism.java` | Reads the cameras. Gives tag data for **aiming** and robot position for **odometry**. Same code on robot and in sim. |
| `mechanisms/VisionSim.java` | **Simulator only.** Pretends to be the PhotonVision coprocessor and its cameras. |
| `Robot.java` | Creates vision (`#vision`), calls `vision.update()` every loop, runs the sim (`#vision-sim`) |
| `vendordeps/photonlib.json`, `AprilTag.json`, `CameraServer.json` | The libraries. PhotonLib **needs both** WPILib ones on 2027 alpha-8. |

```
REAL ROBOT:  camera --USB--> coprocessor (PhotonVision finds tags) --network--> VisionMechanism
SIMULATOR:   VisionSim (fake cameras + the field's real tag positions) --network--> VisionMechanism
                                                                                   |
                       getBestTarget / getYawToTagDegrees  <-- for AIMING ---------+
                       PoseListener -> drivetrain pose estimator  <-- WHERE AM I --+
```

---

## 1. Try it in the simulator (no cameras needed)

1. **WPILib: Simulate Robot Code** (Ctrl+Shift+P). Pick **Sim GUI**.
2. There's one placeholder camera, `front_camera`: 10 in forward of center, 8 in up, tilted 15 deg up.
   The pretend robot **starts 2.5 m in front of tag 1, facing it**, so there's data right away.

### See the numbers
In the Sim GUI, open **NetworkTables** (top menu) and expand **Vision → front_camera**:

| Value | Meaning |
|---|---|
| `Connected` | Robot code is hearing from the (fake) camera |
| `Has Target` / `Tag Count` | Sees any tags / how many |
| `Best Tag/ID` | Tag number (-1 = none) |
| `Best Tag/Yaw (deg, right +)` | Left/right of center. **PhotonVision: RIGHT is positive.** |
| `Best Tag/Pitch (deg, up +)` | Above/below center |
| `Best Tag/Area (%)` | How much of the picture the tag fills (bigger = closer) |
| `Best Tag/Distance (m)` | Straight-line distance camera → tag |
| `Best Tag/Ambiguity` | 0 = sure, near 1 = unsure. Single-tag poses above 0.2 are ignored. |
| `Has Robot Pose` / `Robot Pose` | Vision's guess of where the robot is |

### See the field
Open **NetworkTables → VisionSystemSim-main → Sim Field** as a **Field2d** view:
- `Robot` = where the pretend robot really is
- `Vision Estimate front_camera` = where vision **thinks** it is. These two should sit on top of each other.
- `visibleTargetPoses` = tags the camera can see right now

### Watch the camera
While the sim runs, open in a web browser:
- **http://localhost:1182** = **processed** view: tags outlined and numbered, like the PhotonVision page
- **http://localhost:1181** = raw view (a wireframe drawing of the field)

### Move the pretend robot
There's no drivetrain yet, so in the simulator the **gamepad on port 1** drives a pretend robot.
Movement is **field-relative**: stick forward = toward the far wall.
- **Left stick** = move, **right stick X** = turn.
- No gamepad? In the Sim GUI, drag **Keyboard 0** from *System Joysticks* into **slot 1** of
  *Joysticks*. Then **WASD** = left stick and **E/R** = right stick X (shown under the keyboard settings).
- Move it so tags leave the picture and watch `Has Target` go false. Get close or far and watch `Area` change.

### "Watchdog not fed" warnings in the sim
Drawing the fake video is slow and sometimes makes a sim loop take 30–45 ms instead of 20.
That's fine on a laptop and **doesn't happen on the real robot**. To make it quieter, set
`SIM_DRAW_CAMERA_VIDEO = false` in `VisionConstants` (you lose the browser video, but the numbers still work).

---

## 2. Real cameras: coprocessor setup

1. Flash **PhotonVision** onto the coprocessor (Orange Pi 5, Raspberry Pi 4/5, ...) with that board's
   image from the PhotonVision releases page (docs.photonvision.org → Installation).
2. Wire it to the robot network and give it regulated power.
3. Open **http://photonvision.local:5800** (or its IP, port 5800).
4. **Settings**: team number **11131**.
5. **Cameras**: name each camera. **The name must match `VisionConstants.CAMERAS` exactly.**
6. Pipeline type **AprilTag**, family **36h11**. On the Output tab, tick **Do Multi-Target Estimation**.
7. **Calibrate** each camera at the resolution you'll use in matches. Without it there's no 3D position, only yaw/pitch/area.
8. Hold up a tag and check that it's outlined in the video.

Then set the `SIM_` numbers in `VisionConstants` to match the real camera (resolution, FOV, FPS),
so the simulator shows what the robot will actually see.

## 3. Measure the camera mounts (`#camera-mount`)
From the **center of the robot at floor height** (CAD is best), in `VisionConstants.CAMERAS`:
x = forward, y = **left**, z = up (meters); roll, pitch (**tilted UP = negative**), yaw (left = positive).
A wrong sign here is the #1 vision bug. In the sim, `Vision Estimate` drifts away from `Robot`.

**Test it in the sim:** put the real mount numbers in, run the sim, and check that `Vision Estimate`
stays on top of `Robot` while you drive around.

## 4. When DriveMechanism exists (`#vision-to-drive`)
1. Use a **pose estimator** instead of plain odometry: `MecanumDrivePoseEstimator` (`org.wpilib.math.estimator`).
2. Give `DriveMechanism`:
   ```java
   public void addVisionMeasurement(Pose2d pose, double timestampSeconds, Matrix<N3, N1> stdDevs) {
     poseEstimator.addVisionMeasurement(pose, timestampSeconds, stdDevs);
   }
   ```
3. In `Robot`'s constructor: `vision.setPoseListener(drive::addVisionMeasurement);`
4. In `Robot.simulationPeriodic()`, replace the gamepad line with `visionSim.update(drive.getSimPose());`,
   so the fake cameras ride on the simulated drivetrain.

## 5. Using tag data for aiming
```java
// e.g. inside a "face tag 7" drive command's loop. Camera 0 = first camera in VisionConstants.CAMERAS.
vision.getYawToTagDegrees(0, 7).ifPresent(yawDeg -> {   // WPILib direction: LEFT = positive
  double turn = yawDeg * 0.02;                           // simple P control; tune the 0.02
  // ...drive with this turn value
});
```

---

## Library notes (2027 alpha-8)
- PhotonLib is the **Dev** build `dev-v2027.0.0-alpha-2-90-g36248706` from PhotonVision's GitHub
  Dev release (there's no official 2027 release yet).
- On alpha-8, PhotonLib crashes unless WPILib's **AprilTag** and **CameraServer** vendordeps are also
  installed (PhotonVision issue #2672). We have both, and it runs.
- To update: **WPILib: Manage Vendor Libraries → Check for updates**, or install a newer
  Dev JSON over the old one. Keep AprilTag and CameraServer installed.
