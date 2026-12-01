package org.firstinspires.ftc.teamcode.Goonies.BioBuzz;

import com.qualcomm.hardware.dfrobot.HuskyLens;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.util.ElapsedTime;
import com.seattlesolvers.solverslib.util.Timing;

import org.firstinspires.ftc.teamcode.Goonies.Autonomous.IAutonomousDriveTrain;
import org.firstinspires.ftc.teamcode.Goonies.Common.AllianceColor;
import org.firstinspires.ftc.teamcode.Goonies.Common.CameraConstants;
import org.firstinspires.ftc.teamcode.Goonies.Common.HuskyLensCamera;
import org.firstinspires.ftc.teamcode.Goonies.Common.ICamera;
import org.firstinspires.ftc.teamcode.Goonies.Common.IRobot;
import org.firstinspires.ftc.teamcode.Goonies.Common.ShooterConstants;

import java.util.Arrays;
import java.util.concurrent.TimeUnit;

public abstract class Biobuzz_BackSide_ShootPark extends LinearOpMode {
    // 30s autonomous budget:
    // 0.25s drive back + up to 22.0s tag wait + 0.5s spin-up + 4.0s shoot (4x1.0s) + 2.0s park = 28.75s max
    private static final double TAG_WAIT_TIMEOUT_SECONDS = 20.0;
    private static final int DRIVE_BACK_MS = 500;
    private static final int BALL_COUNT = 4;
    private static final int PARK_STRAFE_MS = 2500;

    IRobot _robot;
    protected abstract AllianceColor getAllianceColor();

    @Override
    public void runOpMode() throws InterruptedException {
        _robot = new BioBuzzRobot(hardwareMap);

        com.pedropathing.math.Pose startingPose = new com.pedropathing.math.Pose(0, Math.toRadians(0));

        _robot.Initialize(false, startingPose);
        _robot.updateIndicators();

        AllianceColor alliance = getAllianceColor();
        int[] targetTagIds = CameraConstants.getBacksideHiveTagIds(alliance);

        ICamera camera = _robot.getCamera();
        boolean cameraConnected = false;
        if (camera != null) {
            cameraConnected = camera.isConnected();
            camera.selectAlgorithm(HuskyLens.Algorithm.TAG_RECOGNITION);
        }

        while (opModeInInit()) {
            HuskyLens.Block[] blocks = camera != null ? camera.getBlocks() : new HuskyLens.Block[0];
            HuskyLens.Block matchedBlock = HuskyLensCamera.findFirstMatchingBlock(blocks, targetTagIds);

            telemetry.addLine("Robot was Instantiated");
            telemetry.addData("Alliance", alliance);
            telemetry.addData("HuskyLens", cameraConnected ? "Connected (TAG_RECOGNITION)" : "NOT CONNECTED");
            telemetry.addData("Target Hive Tag IDs", Arrays.toString(targetTagIds));
            telemetry.addData("Visible Tag IDs", formatBlockIds(blocks));
            telemetry.addData("Hive Tag Visible", matchedBlock != null ? "YES (ID " + matchedBlock.id + ")" : "NO");
            telemetry.update();

            sleep(CameraConstants.CAMERA_POLL_INTERVAL_MS);
        }

        if (!opModeIsActive()) {
            return;
        }

        IAutonomousDriveTrain driveTrain = (IAutonomousDriveTrain) _robot.getDriveTrain();

        try {
            // Position the robot before scanning; keep shooter off while waiting.
            _robot.getShooter().setHood(ShooterConstants.POSITION_1);
            _robot.getShooter().stop();
            driveTrain.driveBackwardForMilliseconds(DRIVE_BACK_MS, this::opModeIsActive);

            if (!opModeIsActive()) {
                return;
            }

            // Wait up to 22 seconds for any configured alliance Hive AprilTag ID.
            Integer detectedTagId = waitForHiveTag(camera, alliance, targetTagIds, TAG_WAIT_TIMEOUT_SECONDS);

            if (detectedTagId != null && opModeIsActive()) {
                shootFourBalls(detectedTagId);
            } else if (opModeIsActive()) {
                telemetry.addData("Status", "No Hive tag seen before timeout - Skipping shot");
                telemetry.update();
            }

            // Go Park
            if (opModeIsActive()) {
                telemetry.addData("Status", "Parking");
                telemetry.update();
                driveTrain.strafeLeftForMilliseconds(PARK_STRAFE_MS, this::opModeIsActive);
            }
        } finally {
            _robot.getTransfer().closeGate();
            _robot.getShooter().stop();
            _robot.getDriveTrain().setPower(0);
        }
    }

