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
@Autonomous(name = "Red Garden", group = "1", preselectTeleOp = "JellyTele")
public class RedGardenAuto extends BaseAuto {
    public static double SKIP_TO_PARK_SEC = 26;
    public static long GARDEN_INTAKE_TIMEOUT_MS = 6000L, FLOWER_INTAKE_TIMEOUT_MS = 4000L;
    
    @Override
    protected PoseFactory allianceBasedSetup() {
        Storage.alliance = Storage.Alliance.RED;
        return PoseFactory.degrees();
    }

    @Override
    protected Pose startPose() { return poseFactory.of(59.0, 9.0, 90); }
    
    protected int[] getTags() { return Vision.TAGS_RED_AUDIENCE_GARDEN; }

    boolean skipToPark = false;
    
    Pose shootPose = poseFactory.of(31,24,56);
    Pose gardenPose = poseFactory.of(8,13,270);
    Pose gardenControlPose = poseFactory.of(20,50,0);
    Pose flowerPose = poseFactory.of(11.5,47,181);
    Pose parkPose = poseFactory.of(10,91,0);
    Pose parkControlPose = poseFactory.of(18,20,0);
    
    Path toShootOne() {return Paths.line(startPose(),shootPose).linear(startPose(),shootPose);}
    Path toGarden() {return Paths.curve(shootPose,gardenControlPose,gardenPose).linear(shootPose,gardenPose);}
    Path toShootTwo() {return Paths.curve(gardenPose, gardenControlPose, shootPose).linear(gardenPose, shootPose);}
    Path toFlower() {return Paths.line(shootPose,flowerPose).linear(shootPose,flowerPose);}
    Path toShootThree() {return Paths.line(flowerPose, shootPose).linear(flowerPose, shootPose);}
    Path parkFromShoot() {return Paths.curve(shootPose,parkControlPose,parkPose).linear(shootPose,parkPose);}

    @Override
    protected Command routine() {
        return sequential(
                sequential(
                        follow(follower, toShootOne()),
                        shootWhenTipped(getTags(), SKIP_TO_PARK_SEC, ()-> skipToPark = true), // TODO: make this not check vision?
                        followAndIntake(toGarden(), GARDEN_INTAKE_TIMEOUT_MS),
                        follow(follower, toShootTwo()),
                        shootWhenTipped(getTags(), SKIP_TO_PARK_SEC, ()-> skipToPark = true),
                        instant(scorer.flowerRamp::down),
                        followAndIntake(toFlower(), FLOWER_INTAKE_TIMEOUT_MS),
                        follow(follower, toShootThree()),
                        instant(scorer.flowerRamp::up), // TODO: everything intaked by now?
                        shootWhenTipped(getTags(), SKIP_TO_PARK_SEC, ()-> skipToPark = true)
                ).until(()-> skipToPark),
                follow(follower, parkFromShoot())
        );
    }
}
