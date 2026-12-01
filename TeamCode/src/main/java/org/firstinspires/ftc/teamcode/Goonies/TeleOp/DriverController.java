package org.firstinspires.ftc.teamcode.Goonies.TeleOp;

import com.seattlesolvers.solverslib.drivebase.MecanumDrive;
import com.seattlesolvers.solverslib.drivebase.RobotDrive;
import com.seattlesolvers.solverslib.gamepad.GamepadEx;
import com.seattlesolvers.solverslib.gamepad.GamepadKeys;

import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
import org.firstinspires.ftc.robotcore.external.navigation.YawPitchRollAngles;
import org.firstinspires.ftc.teamcode.Goonies.Common.DriveMode;
import org.firstinspires.ftc.teamcode.Goonies.Common.IRobot;
import org.firstinspires.ftc.teamcode.Goonies.Common.RobotState;

public class DriverController implements IController {

    private final GamepadEx _gamePad;
    private final IRobot _robot;

    public DriverController(IRobot robot, GamepadEx gamePad){
        _robot = robot;
        _gamePad = gamePad;
    }

    @Override
    public void HandleInput() {
        //Stop automated following if the follower is done
        if (_robot.isAutomated())
        {
            HandleAutomated();
        }
        else
        {
            HandleManual();
        }
    }

    private void HandleAutomated()
    {

    }

    private void HandleManual()
    {
        double x = _gamePad.getLeftX();
        double y = _gamePad.getLeftY();
        double turn = _gamePad.getRightX();

        double theta = Math.atan2(y, x);
        double power = Math.hypot(x,y);

        double sin = Math.sin(theta - Math.PI/4);
        double cos = Math.cos(theta - Math.PI/4);
        double max = Math.max(Math.abs(sin), Math.abs(cos));

        double lFront = power * cos/max + turn;
        double lBack = power * sin/max + turn;
        double rFront = power * sin/max - turn;
        double rBack = power * cos/max - turn;

        double maxMotorPower = Math.max(
                Math.max(Math.abs(lFront), Math.abs(lBack)),
                Math.max(Math.abs(rFront), Math.abs(rBack))
        );

        if (maxMotorPower > 1.0){
            lFront /= maxMotorPower;
            lBack /= maxMotorPower;
            rFront /= maxMotorPower;
            rBack /= maxMotorPower;
        }

        _robot.getDriveTrain().setPower(lFront, lBack, rFront, rBack);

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
