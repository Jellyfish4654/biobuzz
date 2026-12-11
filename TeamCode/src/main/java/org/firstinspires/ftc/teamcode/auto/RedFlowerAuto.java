package org.firstinspires.ftc.teamcode.auto;

import com.bylazar.configurables.annotations.Configurable;
import com.pedropathing.api.Paths;
import com.pedropathing.ivy.groups.Groups;
import com.pedropathing.paths.Path;
import com.pedropathing.api.PoseFactory;
import com.pedropathing.ivy.Command;

import static com.pedropathing.ivy.commands.Commands.conditional;
import static com.pedropathing.ivy.commands.Commands.instant;
import static com.pedropathing.ivy.commands.Commands.waitUntil;
import static com.pedropathing.ivy.groups.Groups.*;
import static com.pedropathing.ivy.pedro.PedroCommands.*;

import com.pedropathing.math.Pose;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;

import org.firstinspires.ftc.teamcode.framework.Storage;
import org.firstinspires.ftc.teamcode.framework.Vision;
import org.firstinspires.ftc.teamcode.framework.scoring.Scorer;

@Configurable
@Autonomous(name = "Red Flower", group = "1", preselectTeleOp = "JellyTele")
public class RedFlowerAuto extends BaseAuto {
    public static long TIME_TO_PARK = 26L;
    public static long INTAKE_TIMEOUT = 5000L;
    
    @Override
    protected PoseFactory allianceBasedSetup() {
        Storage.alliance = Storage.Alliance.RED;
        return PoseFactory.degrees();
    }

    @Override
    protected Pose startPose() { return poseFactory.of(59, 132.5, 270); }
    
    protected int[] getTags() { return Vision.TAGS_RED_SCORING_FLOWER; }

    boolean shouldStop = false;
    long intakeStartTime = 0L;
    
    Pose shootControlPose = poseFactory.of(59,116,0);
    Pose shootPose = poseFactory.of(40,122,302);
    Pose flowerPose = poseFactory.of(46.5,126,90);
    Pose turnPose = poseFactory.of(46.5,116,0);
    Pose parkPose = poseFactory.of(12,116,0);

    Path toShootOne() {return Paths.curve(startPose(),shootControlPose, shootPose).linear(startPose(),shootPose);}
    Path toFlower() { return Paths.path(
            Paths.line(shootPose, turnPose).linear(shootPose, flowerPose),
            Paths.line(turnPose, flowerPose).constant(flowerPose)
    );}
    Path toShootTwo() { return Paths.path(
            Paths.line(flowerPose, turnPose).constant(flowerPose),
            Paths.line(turnPose, shootPose).linear(flowerPose, shootPose)
    );}
    Path parkFromShoot() {return Paths.line(shootPose,parkPose).linear(shootPose,parkPose);}

    @Override
    protected Command routine() {
        return sequential (
                follow(follower,toShootOne()),
                instant(()->vision.start()),
                waitUntil(()->vision.areTagsVisible(getTags()) || getRuntime() >= TIME_TO_PARK),
                conditional(
                        ()->getRuntime() >= TIME_TO_PARK,
                        sequential(follow(follower, parkFromShoot()),instant(()->shouldStop=true)),
                        instant(scorer::shootStart)
                ),
                instant(vision::pause),
                waitUntil(()-> scorer.mode()== Scorer.Mode.IDLE),
                instant(()-> intakeStartTime = System.currentTimeMillis()),
                parallel(
                        follow(follower,toFlower()),
                        instant(scorer.flowerRamp::down),
                        Groups.loop(instant(scorer::intakeSustain))
                ).until(()-> Storage.balls >= 4 || System.currentTimeMillis() - intakeStartTime > INTAKE_TIMEOUT),
                follow(follower, toShootTwo()),
                instant(()->vision.start()),
                waitUntil(()->vision.areTagsVisible(getTags()) || getRuntime() >= TIME_TO_PARK), // TODO: this wait should be redundant, ask Jamie
                conditional(
                        ()->getRuntime() >= TIME_TO_PARK,
                        sequential(follow(follower, parkFromShoot()),instant(()->shouldStop=true)),
                        instant(scorer::shootStart)
                ),
                waitUntil(()-> scorer.mode()==Scorer.Mode.IDLE),
                follow(follower,parkFromShoot())
        ).until(()->shouldStop);
    }
}
