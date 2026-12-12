package org.firstinspires.ftc.teamcode.auto.mirrors;

import com.bylazar.configurables.annotations.Configurable;
import com.pedropathing.api.PoseFactory;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;

import org.firstinspires.ftc.teamcode.auto.RedFlowerAuto;
import org.firstinspires.ftc.teamcode.framework.Storage;
import org.firstinspires.ftc.teamcode.framework.Vision;

@Configurable
@Autonomous(name = "Blue Flower", group = "2", preselectTeleOp = "JellyTele")
public class BlueFlowerAuto extends RedFlowerAuto {
    @Override
    protected PoseFactory allianceBasedSetup() {
        Storage.alliance = Storage.Alliance.BLUE;
        return PoseFactory.degrees().mirrorAroundPoint(Storage.FIELD_CENTER);
    }

    @Override
    protected int[] getTags() { return Vision.TAGS_BLUE_AUDIENCE_FLOWER; }
}
