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

public abstract class Biobuzz_GardenSide_ShootPark extends LinearOpMode {
    private static final int DRIVE_BACK_MS = 500;
    private static final int FIRST_VOLLEY_BALL_COUNT = 3;
    private static final int FINAL_VOLLEY_BALL_COUNT = 1;
    private static final long SHOOTER_SETTLE_WAIT_MS = 5000;
    private static final double TAG_CHECK_TIMEOUT_SECONDS = 0.5;

    IRobot _robot;

    protected abstract AllianceColor getAllianceColor();

    @Override
    public void runOpMode() throws InterruptedException {
        _robot = new BioBuzzRobot(hardwareMap);

        com.pedropathing.math.Pose startingPose = new com.pedropathing.math.Pose(0, Math.toRadians(0));

        _robot.Initialize(false, startingPose);
        _robot.updateIndicators();

        AllianceColor alliance = getAllianceColor();
        int[] targetTagIds = CameraConstants.getGardenSideHiveTagIds(alliance);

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
            // Keep shooter OFF while backing up so flywheel vibration does not blur the camera.
            _robot.getShooter().setHood(ShooterConstants.POSITION_1);
            _robot.getShooter().stop();
            driveTrain.driveBackwardForMilliseconds(DRIVE_BACK_MS, this::opModeIsActive);
            waitMilliseconds(1000);

            if (!opModeIsActive()) {
                return;
            }

            // Verify garden-side Hive tag cleanly before spinning up.
            Integer initialTagId = confirmHiveTag(camera, alliance, targetTagIds, TAG_CHECK_TIMEOUT_SECONDS);

            if (initialTagId != null && opModeIsActive()) {
                shootBalls(FIRST_VOLLEY_BALL_COUNT, initialTagId);

                // Stop shooter and wait 2 seconds for vibration to settle before checking the tag again.
                if (opModeIsActive()) {
                    telemetry.addData("Status", "Waiting 2s for shooter to stop before checking Hive tag");
                    telemetry.update();
                    waitMilliseconds(SHOOTER_SETTLE_WAIT_MS);
                }

                Integer finalTagId = confirmHiveTag(camera, alliance, targetTagIds, TAG_CHECK_TIMEOUT_SECONDS);
                if (finalTagId != null && opModeIsActive()) {
                    shootBalls(FINAL_VOLLEY_BALL_COUNT, finalTagId);
                } else if (opModeIsActive()) {
                    telemetry.addData("Status", "Hive tag no longer visible - Skipping last ball and parking");
                    telemetry.update();
                }
            } else if (opModeIsActive()) {
                telemetry.addData("Status", "No Garden Hive tag visible - Skipping shots and parking");
                telemetry.update();
            }

            // Go Park
            if (opModeIsActive()) {
                telemetry.addData("Status", "Parking");
                telemetry.update();
                driveTrain.strafeRightForMilliseconds(2000, this::opModeIsActive);
                driveTrain.driveBackwardForMilliseconds(2500, this::opModeIsActive);
                driveTrain.strafeRightForMilliseconds(1500, this::opModeIsActive);
            }
        } finally {
            _robot.getTransfer().unkick();
            _robot.getTransfer().closeGate();
            _robot.getShooter().stop();
            _robot.getDriveTrain().setPower(0);
        }
    }

    private Integer confirmHiveTag(ICamera camera, AllianceColor alliance, int[] targetTagIds, double timeoutSeconds) {
        if (camera == null || targetTagIds == null || targetTagIds.length == 0) {
            return null;
        }

        ElapsedTime checkTimer = new ElapsedTime();
        int consecutiveDetections = 0;

        while (opModeIsActive() && checkTimer.seconds() < timeoutSeconds) {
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

            telemetry.addData("Status", "Checking %s Garden Hive AprilTags", alliance);
            telemetry.addData("Target Hive Tag IDs", Arrays.toString(targetTagIds));
            telemetry.addData("Visible Tag IDs", formatBlockIds(blocks));
            telemetry.addData("Confirmations", "%d / %d",
                    consecutiveDetections, CameraConstants.REQUIRED_CONSECUTIVE_DETECTIONS);
            telemetry.update();

            sleep(CameraConstants.CAMERA_POLL_INTERVAL_MS);
        }

        return null;
    }

    private void shootBalls(int ballCount, int detectedTagId) {
        telemetry.addData("Status", "Hive tag confirmed (ID %d) - Shooting %d ball(s)", detectedTagId, ballCount);
        telemetry.update();

        _robot.getShooter().setHood(ShooterConstants.POSITION_1);
        _robot.getShooter().setRPM(ShooterConstants.AUTO_RPM);

        waitWithShooter(ShooterConstants.SPINUP_MS, ShooterConstants.AUTO_RPM);
        if (!opModeIsActive()) {
            _robot.getShooter().stop();
            return;
        }

        _robot.getTransfer().openGate();

        for (int i = 0; i < ballCount && opModeIsActive(); i++) {
            _robot.getTransfer().kick();
            waitWithShooter(ShooterConstants.KICKER_WAIT_MS, ShooterConstants.AUTO_RPM);

            _robot.getTransfer().unkick();
            waitWithShooter(ShooterConstants.KICKER_WAIT_MS, ShooterConstants.AUTO_RPM);
        }

        _robot.getTransfer().unkick();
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

    private void waitMilliseconds(long milliseconds) {
        Timing.Timer timer = new Timing.Timer(milliseconds, TimeUnit.MILLISECONDS);
        timer.start();
        while (!timer.done() && opModeIsActive()) {
            sleep(CameraConstants.CAMERA_POLL_INTERVAL_MS);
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
