package org.firstinspires.ftc.teamcode.auto;

import static com.pedropathing.ivy.commands.Commands.*;
import static com.pedropathing.ivy.groups.Groups.*;
import static com.pedropathing.ivy.pedro.PedroCommands.follow;

import com.pedropathing.api.PoseFactory;
import com.pedropathing.math.Pose;
import com.pedropathing.ivy.Command;
import com.pedropathing.ivy.Scheduler;
import com.pedropathing.paths.Path;
import com.qualcomm.hardware.limelightvision.Limelight3A;

import org.firstinspires.ftc.teamcode.framework.BaseOpMode;
import org.firstinspires.ftc.teamcode.framework.Storage;
import org.firstinspires.ftc.teamcode.framework.Vision;
import org.firstinspires.ftc.teamcode.framework.scoring.Scorer;

public abstract class BaseAuto extends BaseOpMode {
    // TODO: figure out the cleanest way to do this
    protected abstract PoseFactory allianceBasedSetup();
    protected final PoseFactory poseFactory = allianceBasedSetup();
    
    protected abstract Pose startPose();
    protected abstract Command routine();
    
    private Command builtRoutine;
    protected Vision vision; // only used in auto
    
    @Override
    public void init() {
        super.init();

        vision = new Vision(hardwareMap.get(Limelight3A.class,"limelight"));

        follower.setPose(startPose());
        follower.update();
        
        Scheduler.reset();
        builtRoutine = routine();
    }
    
    @Override
    public void start() {
        super.start();
        
        Scheduler.schedule(builtRoutine);
    }
    
    @Override
    public void loop() {
        Scheduler.execute();
        if (!Scheduler.isRunning(builtRoutine)) {
            if (Scheduler.isScheduled(builtRoutine)) {
                telemetry.addLine("\n<b><font color='red'>ERROR: Ivy routine scheduled, not running</font></b>");
            } else {
                telemetry.addLine("\n<b><font color='green'>ROUTINE FINISHED</font></b>");
            }
        }
        
        super.loop();
    }
    
    @Override
    public void stop() {
        super.stop();
        
        Scheduler.cancel(builtRoutine);
        Scheduler.reset();
    }
    
    // ↓ -------------- ↓ -------------- ↓ REUSED COMMANDS ↓ -------------- ↓ -------------- ↓
    // TODO: consolidate more fields/constants?
    
    protected Command shootWhenTipped(int[] tags, double skipRuntime, Runnable skipAction) {
        return sequential(
                waitUntil(()-> vision.areTagsVisible(tags) || getRuntime() >= skipRuntime),
                conditional(
                        ()-> getRuntime() >= skipRuntime,
                        instant(skipAction),
                        instant(scorer::shootStart)
                ),
                waitUntil(()-> scorer.mode() == Scorer.Mode.IDLE)
        );
    }
    
    protected Command followAndIntake(Path toIntake, long stationaryTimeoutMs) {
        return deadline(
                sequential(
                        follow(follower, toIntake),
                        waitMs(stationaryTimeoutMs).until(()-> Storage.balls >= 4)
                ),
                infinite(scorer::intakeSustain)
        );
    }
}
