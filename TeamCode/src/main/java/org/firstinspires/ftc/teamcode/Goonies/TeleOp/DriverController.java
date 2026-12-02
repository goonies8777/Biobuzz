package org.firstinspires.ftc.teamcode.Goonies.TeleOp;

import com.pedropathing.follower.Follower;
import com.seattlesolvers.solverslib.gamepad.GamepadEx;
import com.seattlesolvers.solverslib.gamepad.GamepadKeys;

import org.firstinspires.ftc.teamcode.Goonies.Common.DriveMode;
import org.firstinspires.ftc.teamcode.Goonies.Common.IRobot;
import org.firstinspires.ftc.teamcode.Goonies.Common.RobotState;

public class DriverController implements IController {

    private final GamepadEx _gamePad;
    private final IRobot _robot;
    private boolean _holdingPosition = false;

    public DriverController(IRobot robot, GamepadEx gamePad){
        _robot = robot;
        _gamePad = gamePad;
    }

    @Override
    public void HandleInput() {
        Follower follower = _robot.getDriveTrain().getFollower();

        // Stop automated following if the follower is done
        if (_robot.isAutomated())
        {
            _holdingPosition = false;
            HandleAutomated(follower);
        }
        else
        {
            HandleManual(follower);
        }

        if (follower != null) {
            follower.update();
        }
    }

    private void HandleAutomated(Follower follower)
    {
        if (follower == null || !follower.isBusy()) {
            _robot.setAutomating(false);
        }
    }

    private void HandleManual(Follower follower)
    {
        boolean holdButtonPressed = _gamePad.getButton(GamepadKeys.Button.A);

        if (follower != null) {
            if (holdButtonPressed) {
                // Latch current pose once on initial press so bumps return to the original spot.
                if (!_holdingPosition) {
                    follower.hold(follower.pose());
                    _holdingPosition = true;
                }
            } else {
                _holdingPosition = false;

                // GamepadEx.getLeftY() already negates left_stick_y (+1 when pushed forward).
                // PedroPathing DrivePowers expects +forward, +strafe (left), +turn (CCW/left).
                double forward = _gamePad.getLeftY();
                double strafe = -_gamePad.getLeftX();
                double turn = -_gamePad.getRightX();

                if (_robot.getDriveTrain().getDriveMode() == DriveMode.FIELD_CENTRIC) {
                    double heading = follower.pose().heading();
                    double cos = Math.cos(heading);
                    double sin = Math.sin(heading);
                    double robotForward = forward * cos + strafe * sin;
                    double robotStrafe = -forward * sin + strafe * cos;
                    follower.manual(robotForward, robotStrafe, turn);
                } else {
                    follower.manual(forward, strafe, turn);
                }
            }
        } else {
            _holdingPosition = false;
        }

        if (_robot.getState() == RobotState.Intake && _gamePad.getButton(GamepadKeys.Button.X))
        {
            _robot.getIntake().flowerDown();
        }

        if (_robot.getState() == RobotState.Intake && _gamePad.getButton(GamepadKeys.Button.Y))
        {
            _robot.getIntake().flowerUp();
        }
    }
}
