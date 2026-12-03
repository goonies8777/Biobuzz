package org.firstinspires.ftc.teamcode.Goonies.Tuners;

import com.qualcomm.hardware.gobilda.GoBildaPinpointDriver;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;
import org.firstinspires.ftc.robotcore.external.navigation.Pose2D;

//@TeleOp(group = "Tuners", name = "Pinpoint Diagnostic")
public class Pinpoint_Diagnostic extends OpMode {
    public static final String HARDWARE_NAME = "pinPoint";

    private GoBildaPinpointDriver _pinpoint;

    @Override
    public void init() {
        _pinpoint = hardwareMap.get(GoBildaPinpointDriver.class, HARDWARE_NAME);

        // Zero offsets for initial wiring & direction verification (Y strafe pod reversed).
        // Final offsets and directions will be found by running PedroPathing's Pinpoint Tuner.
        _pinpoint.setOffsets(0.0, 0.0, DistanceUnit.INCH);
        _pinpoint.setEncoderResolution(GoBildaPinpointDriver.GoBildaOdometryPods.goBILDA_4_BAR_POD);
        _pinpoint.setEncoderDirections(
                GoBildaPinpointDriver.EncoderDirection.FORWARD,
                GoBildaPinpointDriver.EncoderDirection.REVERSED
        );

        // Keep robot stationary during initialization while the Pinpoint IMU calibrates.
        _pinpoint.resetPosAndIMU();
        _pinpoint.setPosition(new Pose2D(DistanceUnit.INCH, 0, 0, AngleUnit.DEGREES, 0));

        telemetry.addLine("Pinpoint initialized (4-Bar Pods). Keep robot still until READY.");
        telemetry.addLine("Controls: A = Reset Pose | B = Recalibrate IMU & Reset Pose");
        telemetry.update();
    }

    @Override
    public void init_loop() {
        _pinpoint.update();
        telemetry.addData("Status", _pinpoint.getDeviceStatus());
        telemetry.addData("Firmware Version", _pinpoint.getDeviceVersion());
        telemetry.addLine("Keep robot stationary until Status is READY, then press PLAY.");
        telemetry.update();
    }

    @Override
    public void loop() {
        if (gamepad1.aWasPressed()) {
            _pinpoint.setPosition(new Pose2D(DistanceUnit.INCH, 0, 0, AngleUnit.DEGREES, 0));
        }

        if (gamepad1.bWasPressed()) {
            _pinpoint.resetPosAndIMU();
        }

        _pinpoint.update();
        Pose2D pose = _pinpoint.getPosition();

        telemetry.addData("Status", _pinpoint.getDeviceStatus());
        telemetry.addData("Loop Freq (Hz)", "%.1f", _pinpoint.getFrequency());
        telemetry.addLine("--- Raw Encoders (Push Forward -> +X, Left -> +Y) ---");
        telemetry.addData("Encoder X (Forward)", _pinpoint.getEncoderX());
        telemetry.addData("Encoder Y (Strafe)", _pinpoint.getEncoderY());
        telemetry.addLine("--- Pose ---");
        telemetry.addData("X (in)", "%.2f", pose.getX(DistanceUnit.INCH));
        telemetry.addData("Y (in)", "%.2f", pose.getY(DistanceUnit.INCH));
        telemetry.addData("Heading (deg)", "%.2f", pose.getHeading(AngleUnit.DEGREES));
        telemetry.addData("Vel X (in/s)", "%.2f", _pinpoint.getVelX(DistanceUnit.INCH));
        telemetry.addData("Vel Y (in/s)", "%.2f", _pinpoint.getVelY(DistanceUnit.INCH));
        telemetry.addLine("A: Reset Pose | B: Recalibrate IMU (hold robot still)");
    }
}
