// MAP: mechanisms/VisionSim.java -- SIMULATOR ONLY. Pretends to be the PhotonVision coprocessor
//      and its cameras, so VisionMechanism gets realistic tag data on a laptop with no hardware.
//
//      How it works:
//        1. It knows where every AprilTag is on the field (VisionConstants.FIELD_TAGS).
//        2. It knows where the (pretend) robot is, and where each camera is mounted on it.
//        3. Every loop it works out which tags each fake camera could see, and sends that to
//           VisionMechanism over the network, exactly like the real coprocessor would.
//
//      Until we have a drivetrain, the "pretend robot" is driven by the gamepad in the simulator
//      (left stick = move, right stick X = turn), and it moves FIELD-relative. Once
//      DriveMechanism exists, give update() the drivetrain's simulated pose instead (#vision-sim).
//
//      Robot.java only creates this in the simulator. It is never created on the real robot.
//      Full guide (what to open in the simulator, how to watch the fake camera): VISION.md

package first.robot.mechanisms;

import first.robot.constants.VisionConstants;
import org.photonvision.simulation.PhotonCameraSim;
import org.photonvision.simulation.SimCameraProperties;
import org.photonvision.simulation.VisionSystemSim;
import org.wpilib.fields.FieldTag;
import org.wpilib.math.geometry.Pose2d;
import org.wpilib.math.geometry.Rotation2d;
import org.wpilib.math.geometry.Translation2d;
import org.wpilib.math.util.MathUtil;

public class VisionSim {
  /** Seconds per robot loop (the robot runs about 50 times per second). */
  private static final double LOOP_SECONDS = 0.02;

  /** Stick values smaller than this are treated as zero, so the pretend robot doesn't drift. */
  private static final double STICK_DEADBAND = 0.1;

  /** The fake "coprocessor": holds the field's tags and all the fake cameras. */
  private final VisionSystemSim visionSystem = new VisionSystemSim("main");

  private final VisionMechanism vision;

  /** Where the pretend robot is right now. */
  private Pose2d robotPose;

  public VisionSim(VisionMechanism vision) {
    this.vision = vision;

    // Put every AprilTag from this year's field into the simulated world.
    visionSystem.addAprilTags(VisionConstants.FIELD_TAGS);

    // Make one fake camera for every real camera listed in VisionConstants.CAMERAS.
    for (int i = 0; i < vision.getCameraCount(); i++) {
      PhotonCameraSim cameraSim = new PhotonCameraSim(vision.getPhotonCamera(i), cameraProperties());

      // Fake video streams you can watch in a web browser (see VISION.md, "Watch the camera").
      cameraSim.enableRawStream(VisionConstants.SIM_DRAW_CAMERA_VIDEO);
      cameraSim.enableProcessedStream(VisionConstants.SIM_DRAW_CAMERA_VIDEO);
      cameraSim.enableDrawWireframe(VisionConstants.SIM_DRAW_CAMERA_VIDEO);

      visionSystem.addCamera(cameraSim, VisionConstants.CAMERAS[i].robotToCamera());
    }

    // Start the pretend robot somewhere useful: facing a tag, so you see data right away.
    robotPose = startingPose();
    visionSystem.resetRobotPose(robotPose);
  }

  /**
   * Call once per loop from Robot.simulationPeriodic(). Moves the pretend robot with the sticks,
   * then lets the fake cameras "take a picture" from where it is.
   *
   * @param forward stick forward/back, -1 to 1, FORWARD positive (field +X, away from blue wall)
   * @param left stick left/right, -1 to 1, LEFT positive (field +Y)
   * @param turn turn stick, -1 to 1, counter-clockwise (left) positive
   */
  public void update(double forward, double left, double turn) {
    double speed = VisionConstants.SIM_DRIVE_SPEED_MPS * LOOP_SECONDS;
    double turnRadians = Math.toRadians(VisionConstants.SIM_TURN_SPEED_DEG_PER_SEC) * LOOP_SECONDS;

    robotPose =
        new Pose2d(
            robotPose
                .getTranslation()
                .plus(
                    new Translation2d(
                        MathUtil.applyDeadband(forward, STICK_DEADBAND) * speed,
                        MathUtil.applyDeadband(left, STICK_DEADBAND) * speed)),
            robotPose
                .getRotation()
                .plus(new Rotation2d(MathUtil.applyDeadband(turn, STICK_DEADBAND) * turnRadians)));

    update(robotPose);

    // Draw what vision THINKS the robot's position is next to the real (pretend) robot. If the two
    // robots on the field drift apart, the camera mount numbers (#camera-mount) are wrong.
    for (int i = 0; i < vision.getCameraCount(); i++) {
      String name = "Vision Estimate " + VisionConstants.CAMERAS[i].name();
      vision
          .getLatestRobotPose(i)
          .ifPresentOrElse(
              pose -> visionSystem.getDebugField().getObject(name).setPose(pose),
              () -> visionSystem.getDebugField().getObject(name).setPoses());
    }
  }

  /**
   * WRITE-HERE #vision-sim: once DriveMechanism has a simulated pose, Robot.java should call THIS
   * instead of update(forward, left, turn), passing the drivetrain's pose.
   */
  public void update(Pose2d simulatedRobotPose) {
    robotPose = simulatedRobotPose;
    visionSystem.update(simulatedRobotPose);
  }

  /** The fake camera's lens and timing, from VisionConstants (#vision-sim). */
  private static SimCameraProperties cameraProperties() {
    SimCameraProperties props = new SimCameraProperties();
    props.setCalibration(
        VisionConstants.SIM_RES_WIDTH,
        VisionConstants.SIM_RES_HEIGHT,
        Rotation2d.fromDegrees(VisionConstants.SIM_FOV_DIAGONAL_DEG));
    props.setCalibError(
        VisionConstants.SIM_CALIB_ERROR_PX, VisionConstants.SIM_CALIB_ERROR_STD_DEV_PX);
    props.setFPS(VisionConstants.SIM_FPS);
    props.setAvgLatencyMs(VisionConstants.SIM_LATENCY_MS);
    props.setLatencyStdDevMs(VisionConstants.SIM_LATENCY_STD_DEV_MS);
    return props;
  }

  /**
   * 2.5 m straight out in front of the lowest-numbered tag on the field, turned to face it. Works
   * for any year's field, so it never needs changing.
   */
  private static Pose2d startingPose() {
    FieldTag firstTag = null;
    for (FieldTag tag : VisionConstants.FIELD_TAGS.getTags()) {
      if (firstTag == null || tag.getID() < firstTag.getID()) {
        firstTag = tag;
      }
    }
    if (firstTag == null) {
      return new Pose2d(); // a field with no tags: just start in the corner
    }

    Pose2d tagPose = firstTag.getPose().toPose2d();
    // A tag's pose points OUT of the tag's face, so "in front" is along the tag's own heading.
    Translation2d inFront =
        tagPose.getTranslation().plus(new Translation2d(2.5, tagPose.getRotation()));
    return new Pose2d(inFront, tagPose.getRotation().plus(Rotation2d.k180deg));
  }
}
