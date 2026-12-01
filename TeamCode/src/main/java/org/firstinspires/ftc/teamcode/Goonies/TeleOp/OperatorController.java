package org.firstinspires.ftc.teamcode.Goonies.TeleOp;

import com.qualcomm.hardware.dfrobot.HuskyLens;
import com.qualcomm.robotcore.util.ElapsedTime;
import com.seattlesolvers.solverslib.gamepad.GamepadEx;
import com.seattlesolvers.solverslib.gamepad.GamepadKeys;

import org.firstinspires.ftc.teamcode.Goonies.Common.AllianceColor;
import org.firstinspires.ftc.teamcode.Goonies.Common.CameraConstants;
import org.firstinspires.ftc.teamcode.Goonies.Common.ICamera;
import org.firstinspires.ftc.teamcode.Goonies.Common.IRobot;
import org.firstinspires.ftc.teamcode.Goonies.Common.RobotState;
import org.firstinspires.ftc.teamcode.Goonies.Common.ShooterConstants;

public class OperatorController implements IController {
    private final GamepadEx _gamePad;
    private final IRobot _robot;
    private final int[] _targetTagIds;
    private final ElapsedTime _cameraPollTimer = new ElapsedTime();

    private boolean _hasPolledCamera = false;
    private boolean _hiveTagVisible = false;
    private int _consecutiveTagMisses = 0;
    private int _lastDetectedTagId = -1;
    private boolean _shootingEnteredByOverride = false;

    public OperatorController(IRobot robot, GamepadEx gamePad) {
        this(robot, gamePad, AllianceColor.NONE);
    }

    public OperatorController(IRobot robot, GamepadEx gamePad, AllianceColor alliance) {
        _robot = robot;
        _gamePad = gamePad;
        _targetTagIds = CameraConstants.getAllHiveTagIds(alliance);
    }

    @Override
    public void HandleInput() {
        updateCameraTagState();

        boolean leftBumper = _gamePad.getButton(GamepadKeys.Button.LEFT_BUMPER);
        boolean rightBumper = _gamePad.getButton(GamepadKeys.Button.RIGHT_BUMPER);

        if (leftBumper) {
            if (_gamePad.getButton(GamepadKeys.Button.A)) {
                if (_robot.getState() != RobotState.Shooting) {
                    if (rightBumper) {
                        _shootingEnteredByOverride = true;
                        _robot.setState(RobotState.Shooting);
                    } else if (_hiveTagVisible) {
                        _shootingEnteredByOverride = false;
                        _robot.setState(RobotState.Shooting);
                    }
                }
            } else if (_gamePad.getButton(GamepadKeys.Button.B)) {
                _shootingEnteredByOverride = false;
                _robot.setState(RobotState.Driving);
            } else if (_gamePad.getButton(GamepadKeys.Button.X)) {
                _shootingEnteredByOverride = false;
                _robot.setState(RobotState.Intake);
            }
        }

        if (_robot.getState() != RobotState.Shooting) {
            _shootingEnteredByOverride = false;
        }

        switch (_robot.getState()) {
            case Driving:
                HandleDrivingState();
                break;

            case Shooting:
                HandleShootingState(leftBumper);
                break;

            case Intake:
                HandleIntakeState(leftBumper);
                break;
        }
    }

    public boolean isHiveTagVisible() {
        return _hiveTagVisible;
    }

    public int getLastDetectedTagId() {
        return _lastDetectedTagId;
    }

    public boolean isShootingEnteredByOverride() {
        return _shootingEnteredByOverride;
    }

    private void updateCameraTagState() {
        ICamera camera = _robot.getCamera();
        if (camera == null || _targetTagIds.length == 0) {
            _hiveTagVisible = false;
            _lastDetectedTagId = -1;
            _consecutiveTagMisses = CameraConstants.REQUIRED_CONSECUTIVE_MISSES;
            return;
        }

        if (_hasPolledCamera && _cameraPollTimer.milliseconds() < CameraConstants.CAMERA_POLL_INTERVAL_MS) {
            return;
        }

        _hasPolledCamera = true;
        _cameraPollTimer.reset();

        HuskyLens.Block matchedBlock = camera.getFirstMatchingBlock(_targetTagIds);
        if (matchedBlock != null) {
            _consecutiveTagMisses = 0;
            _hiveTagVisible = true;
            _lastDetectedTagId = matchedBlock.id;
        } else {
            _consecutiveTagMisses++;
            if (_consecutiveTagMisses >= CameraConstants.REQUIRED_CONSECUTIVE_MISSES) {
                _hiveTagVisible = false;
                _lastDetectedTagId = -1;
            }
        }
    }

    private void HandleShootingState(boolean leftBumper) {
        if (!leftBumper) {
            if (_gamePad.getButton(GamepadKeys.Button.A)) {
                _robot.getShooter().setHood(ShooterConstants.POSITION_1);
            }

            if (_gamePad.getButton(GamepadKeys.Button.B)) {
                _robot.getShooter().setHood(ShooterConstants.POSITION_2);
            }

            if (_gamePad.getButton(GamepadKeys.Button.X)) {
                _robot.getShooter().setHood(ShooterConstants.POSITION_3);
            }

            if (_gamePad.getButton(GamepadKeys.Button.Y)) {
                _robot.getShooter().setHood(ShooterConstants.POSITION_4);
            }
        }

        if (_gamePad.getButton(GamepadKeys.Button.DPAD_UP)) {
            _robot.getTransfer().closeGate();
        } else if (_gamePad.getButton(GamepadKeys.Button.DPAD_DOWN)) {
            _robot.getTransfer().openGate();
        }

        // Kicker can only fire when the gate is open; retracting (unkick) is always allowed
        if (_gamePad.getButton(GamepadKeys.Button.DPAD_LEFT)) {
            if (_robot.getTransfer().isGateOpen()) {
                _robot.getTransfer().kick();
            }
        }

        if (_gamePad.getButton(GamepadKeys.Button.DPAD_RIGHT)) {
            _robot.getTransfer().unkick();
        }

        _robot.getShooter().setRPM(ShooterConstants.TARGET_RPM);
    }

    private void HandleDrivingState() {

    }

    private void HandleIntakeState(boolean leftBumper) {
        if (!leftBumper) {
            if (_gamePad.getButton(GamepadKeys.Button.A)) {
                _robot.getIntake().start();
            }

            if (_gamePad.getButton(GamepadKeys.Button.B)) {
                _robot.getIntake().stop();
            }
        }

        if (_gamePad.getButton(GamepadKeys.Button.DPAD_DOWN)) {
            _robot.getIntake().vomit();
        }
    }
}
