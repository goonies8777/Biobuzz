package org.firstinspires.ftc.teamcode.Goonies.Autonomous;

import java.util.function.BooleanSupplier;

public interface IAutonomousDriveTrain {
    void driveForwardForMilliseconds(int milliseconds, BooleanSupplier isActive);
    void driveBackwardForMilliseconds(int milliseconds, BooleanSupplier isActive);
    void driveLeftForMilliseconds(int milliseconds, BooleanSupplier isActive);
    void driveRightForMilliseconds(int milliseconds, BooleanSupplier isActive);
    void strafeRightForMilliseconds(int milliseconds, BooleanSupplier isActive);
    void strafeLeftForMilliseconds(int milliseconds, BooleanSupplier isActive);
}