    private Integer waitForHiveTag(ICamera camera, AllianceColor alliance, int[] targetTagIds, double timeoutSeconds) {
        if (camera == null) {
            return null;
        }

        ElapsedTime waitTimer = new ElapsedTime();
        int consecutiveDetections = 0;

        while (opModeIsActive() && waitTimer.seconds() < timeoutSeconds) {
            HuskyLens.Block[] blocks = camera.getBlocks();
            HuskyLens.Block matchedBlock = HuskyLensCamera.findFirstMatchingBlock(blocks, targetTagIds);

            if (matchedBlock != null) {
                consecutiveDetections++;
                if (consecutiveDetections >= CameraConstants.REQUIRED_CONSECUTIVE_DETECTIONS) {
                    return matchedBlock.id;
                }
            } else {
                consecutiveDetections = 0;
            }

            double remainingSeconds = Math.max(0.0, timeoutSeconds - waitTimer.seconds());
            telemetry.addData("Status", "Waiting for %s Hive AprilTags", alliance);
            telemetry.addData("Target Hive Tag IDs", Arrays.toString(targetTagIds));
            telemetry.addData("Time Remaining", "%.1f s", remainingSeconds);
            telemetry.addData("Visible Tag IDs", formatBlockIds(blocks));
            telemetry.addData("Confirmations", "%d / %d",
                    consecutiveDetections, CameraConstants.REQUIRED_CONSECUTIVE_DETECTIONS);
            telemetry.update();

            sleep(CameraConstants.CAMERA_POLL_INTERVAL_MS);
        }

        return null;
    }

    private void shootFourBalls(int detectedTagId) {
        telemetry.addData("Status", "Hive tag detected (ID %d) - Shooting", detectedTagId);
        telemetry.update();

        _robot.getShooter().setHood(ShooterConstants.POSITION_1);
        _robot.getShooter().setRPM(ShooterConstants.AUTO_RPM);

        waitWithShooter(ShooterConstants.SPINUP_MS, ShooterConstants.AUTO_RPM);
        if (!opModeIsActive()) {
            return;
        }

        _robot.getTransfer().openGate();

        for (int i = 0; i < BALL_COUNT && opModeIsActive(); i++) {
            _robot.getTransfer().kick();
            waitWithShooter(ShooterConstants.KICKER_WAIT_MS, ShooterConstants.AUTO_RPM);

            _robot.getTransfer().unkick();
            waitWithShooter(ShooterConstants.KICKER_WAIT_MS, ShooterConstants.AUTO_RPM);
        }

        _robot.getTransfer().closeGate();
        _robot.getShooter().stop();
    }

    private void waitWithShooter(long milliseconds, double targetRPM) {
        Timing.Timer timer = new Timing.Timer(milliseconds, TimeUnit.MILLISECONDS);
        timer.start();
        while (!timer.done() && opModeIsActive()) {
            _robot.getShooter().setRPM(targetRPM);
        }
    }

    private String formatBlockIds(HuskyLens.Block[] blocks) {
        if (blocks == null || blocks.length == 0) {
            return "None";
        }

        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < blocks.length; i++) {
            if (blocks[i] == null) {
                continue;
            }
            if (sb.length() > 0) {
                sb.append(", ");
            }
            sb.append(blocks[i].id);
        }

        return sb.length() > 0 ? sb.toString() : "None";
    }
}
