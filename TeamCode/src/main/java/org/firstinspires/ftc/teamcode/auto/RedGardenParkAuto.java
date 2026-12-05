package org.firstinspires.ftc.teamcode.auto;

import static com.pedropathing.ivy.commands.Commands.conditional;
import static com.pedropathing.ivy.commands.Commands.instant;
import static com.pedropathing.ivy.commands.Commands.waitUntil;
import static com.pedropathing.ivy.groups.Groups.parallel;
import static com.pedropathing.ivy.groups.Groups.sequential;
import static com.pedropathing.ivy.pedro.PedroCommands.follow;

import com.bylazar.configurables.annotations.Configurable;
import com.pedropathing.api.Paths;
import com.pedropathing.api.PoseFactory;
import com.pedropathing.ivy.Command;
import com.pedropathing.ivy.groups.Groups;
import com.pedropathing.math.Pose;
import com.pedropathing.paths.Path;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;

import org.firstinspires.ftc.teamcode.framework.Storage;
import org.firstinspires.ftc.teamcode.framework.scoring.Scorer;

@Configurable
@Autonomous(name = "Red Garden Park", group = "1", preselectTeleOp = "JellyTele")
public class RedGardenParkAuto extends BaseAuto{
    @Override
    protected PoseFactory allianceBasedSetup() {
        Storage.alliance = Storage.Alliance.RED;
        return PoseFactory.degrees();
    }

    @Override
    protected Pose startPose() { return poseFactory.of(59.0, 9.0, 90.0); }

    @Override
    protected int[] getTags() { return new int[] {34, 35, 36, 37}; }
    
    Pose controlPose = poseFactory.of(30,20,0);
    Pose parkPose = poseFactory.of(14,94,0);
    Path park() {return Paths.curve(startPose(),controlPose,parkPose).linear(startPose(),parkPose);}

    @Override
    protected Command fullRoutine() {
        return follow(follower,park());
    }
}
