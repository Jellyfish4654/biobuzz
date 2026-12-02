package org.firstinspires.ftc.teamcode.util.tests;

import com.jellyfishbbhs.jellytest.OnBotTest;
import com.jellyfishbbhs.jellytest.OnBotTestInfo;
import com.qualcomm.robotcore.hardware.Servo;

import org.firstinspires.ftc.teamcode.framework.scoring.ServoArm;
import org.firstinspires.ftc.teamcode.framework.scoring.Shooter;


@OnBotTestInfo(manualPassFail = true, testSetName = "servoTests")
public class ShooterHoodTest extends OnBotTest {
    @Override
    public void run() {
        acceptManualApproval();

        ServoArm pollenHood = new ServoArm(hardwareMap.get(Servo.class,"pollen_hood"), Servo.Direction.REVERSE, () -> Shooter.POLLEN_HOOD_ORIGIN, () -> Shooter.POLLEN_HOOD_ORIGIN + Shooter.POLLEN_HOOD_RANGE);
        ServoArm nectarHood = new ServoArm(hardwareMap.get(Servo.class,"nectar_hood"), Servo.Direction.REVERSE, () -> Shooter.NECTAR_HOOD_ORIGIN, () -> Shooter.NECTAR_HOOD_ORIGIN + Shooter.NECTAR_HOOD_RANGE);

        while(!Thread.interrupted() && !done){
            pollenHood.toggle();
            nectarHood.toggle();
            telemetry.addData("Pollen Hood: ",pollenHood.isDown() ? "Down" : "Up");
            telemetry.addData("Nectar Hood: ",nectarHood.isDown() ? "Down" : "Up");
            telemetry.update();
            try {
                Thread.sleep(500);
            } catch (InterruptedException e) {
                break;
            }
        }

    }
}
