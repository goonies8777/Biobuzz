package org.firstinspires.ftc.teamcode.Goonies.Common;

import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.Servo;

public class Intake implements IIntake{

    private final DcMotor _intakeMotor;
    private final Servo _flower;

    public Intake(HardwareMap hwMap){
        _intakeMotor = hwMap.get(DcMotor.class, "intake");
        _intakeMotor.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        _intakeMotor.setPower(0);
        _intakeMotor.setDirection(DcMotorSimple.Direction.FORWARD);

        _flower = hwMap.get(Servo.class, "flower");
    }
    @Override
    public void start() {
        _intakeMotor.setPower(-0.9);
    }

    @Override
    public void stop() {
        _intakeMotor.setPower(0);
    }

    @Override
    public void vomit() {
        _intakeMotor.setPower(0.9);
    }

    @Override
    public void flowerUp(){
        _flower.setPosition(1);
    }

    @Override
    public void flowerDown(){
        _flower.setPosition(0.4);
    }
}
