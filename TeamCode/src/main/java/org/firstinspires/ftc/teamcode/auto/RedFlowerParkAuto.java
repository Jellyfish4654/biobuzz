package org.firstinspires.ftc.teamcode.auto;

import static com.pedropathing.ivy.groups.Groups.sequential;
import static com.pedropathing.ivy.pedro.PedroCommands.follow;

import com.bylazar.configurables.annotations.Configurable;
import com.pedropathing.api.Paths;
import com.pedropathing.api.PoseFactory;
import com.pedropathing.ivy.Command;
import com.pedropathing.math.Pose;
import com.pedropathing.paths.Path;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;

import org.firstinspires.ftc.teamcode.framework.Storage;

@Configurable
@Autonomous(name = "Red Flower Park", group = "1", preselectTeleOp = "JellyTele")
public class RedFlowerParkAuto extends BaseAuto{
    @Override
    protected PoseFactory allianceBasedSetup() {
        Storage.alliance = Storage.Alliance.RED;
        return PoseFactory.degrees();
    }

    @Override
    protected Pose startPose() { return poseFactory.of(59, 132.5, 270); }

    @Override
    protected int[] getTags() { return new int[] {30, 31, 32, 33}; }
    
    Pose controlPose = poseFactory.of(59,116,0);
    Pose parkPose = poseFactory.of(14,116,0);

    Path park() {return Paths.curve(startPose(),controlPose,parkPose).linear(startPose(), parkPose);}

    @Override
    protected Command fullRoutine() {
        return follow(follower,park());
    }
}
