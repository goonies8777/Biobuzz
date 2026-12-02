package org.firstinspires.ftc.teamcode.Goonies.BioBuzz;

import com.pedropathing.math.Pose;
import com.qualcomm.hardware.dfrobot.HuskyLens;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.seattlesolvers.solverslib.gamepad.GamepadEx;

import org.firstinspires.ftc.teamcode.Goonies.Common.AllianceColor;
import org.firstinspires.ftc.teamcode.Goonies.Common.CameraConstants;
import org.firstinspires.ftc.teamcode.Goonies.Common.HuskyLensCamera;
import org.firstinspires.ftc.teamcode.Goonies.Common.ICamera;
import org.firstinspires.ftc.teamcode.Goonies.Common.IRobot;
import org.firstinspires.ftc.teamcode.Goonies.Common.RobotState;
import org.firstinspires.ftc.teamcode.Goonies.TeleOp.DriverController;
import org.firstinspires.ftc.teamcode.Goonies.TeleOp.IController;
import org.firstinspires.ftc.teamcode.Goonies.TeleOp.OperatorController;

import java.util.Arrays;

public abstract class BioBuzzTeleOpMode extends LinearOpMode {
    public static final String RED_OPMODE_NAME = "Pollenator300 - Red";
    public static final String BLUE_OPMODE_NAME = "Pollenator300 - Blue";

    IRobot _robot;
    IController _driverController;
    OperatorController _operatorController;

    protected abstract AllianceColor getAllianceColor();

    @Override
    public void runOpMode() {
        _robot = new BioBuzzRobot(hardwareMap);

        Pose startingPose = new Pose(0, 0, Math.toRadians(0));
        AllianceColor alliance = getAllianceColor();
        int[] targetTagIds = CameraConstants.getAllHiveTagIds(alliance);

        if (_robot != null) {
            _robot.Initialize(false, startingPose);
            _driverController = new DriverController(_robot, new GamepadEx(this.gamepad1));
            _operatorController = new OperatorController(_robot, new GamepadEx(this.gamepad2), alliance);
            _robot.setState(RobotState.Driving);
            _robot.updateIndicators();
        } else {
            telemetry.addLine("Robot was not Instantiated");
            telemetry.update();
            return;
        }

        ICamera camera = _robot.getCamera();
        boolean cameraConnected = false;
        if (camera != null) {
            cameraConnected = camera.isConnected();
            camera.selectAlgorithm(HuskyLens.Algorithm.TAG_RECOGNITION);
        }

        while (opModeInInit()) {
            HuskyLens.Block[] blocks = camera != null ? camera.getBlocks() : new HuskyLens.Block[0];
            HuskyLens.Block matchedBlock = HuskyLensCamera.findFirstMatchingBlock(blocks, targetTagIds);

            telemetry.addData("Alliance", alliance);
            telemetry.addData("HuskyLens", cameraConnected ? "Connected (TAG_RECOGNITION)" : "NOT CONNECTED");
            telemetry.addData("Target Hive Tag IDs", Arrays.toString(targetTagIds));
            telemetry.addData("Visible Tag IDs", formatBlockIds(blocks));
            telemetry.addData("Hive Tag Visible", matchedBlock != null ? "YES (ID " + matchedBlock.id + ")" : "NO");
            telemetry.addLine("Shooting Override: Hold Left + Right Bumper + A");
            telemetry.update();

            sleep(CameraConstants.CAMERA_POLL_INTERVAL_MS);
        }

        if (!opModeIsActive()) {
            return;
        }

        _robot.getDriveTrain().setPose(startingPose);

        if (_driverController != null || _operatorController != null) {
            // run until the end of the match (driver presses STOP)
            while (opModeIsActive()) {
                if (_driverController != null) {
                    _driverController.HandleInput();
                }

                if (_operatorController != null) {
                    _operatorController.HandleInput();
                }

                _robot.updateIndicators();

                String stateStatus = (_robot.getState() == RobotState.Shooting
                        && _operatorController != null
                        && _operatorController.isShootingEnteredByOverride())
                        ? "Shooting (OVERRIDE)"
                        : String.valueOf(_robot.getState());

                String gateStatus = _robot.getTransfer().isGateOpen() ? "OPEN" : "CLOSED";

                String tagStatus = (_operatorController != null && _operatorController.isHiveTagVisible())
                        ? "YES (ID " + _operatorController.getLastDetectedTagId() + ")"
                        : "NO";

                Pose pose = _robot.getDriveTrain().getPose();
                boolean holdingPosition = _robot.getDriveTrain().getFollower() != null
                        && _robot.getDriveTrain().getFollower().holding();

                telemetry.addData("Alliance", alliance);
                telemetry.addData("Robot State", stateStatus);
                telemetry.addData("Hold Position", holdingPosition ? "ACTIVE" : "OFF");
                telemetry.addData("Gate", gateStatus);
                telemetry.addData("Hive Tag", tagStatus);
                if (pose != null) {
                    telemetry.addData("Pose", "X: %.2f, Y: %.2f, H: %.1f deg",
                            pose.x(), pose.y(), Math.toDegrees(pose.heading()));
                }
                telemetry.addData("Current RPM", _robot.getShooter().getRPM());
                telemetry.addData("Hood Position", _robot.getShooter().getHood());
                telemetry.update();
            }
        } else {
            telemetry.addLine("No GamePads Instantiated");
            telemetry.update();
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
