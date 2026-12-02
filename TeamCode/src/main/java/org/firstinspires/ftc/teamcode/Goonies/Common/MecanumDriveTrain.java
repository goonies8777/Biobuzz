package org.firstinspires.ftc.teamcode.Goonies.Common;

import com.pedropathing.follower.Follower;
import com.pedropathing.math.Pose;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.seattlesolvers.solverslib.drivebase.MecanumDrive;
import com.seattlesolvers.solverslib.drivebase.RobotDrive;
import com.seattlesolvers.solverslib.util.Timing;

import org.firstinspires.ftc.teamcode.Goonies.Autonomous.IAutonomousDriveTrain;
import org.firstinspires.ftc.teamcode.pedro.Constants;

import java.util.concurrent.TimeUnit;
import java.util.function.BooleanSupplier;

public class MecanumDriveTrain implements IDriveTrain, IAutonomousDriveTrain {
    DcMotor _leftFront;
    DcMotor _leftBack;
    DcMotor _rightFront;
    DcMotor _rightBack;

    DriveMode _driveMode;

    MecanumDrive _robotDrive;
    private final Follower _follower;

    public MecanumDriveTrain(HardwareMap hardwareMap){
        _leftFront = hardwareMap.get(DcMotor.class, "leftFront");
        _leftBack = hardwareMap.get(DcMotor.class, "leftBack");
        _rightFront = hardwareMap.get(DcMotor.class, "rightFront");
        _rightBack = hardwareMap.get(DcMotor.class, "rightBack");

        _leftFront.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        _leftBack.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        _rightFront.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        _rightBack.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);

        _leftFront.setPower(0);
        _leftBack.setPower(0);
        _rightFront.setPower(0);
        _rightBack.setPower(0);

        _leftFront.setDirection(DcMotorSimple.Direction.REVERSE);
        _leftBack.setDirection(DcMotorSimple.Direction.FORWARD);
        _rightFront.setDirection(DcMotorSimple.Direction.FORWARD);
        _rightBack.setDirection(DcMotorSimple.Direction.FORWARD);

        _follower = Constants.create(hardwareMap);
        _driveMode = DriveMode.ROBOT_CENTRIC;
    }

    @Override
    public void setDriveMode(DriveMode driveMode) {
        _driveMode = driveMode;
    }

    @Override
    public DriveMode getDriveMode() {
        return _driveMode;
    }

    @Override
    public Follower getFollower() {
        return _follower;
    }

    @Override
    public Pose getPose() {
        return _follower.pose();
    }

    @Override
    public void setStartingPose(Pose startingPose) {
        _follower.setPose(startingPose);
    }

    @Override
    public void setPose(Pose pose) {
        _follower.setPose(pose);
    }

    @Override
    public void setPower(double lf, double lb,double rf, double rb){
        _leftFront.setPower(lf);
        _leftBack.setPower(lb);
        _rightFront.setPower(rf);
        _rightBack.setPower(rb);
    }

    @Override
    public void setPower(double power){
        setPower(power, power, power, power);
    }

    @Override
    public RobotDrive getRobotDrive(){
        return _robotDrive;
    }

    private void driveForMilliseconds(double lf, double lb, double rf, double rb, int milliseconds, BooleanSupplier isActive) {
        if (milliseconds <= 0 || !isActive.getAsBoolean()) {
            setPower(0);
            return;
        }

        Timing.Timer timer = new Timing.Timer(milliseconds, TimeUnit.MILLISECONDS);
        setPower(lf, lb, rf, rb);
        timer.start();

        while (!timer.done() && isActive.getAsBoolean() && !Thread.currentThread().isInterrupted()) {
            // Wait until duration elapses or OpMode stops
        }

        setPower(0);
    }

    @Override
    public void driveForwardForMilliseconds(int milliseconds, BooleanSupplier isActive){
        driveForMilliseconds(
                RobotConstants.DRIVE_SPEED,
                RobotConstants.DRIVE_SPEED,
                RobotConstants.DRIVE_SPEED,
                RobotConstants.DRIVE_SPEED,
                milliseconds,
                isActive);
    }

    @Override
    public void driveBackwardForMilliseconds(int milliseconds, BooleanSupplier isActive){
        driveForMilliseconds(
                -RobotConstants.DRIVE_SPEED,
                -RobotConstants.DRIVE_SPEED,
                -RobotConstants.DRIVE_SPEED,
                -RobotConstants.DRIVE_SPEED,
                milliseconds,
                isActive);
    }

    @Override
    public void driveLeftForMilliseconds(int milliseconds, BooleanSupplier isActive){
        driveForMilliseconds(
                -RobotConstants.TURN_SPEED,
                -RobotConstants.TURN_SPEED,
                RobotConstants.TURN_SPEED,
                RobotConstants.TURN_SPEED,
                milliseconds,
                isActive);
    }

    @Override
    public void driveRightForMilliseconds(int milliseconds, BooleanSupplier isActive){
        driveForMilliseconds(
                RobotConstants.TURN_SPEED,
                RobotConstants.TURN_SPEED,
                -RobotConstants.TURN_SPEED,
                -RobotConstants.TURN_SPEED,
                milliseconds,
                isActive);
    }

    @Override
    public void strafeRightForMilliseconds(int milliseconds, BooleanSupplier isActive){
        driveForMilliseconds(
                RobotConstants.DRIVE_SPEED,
                -RobotConstants.DRIVE_SPEED,
                -RobotConstants.DRIVE_SPEED,
                RobotConstants.DRIVE_SPEED,
                milliseconds,
                isActive);
    }

    @Override
    public void strafeLeftForMilliseconds(int milliseconds, BooleanSupplier isActive){
        driveForMilliseconds(
                -RobotConstants.DRIVE_SPEED,
                RobotConstants.DRIVE_SPEED,
                RobotConstants.DRIVE_SPEED,
                -RobotConstants.DRIVE_SPEED,
                milliseconds,
                isActive);
    }
}
