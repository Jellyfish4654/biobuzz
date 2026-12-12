package org.firstinspires.ftc.teamcode.auto.mirrors;

import com.bylazar.configurables.annotations.Configurable;
import com.pedropathing.api.PoseFactory;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;

import org.firstinspires.ftc.teamcode.auto.RedFlowerParkAuto;
import org.firstinspires.ftc.teamcode.framework.Storage;

@Configurable
@Autonomous(name = "Blue Flower Park", group = "2", preselectTeleOp = "JellyTele")
public class BlueFlowerParkAuto extends RedFlowerParkAuto {
    @Override
    protected PoseFactory allianceBasedSetup() {
        Storage.alliance = Storage.Alliance.BLUE;
        return PoseFactory.degrees().mirrorAroundPoint(Storage.FIELD_CENTER);
    }
}
