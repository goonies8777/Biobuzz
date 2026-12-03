package org.firstinspires.ftc.teamcode;

import static com.pedropathing.api.Paths.*;
import com.pedropathing.api.Paths;

import com.pedropathing.api.PoseFactory;
import com.pedropathing.follower.Follower;
import com.pedropathing.math.Pose;
import com.pedropathing.paths.Path;
import com.pedropathing.ivy.Command;
import com.pedropathing.ivy.Scheduler;
import static com.pedropathing.ivy.Scheduler.schedule;
import static com.pedropathing.ivy.commands.Commands.*;
import static com.pedropathing.ivy.groups.Groups.sequential;
import static com.pedropathing.ivy.pedro.PedroCommands.follow;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;

import org.firstinspires.ftc.teamcode.pedro.Constants;

@Autonomous(name = "SamplePedroAuto", group = "Goonies - Auto")
public class SamplePedroAuto extends LinearOpMode {

    private Follower follower;

    private final PoseFactory poseFactory = PoseFactory.degrees();

    private final Pose start = poseFactory.of(62.0, 8.5, 270);
    private final Pose lineUpShot = poseFactory.of(62.0, 28.0, 270);
    private final Pose strafeTowardsGardenStart = poseFactory.of(62.0, 28.0, 270);
    private final Pose strafeTowardsGarden = poseFactory.of(30, 28.0, 270);
    private final Pose goParkStart = poseFactory.of(30, 28.0, 270);
    private final Pose goPark = poseFactory.of(15, 96, 0);

    // Autonomous routine
    public Command autoRoutine() {
        return sequential(
                follow(follower, lineUpShot()),
                follow(follower, strafeTowardsGarden()),
                follow(follower, goPark())
        );
    }

    @Override
    public void runOpMode() {
        Scheduler.reset();
        follower = Constants.create(hardwareMap);
        follower.setPose(start);
        follower.update();

        waitForStart();
        schedule(autoRoutine());

        while (opModeIsActive()) {
            follower.update();
            Scheduler.execute();

            telemetry.addData("x", follower.pose().x());
            telemetry.addData("y", follower.pose().y());
            telemetry.addData("heading", follower.pose().heading());

            if (follower.currentPath() != null) {
                telemetry.addData("Current path distance remaining", follower.distanceToEndpoint());
                telemetry.addData("Path number", follower.pathIndex());
            }

            telemetry.update();
        }
    }

    public Path lineUpShot() {
        return Paths.line(start, lineUpShot).linear(start, lineUpShot);
    }

    public Path strafeTowardsGarden() {
        return Paths.line(strafeTowardsGardenStart, strafeTowardsGarden).linear(strafeTowardsGardenStart, strafeTowardsGarden);
    }

    public Path goPark() {
        return Paths.line(goParkStart, goPark).linear(goParkStart, goPark);
    }
}
