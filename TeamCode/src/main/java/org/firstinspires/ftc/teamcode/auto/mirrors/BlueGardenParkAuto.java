package org.firstinspires.ftc.teamcode.auto.mirrors;

import com.pedropathing.api.PoseFactory;

import org.firstinspires.ftc.teamcode.auto.RedGardenParkAuto;
import org.firstinspires.ftc.teamcode.framework.Storage;

public class BlueGardenParkAuto extends RedGardenParkAuto {
    @Override
    protected PoseFactory allianceBasedSetup() {
        Storage.alliance = Storage.Alliance.BLUE;
        return PoseFactory.degrees().rotateAround(70.75,70.75,180);
    }
}
