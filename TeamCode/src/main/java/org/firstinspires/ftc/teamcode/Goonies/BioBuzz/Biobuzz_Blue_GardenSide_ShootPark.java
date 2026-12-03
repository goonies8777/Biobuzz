package org.firstinspires.ftc.teamcode.Goonies.BioBuzz;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;

import org.firstinspires.ftc.teamcode.Goonies.Common.AllianceColor;

@Autonomous(name="Pollenator: Blue Garden Shoot and Park", group="Goonies - Auto", preselectTeleOp=BioBuzzTeleOpMode.BLUE_OPMODE_NAME)
public class Biobuzz_Blue_GardenSide_ShootPark extends Biobuzz_GardenSide_ShootPark {
    @Override
    protected AllianceColor getAllianceColor() {
        return AllianceColor.BLUE;
    }
}
