// MAP: mechanisms/VisionMechanism.java -- reads what the PhotonVision cameras see and turns it
//      into numbers the rest of the robot can use:
//        1) "Is there a tag? Which one? How far left/right is it?"  -> for AIMING at a tag
//        2) "Where is the robot on the field?"                      -> for the drivetrain's
//                                                                       position tracker (#odometry)
//
//      How the data flows:
//        camera -> PhotonVision coprocessor (finds tags) -> network -> THIS FILE -> drive / teleop
//
//      Unlike other mechanisms this one has NO motors, so it doesn't need to "own" anything and
//      offers no commands. Robot.java calls update() once every loop, and anyone can read from it.
//
//      This file works the SAME on the real robot and in the simulator. In the simulator,
//      VisionSim.java pretends to be the PhotonVision coprocessor, so this file can't tell the
//      difference. Full guide: VISION.md in the project folder.

package first.robot.mechanisms;

import first.robot.constants.VisionConstants;
import first.robot.constants.VisionConstants.CameraConfig;
import java.util.List;
import java.util.Optional;
import org.photonvision.EstimatedRobotPose;
import org.photonvision.PhotonCamera;
import org.photonvision.PhotonPoseEstimator;
import org.photonvision.targeting.PhotonPipelineResult;
import org.photonvision.targeting.PhotonTrackedTarget;
import org.wpilib.math.geometry.Pose2d;
import org.wpilib.math.geometry.Pose3d;
import org.wpilib.math.linalg.Matrix;
import org.wpilib.math.numbers.N1;
import org.wpilib.math.numbers.N3;
import org.wpilib.telemetry.Telemetry;

public class VisionMechanism {

  /**
   * Something that wants vision position updates. In practice this is the drivetrain's pose
   * estimator: {@code drive::addVisionMeasurement}. See #vision-to-drive in README.md.
   */
  @FunctionalInterface
  public interface PoseListener {
    /**
     * @param robotPose where vision thinks the robot is (meters / radians, blue-alliance origin)
     * @param timestampSeconds WHEN the camera took the picture (not "now": the picture is a few
     *     milliseconds old by the time it arrives, and the pose estimator corrects for that)
     * @param stdDevs how much to trust it, (x, y, heading). Bigger = trust less.
     */
    void accept(Pose2d robotPose, double timestampSeconds, Matrix<N3, N1> stdDevs);
  }

  /** Everything we keep about ONE camera. */
  private static final class Camera {
    final PhotonCamera camera;
    final PhotonPoseEstimator estimator;
    /** The newest frame from this camera. Starts empty ("saw nothing") until a frame arrives. */
    PhotonPipelineResult latest = new PhotonPipelineResult();
    /** The newest robot position this camera produced that passed #vision-filter. */
    Optional<Pose2d> latestPose = Optional.empty();

    Camera(CameraConfig config) {
      camera = new PhotonCamera(config.name());
      estimator = new PhotonPoseEstimator(VisionConstants.FIELD_TAGS, config.robotToCamera());
    }
  }

  private final Camera[] cameras;
  private PoseListener poseListener = (pose, time, stdDevs) -> {}; // does nothing until set

  public VisionMechanism() {
    cameras = new Camera[VisionConstants.CAMERAS.length];
    for (int i = 0; i < cameras.length; i++) {
      cameras[i] = new Camera(VisionConstants.CAMERAS[i]);
    }
  }

  /**
   * Tell vision who should receive robot-position updates. Call once, in Robot.java, after the
   * drivetrain exists. Until then, position updates are simply thrown away.
   */
  public void setPoseListener(PoseListener listener) {
    poseListener = listener;
  }

  // ---------------------------------------------------------------------------------------------
  // UPDATE: Robot.java calls this once every loop (about 50 times per second).
  // ---------------------------------------------------------------------------------------------

  /** Read every new camera frame, send position estimates to the listener, update dashboard. */
  public void update() {
    for (Camera cam : cameras) {
      // getAllUnreadResults() returns every frame that arrived since last loop, oldest first.
      // Cameras often run faster than the robot loop, so there can be 0, 1, or several.
      // HANDS-OFF #vision-read: call it exactly ONCE per camera per loop. A second call in the same
      //      loop returns an empty list, because the frames were already "read".
      for (PhotonPipelineResult result : cam.camera.getAllUnreadResults()) {
        cam.latest = result;
        Optional<EstimatedRobotPose> estimate = estimateRobotPose(cam, result);
        if (estimate.isPresent()) {
          EstimatedRobotPose est = estimate.get();
          cam.latestPose = Optional.of(est.estimatedPose.toPose2d());
          poseListener.accept(
              est.estimatedPose.toPose2d(), est.timestampSeconds, trustFor(cam, est));
        }
      }
      publishTelemetry(cam);
    }
  }

