// MAP: constants/VisionConstants.java -- the NUMBERS for vision: camera names, where each camera is
//      mounted on the robot, how much to trust what the cameras see, and how the SIMULATED
//      cameras behave. Matches mechanisms/VisionMechanism.java and mechanisms/VisionSim.java.
//      Full guide: VISION.md in the project folder.

package first.robot.constants;

import org.wpilib.fields.Field;
import org.wpilib.fields.Fields;
import org.wpilib.math.geometry.Rotation3d;
import org.wpilib.math.geometry.Transform3d;
import org.wpilib.math.geometry.Translation3d;
import org.wpilib.math.linalg.Matrix;
import org.wpilib.math.linalg.VecBuilder;
import org.wpilib.math.numbers.N1;
import org.wpilib.math.numbers.N3;
import org.wpilib.math.util.Units;

public final class VisionConstants {

  /**
   * One camera plugged into the PhotonVision coprocessor.
   *
   * @param name the camera's name, EXACTLY as typed in the PhotonVision web page
   *     (http://photonvision.local:5800 -> Camera tab). Capitals and spaces matter.
   * @param robotToCamera where the camera sits on the robot, measured from the CENTER of the robot
   *     at FLOOR height. See #camera-mount below.
   */
  public record CameraConfig(String name, Transform3d robotToCamera) {}

  // WRITE-HERE #camera-names #camera-mount
  //      One line per camera. To measure robotToCamera (from CAD is best):
  //        Translation3d(x, y, z), in METERS, from the robot's center on the floor:
  //          x = forward (+) / backward (-)
  //          y = LEFT (+) / right (-)
  //          z = up (height of the lens off the floor)
  //        Rotation3d(roll, pitch, yaw), in RADIANS:
  //          roll  = tilt sideways (almost always 0)
  //          pitch = tilt up/down. In WPILib, a camera tilted UP has a NEGATIVE pitch.
  //          yaw   = turned left (+) / right (-). A camera facing straight backward is 180 deg.
  //      Units.inchesToMeters(...) and Units.degreesToRadians(...) let you type inches/degrees.
  // DEBUG-CHECK #camera-mount
  //      Robot pose on the dashboard jumps around, or is mirrored/rotated when it sees a tag?
  //      The mount numbers here are the #1 suspect: check the sign of y, pitch and yaw.
  public static final CameraConfig[] CAMERAS = {
    new CameraConfig(
        "front_camera", // placeholder name: change to match the web page
        new Transform3d(
            new Translation3d(
                Units.inchesToMeters(10.0), // 10 in forward of center (placeholder)
                Units.inchesToMeters(0.0), // centered left/right (placeholder)
                Units.inchesToMeters(8.0)), // 8 in off the floor (placeholder)
            new Rotation3d(
                0.0,
                Units.degreesToRadians(-15.0), // tilted 15 deg UP (placeholder)
                0.0))), // facing straight forward
    // Add a second camera by copying the block above, e.g. a "back_camera" with yaw = 180 deg.
  };

  // HANDS-OFF #field-layout
  //      Where every AprilTag is on this year's field. WPILib ships the official layout, so this
  //      updates automatically when we update WPILib. Only change it for a practice field that's
  //      set up differently from the official one.
  public static final Field FIELD_TAGS = Field.loadField(Fields.DEFAULT_FIELD);

  // WRITE-HERE #vision-trust
  //      How much the drivetrain's position tracker should trust a vision position, as
  //      (x meters, y meters, heading radians). BIGGER numbers = trust it LESS.
  //      Seeing one tag is shaky; seeing two or more is much better. These are PhotonVision's
  //      example values -- tune them once the robot drives.
  public static final Matrix<N3, N1> SINGLE_TAG_STD_DEVS = VecBuilder.fill(4, 4, 8);
  public static final Matrix<N3, N1> MULTI_TAG_STD_DEVS = VecBuilder.fill(0.5, 0.5, 1);

  // WRITE-HERE #vision-filter
  //      Throw away readings we don't believe.
  // DEBUG-CHECK #vision-filter
  //      Vision never updates the robot's pose? These may be too strict. Pose jumps around wildly?
  //      They may be too loose.
  /** One-tag readings with ambiguity ABOVE this are ignored (0 = certain, 1 = a coin flip). */
  public static final double MAX_SINGLE_TAG_AMBIGUITY = 0.2;

  /** One-tag readings from FARTHER than this (meters) are ignored: far tags are too small. */
  public static final double MAX_SINGLE_TAG_DISTANCE_METERS = 4.0;

  /** Robot can't be floating or underground. Readings this far off the floor (meters) are wrong. */
  public static final double MAX_ROBOT_Z_ERROR_METERS = 0.5;

  // WRITE-HERE #vision-sim
  //      How the FAKE cameras in the simulator behave. These only matter on the laptop; the real
  //      robot ignores them. Set them to match the real camera once we buy it (its resolution and
  //      field of view are on the product page) so the simulator shows what the robot will see.
  /** Picture size in pixels. Use the resolution we'll run in matches. */
  public static final int SIM_RES_WIDTH = 640;

  public static final int SIM_RES_HEIGHT = 480;

  /** Diagonal field of view in degrees: how wide the camera sees, corner to corner. */
  public static final double SIM_FOV_DIAGONAL_DEG = 70.0;

  /** Frames per second the fake camera produces. */
  public static final double SIM_FPS = 30.0;

  /** Average delay (ms) from taking a picture to the robot receiving the result, and its wobble. */
  public static final double SIM_LATENCY_MS = 35.0;

  public static final double SIM_LATENCY_STD_DEV_MS = 5.0;

  /** Fake lens imperfection, in pixels (average, wobble). 0 = perfect camera. */
  public static final double SIM_CALIB_ERROR_PX = 0.35;

  public static final double SIM_CALIB_ERROR_STD_DEV_PX = 0.10;

  /**
   * Draw the fake camera's picture so you can watch it in a web browser (see VISION.md). Turn this
   * OFF if the simulator runs slowly: drawing pictures is the slowest part of vision sim.
   */
  public static final boolean SIM_DRAW_CAMERA_VIDEO = true;

  /** How fast the pretend robot moves with the gamepad in the simulator (m/s and deg/s). */
  public static final double SIM_DRIVE_SPEED_MPS = 2.0;

  public static final double SIM_TURN_SPEED_DEG_PER_SEC = 120.0;

  private VisionConstants() {}
}
