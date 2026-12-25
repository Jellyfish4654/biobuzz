package org.firstinspires.ftc.teamcode.util.tests;

import com.jellyfishbbhs.jellytest.OnBotTest;
import com.jellyfishbbhs.jellytest.OnBotTestInfo;
import com.qualcomm.robotcore.hardware.Servo;

import org.firstinspires.ftc.teamcode.framework.scoring.ServoArm;
import org.firstinspires.ftc.teamcode.framework.scoring.Shooter;


@OnBotTestInfo(testSetName = "servoTests")
public class ShooterHoodTest extends OnBotTest {
    ServoArm pollenHood;
    ServoArm nectarHood;
    long sleepTime = 0;
    @Override
    public void preRun() {
        acceptManualApproval();

        pollenHood = new ServoArm(hardwareMap.get(Servo.class,"pollen_hood"), Servo.Direction.REVERSE, () -> Shooter.POLLEN_HOOD_ORIGIN, () -> Shooter.POLLEN_HOOD_ORIGIN + Shooter.POLLEN_HOOD_RANGE);
        nectarHood = new ServoArm(hardwareMap.get(Servo.class,"nectar_hood"), Servo.Direction.REVERSE, () -> Shooter.NECTAR_HOOD_ORIGIN, () -> Shooter.NECTAR_HOOD_ORIGIN + Shooter.NECTAR_HOOD_RANGE);
    }

    @Override
    public void loop() {
        if(System.currentTimeMillis()-sleepTime > 500){
            pollenHood.toggle();
            nectarHood.toggle();
            telemetry.addData("Pollen Hood: ",pollenHood.isDown() ? "Down" : "Up");
            telemetry.addData("Nectar Hood: ",nectarHood.isDown() ? "Down" : "Up");
            telemetry.update();
            sleepTime = System.currentTimeMillis();
        }
    }
}