  // ---------------------------------------------------------------------------------------------
  // PART 1 -- TARGET DATA: "what does the camera see right now?" Use these for AIMING.
  // Angles are in DEGREES, measured from the center of the camera's picture.
  // ---------------------------------------------------------------------------------------------

  /** How many cameras are set up in VisionConstants.CAMERAS. */
  public int getCameraCount() {
    return cameras.length;
  }

  /**
   * The PhotonLib camera object itself. Only VisionSim needs this (to attach a fake camera to it);
   * everything else should use the friendlier methods in this file.
   */
  PhotonCamera getPhotonCamera(int cameraIndex) {
    return cameras[cameraIndex].camera;
  }

  /**
   * The newest robot position from this camera that passed #vision-filter, or empty if it hasn't
   * produced one yet. For checking/dashboards; the drivetrain should use setPoseListener instead.
   */
  public Optional<Pose2d> getLatestRobotPose(int cameraIndex) {
    return cameras[cameraIndex].latestPose;
  }

  /** True if the camera is talking to the robot. False = unplugged, wrong name, or no network. */
  public boolean isConnected(int cameraIndex) {
    return cameras[cameraIndex].camera.isConnected();
  }

  /** True if the camera sees at least one tag in its newest frame. */
  public boolean hasTarget(int cameraIndex) {
    return cameras[cameraIndex].latest.hasTargets();
  }

  /**
   * The "best" tag the camera sees (by default, the biggest one in the picture), or empty if it
   * sees none. ALWAYS check it isn't empty before using it, e.g.:
   *
   * <pre>
   *   vision.getBestTarget(0).ifPresent(tag -> System.out.println("Tag " + tag.getFiducialId()));
   * </pre>
   *
   * Useful things on a PhotonTrackedTarget:
   *
   * <ul>
   *   <li>getFiducialId() -- which tag number (look it up in the game manual's field drawings)
   *   <li>getYaw() -- degrees left/right of center. NOTE: PhotonVision says RIGHT is POSITIVE, the
   *       opposite of WPILib's "left is positive". To turn toward the tag, rotate by -yaw.
   *   <li>getPitch() -- degrees above (+) / below (-) center
   *   <li>getArea() -- % of the picture the tag fills (0-100). Bigger = closer.
   *   <li>getPoseAmbiguity() -- 0 = certain, near 1 = can't tell which way the tag faces
   *   <li>getBestCameraToTarget() -- the tag's 3D position relative to the camera (meters)
   * </ul>
   */
  public Optional<PhotonTrackedTarget> getBestTarget(int cameraIndex) {
    PhotonPipelineResult result = cameras[cameraIndex].latest;
    return result.hasTargets() ? Optional.of(result.getBestTarget()) : Optional.empty();
  }

  /** Every tag the camera sees in its newest frame (empty list if none). */
  public List<PhotonTrackedTarget> getAllTargets(int cameraIndex) {
    return cameras[cameraIndex].latest.getTargets();
  }

  /**
   * A SPECIFIC tag by number, if the camera sees it. Use this to aim at one goal and ignore every
   * other tag in view.
   */
  public Optional<PhotonTrackedTarget> getTarget(int cameraIndex, int tagId) {
    for (PhotonTrackedTarget target : getAllTargets(cameraIndex)) {
      if (target.getFiducialId() == tagId) {
        return Optional.of(target);
      }
    }
    return Optional.empty();
  }

  /**
   * How far left/right a specific tag is, in degrees, using WPILib's direction (LEFT = positive).
   * Empty if the camera doesn't see that tag. Handy for a "turn to face the tag" command.
   */
  public Optional<Double> getYawToTagDegrees(int cameraIndex, int tagId) {
    return getTarget(cameraIndex, tagId).map(target -> -target.getYaw());
  }

  // ---------------------------------------------------------------------------------------------
  // PART 2 -- ROBOT POSITION: "where on the field is the robot?" Feeds the drivetrain.
  // ---------------------------------------------------------------------------------------------

  /**
   * Turn one camera frame into a robot position, or empty if the frame isn't trustworthy.
   *
   * <p>Two ways, best first:
   *
   * <ol>
   *   <li>MULTI-TAG: when 2+ tags are visible, the coprocessor solves using all of them at once.
   *       Very accurate. Needs "Do Multi-Target Estimation" ticked in the PhotonVision web page
   *       (Output tab of the AprilTag pipeline).
   *   <li>SINGLE TAG: fall back to the one tag the camera is most sure about.
   * </ol>
   */
  private Optional<EstimatedRobotPose> estimateRobotPose(Camera cam, PhotonPipelineResult result) {
    if (!result.hasTargets()) {
      return Optional.empty();
    }

    Optional<EstimatedRobotPose> estimate = cam.estimator.estimateCoprocMultiTagPose(result);
    if (estimate.isEmpty()) {
      estimate = cam.estimator.estimateLowestAmbiguityPose(result);
    }
    return estimate.filter(est -> isBelievable(cam, est));
  }

