package org.firstinspires.ftc.teamcode.Goonies.BioBuzz;

import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.Goonies.Common.AllianceColor;

@TeleOp(group = "Goonies", name = BioBuzzTeleOpMode.RED_OPMODE_NAME)
public class BioBuzz_Red_TeleOpMode extends BioBuzzTeleOpMode {
    @Override
    protected AllianceColor getAllianceColor() {
        return AllianceColor.RED;
    }
}
