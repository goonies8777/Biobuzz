package org.firstinspires.ftc.teamcode.Goonies.BioBuzz;

import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.Goonies.Common.AllianceColor;

@TeleOp(group = "Goonies", name = BioBuzzTeleOpMode.BLUE_OPMODE_NAME)
public class BioBuzz_Blue_TeleOpMode extends BioBuzzTeleOpMode {
    @Override
    protected AllianceColor getAllianceColor() {
        return AllianceColor.BLUE;
    }
}
