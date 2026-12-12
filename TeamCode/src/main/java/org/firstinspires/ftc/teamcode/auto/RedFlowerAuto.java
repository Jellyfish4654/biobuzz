package org.firstinspires.ftc.teamcode.auto;

import static com.pedropathing.ivy.commands.Commands.*;
import static com.pedropathing.ivy.groups.Groups.*;
import static com.pedropathing.ivy.pedro.PedroCommands.follow;

import com.bylazar.configurables.annotations.Configurable;
import com.pedropathing.api.Paths;
import com.pedropathing.paths.Path;
import com.pedropathing.api.PoseFactory;
import com.pedropathing.ivy.Command;
import com.pedropathing.math.Pose;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;

import org.firstinspires.ftc.teamcode.framework.Storage;
import org.firstinspires.ftc.teamcode.framework.Vision;

@Configurable
@Autonomous(name = "Red Flower", group = "1", preselectTeleOp = "JellyTele")
public class RedFlowerAuto extends BaseAuto {
    public static double SKIP_TO_PARK_SEC = 26;
    
    @Override
    protected PoseFactory allianceBasedSetup() {
        Storage.alliance = Storage.Alliance.RED;
        return PoseFactory.degrees();
    }

    @Override
    protected Pose startPose() { return poseFactory.of(59, 132.5, 270); }
    
    protected int[] getTags() { return Vision.TAGS_RED_SCORING_FLOWER; }
    
    boolean skipToPark = false;
    
    Pose shootControlPose = poseFactory.of(59,116,0);
    Pose shootPose = poseFactory.of(40,122,302);
    Pose flowerPose = poseFactory.of(46.5,126,90);
    Pose turnPose = poseFactory.of(46.5,116,0);
    Pose parkPose = poseFactory.of(12,116,0);

    Path toShootOne() { return Paths.curve(startPose(), shootControlPose, shootPose).linear(startPose(), shootPose); }
    Path toFlower() { return Paths.path(
            Paths.line(shootPose, turnPose).linear(shootPose, flowerPose),
            Paths.line(turnPose, flowerPose).constant(flowerPose)
    );}
    Path toShootTwo() { return Paths.path(
            Paths.line(flowerPose, turnPose).constant(flowerPose),
            Paths.line(turnPose, shootPose).linear(flowerPose, shootPose)
    );}
    Path parkFromShoot() { return Paths.line(shootPose, parkPose).linear(shootPose, parkPose); }

    @Override
    protected Command routine() {
        return sequential(
                sequential(
                        follow(follower, toShootOne()),
                        shootWhenTipped(getTags(), SKIP_TO_PARK_SEC, ()-> skipToPark = true),
                        instant(scorer.flowerRamp::down),
                        followAndIntake(toFlower(), FLOWER_INTAKE_TIMEOUT_MS),
                        parallel( // TODO: completion is good? use this in more place?
                                follow(follower, toShootTwo()),
                                waitUntil(()-> follower.completion() >= 0.4).then(instant(scorer.flowerRamp::up))
                        ),
                        shootWhenTipped(getTags(), SKIP_TO_PARK_SEC, ()-> skipToPark = true)
                ).until(()-> skipToPark),
                follow(follower, parkFromShoot())
        );
    }
}
