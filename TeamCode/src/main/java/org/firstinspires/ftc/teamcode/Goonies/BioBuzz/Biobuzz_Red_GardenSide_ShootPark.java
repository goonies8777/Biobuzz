package org.firstinspires.ftc.teamcode.Goonies.BioBuzz;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;

import org.firstinspires.ftc.teamcode.Goonies.Common.AllianceColor;

@Autonomous(name="Pollenator: Red Garden Shoot and Park", group="Goonies - Auto", preselectTeleOp=BioBuzzTeleOpMode.RED_OPMODE_NAME)
public class Biobuzz_Red_GardenSide_ShootPark extends Biobuzz_GardenSide_ShootPark {
    @Override
    protected AllianceColor getAllianceColor() {
        return AllianceColor.RED;
    }
}
