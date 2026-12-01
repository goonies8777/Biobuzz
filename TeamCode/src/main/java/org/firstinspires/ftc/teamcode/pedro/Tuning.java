package org.firstinspires.ftc.teamcode.pedro;

import com.pedropathing.tuning.autotune.Procedure;
import com.pedropathing.tuning.autotune.Tuner;

import org.firstinspires.ftc.teamcode.pedro.procedures.MecanumTuner;
import org.firstinspires.ftc.teamcode.pedro.procedures.PinpointTuner;

public class Tuning {
    @Tuner(name = "Pinpoint Tuner")
    public static Procedure pinpointTuner() {
        return new PinpointTuner();
    }

    @Tuner(name = "Mecanum Tuner")
    public static Procedure mecanumTuner() {
        return new MecanumTuner();
    }

    // After running Pinpoint Tuner and Mecanum Tuner and adding their generated
    // configs to Constants.java, register ForesightTuner and Tests here:
    //
    // @Tuner(name = "Foresight Tuner")
    // public static Procedure foresightTuner() {
    //     return new ForesightTuner(Constants::createLocalizer, Constants::createDrivetrain);
    // }
    //
    // @Tuner(name = "Tests")
    // public static Procedure tests() {
    //     return new Tests(Constants::createDrivetrain, Constants::createLocalizer, Constants::createAlgorithm);
    // }
}
