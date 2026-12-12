package org.firstinspires.ftc.teamcode.auto.mirrors;

import com.bylazar.configurables.annotations.Configurable;
import com.pedropathing.api.PoseFactory;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;

import org.firstinspires.ftc.teamcode.auto.RedSoloAuto;
import org.firstinspires.ftc.teamcode.framework.Storage;

@Configurable
@Autonomous(name = "Blue Solo", group = "2", preselectTeleOp = "JellyTele")
public class BlueSoloAuto extends RedSoloAuto {
    @Override
    protected PoseFactory allianceBasedSetup() {
        Storage.alliance = Storage.Alliance.BLUE;
        return PoseFactory.degrees().mirrorAroundPoint(Storage.FIELD_CENTER);
    }
}