  /** Reject estimates that are obviously wrong. Limits live in VisionConstants (#vision-filter). */
  private boolean isBelievable(Camera cam, EstimatedRobotPose est) {
    // The robot drives on the floor. A pose way above or below it means a bad solve.
    if (Math.abs(est.estimatedPose.getZ()) > VisionConstants.MAX_ROBOT_Z_ERROR_METERS) {
      return false;
    }

    // Single-tag readings are the risky ones: check that one tag is close and clear.
    if (est.targetsUsed.size() == 1) {
      PhotonTrackedTarget tag = est.targetsUsed.get(0);
      if (tag.getPoseAmbiguity() > VisionConstants.MAX_SINGLE_TAG_AMBIGUITY) {
        return false;
      }
      if (distanceToTag(cam, est, tag) > VisionConstants.MAX_SINGLE_TAG_DISTANCE_METERS) {
        return false;
      }
    }
    return true;
  }

  /**
   * How much to trust an estimate: more tags = more trust, farther away = less trust. Same rule as
   * PhotonVision's official example.
   */
  private Matrix<N3, N1> trustFor(Camera cam, EstimatedRobotPose est) {
    int tagCount = est.targetsUsed.size();
    double totalDistance = 0;
    for (PhotonTrackedTarget tag : est.targetsUsed) {
      totalDistance += distanceToTag(cam, est, tag);
    }
    double avgDistance = totalDistance / tagCount;

    Matrix<N3, N1> stdDevs =
        tagCount > 1 ? VisionConstants.MULTI_TAG_STD_DEVS : VisionConstants.SINGLE_TAG_STD_DEVS;
    return stdDevs.times(1 + (avgDistance * avgDistance / 30));
  }

  /** Meters from the estimated robot position to a tag's real spot on the field. */
  private double distanceToTag(Camera cam, EstimatedRobotPose est, PhotonTrackedTarget tag) {
    Optional<Pose3d> tagPose = cam.estimator.getFieldTags().getTagPose(tag.getFiducialId());
    if (tagPose.isEmpty()) {
      return Double.MAX_VALUE; // a tag that isn't on this year's field: treat as "too far"
    }
    return tagPose
        .get()
        .toPose2d()
        .getTranslation()
        .getDistance(est.estimatedPose.toPose2d().getTranslation());
  }

  // ---------------------------------------------------------------------------------------------
  // TELEMETRY: shows up in the dashboard under "Vision/<camera name>/...". In the simulator, open
  //      the "NetworkTables" window (Telemetry -> Vision) to see these.
  // DEBUG-CHECK #vision-telemetry
  //      Connected = false   -> camera name doesn't match the web page, coprocessor is off, or it
  //                             isn't on the robot network. Open http://photonvision.local:5800.
  //      Connected = true but Has Target never true -> wrong pipeline selected (needs AprilTag,
  //                             family 36h11), lens cap on, or the room is too dark/bright.
  //      Has Target = true but no robot pose -> camera not calibrated at this resolution, or
  //                             readings are being rejected by #vision-filter.
  // ---------------------------------------------------------------------------------------------
  private void publishTelemetry(Camera cam) {
    String prefix = "Vision/" + cam.camera.getName() + "/";
    Telemetry.log(prefix + "Connected", cam.camera.isConnected());
    Telemetry.log(prefix + "Has Target", cam.latest.hasTargets());
    Telemetry.log(prefix + "Tag Count", cam.latest.getTargets().size());
    Telemetry.log(prefix + "Has Robot Pose", cam.latestPose.isPresent());

    if (cam.latest.hasTargets()) {
      PhotonTrackedTarget best = cam.latest.getBestTarget();
      Telemetry.log(prefix + "Best Tag/ID", best.getFiducialId());
      Telemetry.log(prefix + "Best Tag/Yaw (deg, right +)", best.getYaw());
      Telemetry.log(prefix + "Best Tag/Pitch (deg, up +)", best.getPitch());
      Telemetry.log(prefix + "Best Tag/Area (%)", best.getArea());
      Telemetry.log(prefix + "Best Tag/Ambiguity", best.getPoseAmbiguity());
      Telemetry.log(
          prefix + "Best Tag/Distance (m)",
          best.getBestCameraToTarget().getTranslation().getNorm());
    } else {
      // -1 means "no tag". Zeros would look like a real tag dead-center.
      Telemetry.log(prefix + "Best Tag/ID", -1);
    }

    // The robot position, as a Pose2d (x, y, heading). Dashboards can draw this on a field.
    cam.latestPose.ifPresent(pose -> Telemetry.log(prefix + "Robot Pose", pose, Pose2d.struct));
  }
}
