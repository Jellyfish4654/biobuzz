package org.firstinspires.ftc.teamcode.auto;

import com.bylazar.configurables.annotations.Configurable;
import com.pedropathing.api.Paths;
import com.pedropathing.ivy.groups.Groups;
import com.pedropathing.paths.Path;
import com.pedropathing.api.PoseFactory;
import com.pedropathing.ivy.Command;

import static com.pedropathing.ivy.commands.Commands.*;
import static com.pedropathing.ivy.groups.Groups.*;
import static com.pedropathing.ivy.pedro.PedroCommands.*;

import com.pedropathing.math.Pose;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;

import org.firstinspires.ftc.teamcode.framework.Storage;
import org.firstinspires.ftc.teamcode.framework.Vision;
import org.firstinspires.ftc.teamcode.framework.scoring.Scorer;

@Configurable
@Autonomous(name = "Red Garden", group = "1", preselectTeleOp = "JellyTele")
public class RedGardenAuto extends BaseAuto {
    public static double TIME_TO_PARK = 26;
    public static long INTAKE_TIMEOUT = 6000L;
    
    @Override
    protected PoseFactory allianceBasedSetup() {
        Storage.alliance = Storage.Alliance.RED;
        return PoseFactory.degrees();
    }

    @Override
    protected Pose startPose() { return poseFactory.of(59.0, 9.0, 90); }
    
    protected int[] getTags() { return Vision.TAGS_RED_AUDIENCE_GARDEN; }

    boolean shouldStop = false;
    long intakeStartTime = 0L;
    
    Pose shootPose = poseFactory.of(31,24,56);
    Pose gardenPose = poseFactory.of(8,13,270);
    Pose gardenControlPose = poseFactory.of(20,50,0);
    Pose flowerPose = poseFactory.of(11.5,47,181);
    Pose parkPose = poseFactory.of(10,91,0);
    Pose parkControlPose = poseFactory.of(18,20,0);
    
    Path toShootZero() {return Paths.line(startPose(),shootPose).linear(startPose(),shootPose);}
    Path toGarden() {return Paths.curve(shootPose,gardenControlPose,gardenPose).linear(shootPose,gardenPose);}
    Path toShootOne() {return Paths.curve(gardenPose, gardenControlPose, shootPose).linear(gardenPose, shootPose);}
    Path toFlower() {return Paths.line(shootPose,flowerPose).linear(shootPose,flowerPose);}
    Path toShootTwo() {return Paths.line(flowerPose, shootPose).linear(flowerPose, shootPose);}
    Path parkFromShoot() {return Paths.curve(shootPose,parkControlPose,parkPose).linear(shootPose,parkPose);}

    @Override
    protected Command routine() {
        //CommandBuilder/.until could be used instead of waitUntil, but that's noah's prerogative -- this may be more readable.
        return sequential(
            follow(follower,toShootZero()),
            instant(scorer::shootStart),
            waitUntil(()-> scorer.mode()==Scorer.Mode.IDLE),
            instant(()-> intakeStartTime = System.currentTimeMillis()),
            parallel(
                    follow(follower,toGarden()),
                    Groups.loop(instant(scorer::intakeSustain))
            ).until(()-> Storage.balls >= 4 || System.currentTimeMillis() - intakeStartTime > INTAKE_TIMEOUT),
            follow(follower, toShootOne()),
            instant(()->vision.start()),
            waitUntil(()->vision.areTagsVisible(getTags()) || getRuntime() >= TIME_TO_PARK),
            conditional(
                    ()->getRuntime() >= TIME_TO_PARK,
                    sequential(follow(follower, parkFromShoot()),instant(()->shouldStop=true)),
                    instant(scorer::shootStart)
            ),
            instant(vision::pause),
            waitUntil(()-> scorer.mode()==Scorer.Mode.IDLE),
            instant(()-> intakeStartTime = System.currentTimeMillis()),
            parallel(
                follow(follower,toFlower()),
                instant(scorer.flowerRamp::toggle), // TODO: switch this to on or off (for all AUTOS)
                Groups.loop(instant(scorer::intakeSustain))
            ).until(()-> Storage.balls >= 4 || System.currentTimeMillis() - intakeStartTime > INTAKE_TIMEOUT),
            follow(follower,toShootTwo()),
            instant(()->vision.start()),
            waitUntil(()-> vision.areTagsVisible(getTags()) || getRuntime() >= TIME_TO_PARK),
            conditional(
                    ()->getRuntime() >= TIME_TO_PARK,
                    sequential(follow(follower, parkFromShoot()),instant(()->shouldStop=true)),
                    instant(scorer::shootStart)
            ),
            instant(vision::stop),
            waitUntil(()-> scorer.mode()==Scorer.Mode.IDLE),
            follow(follower,parkFromShoot())
        ).until(()->shouldStop);
    }
}
