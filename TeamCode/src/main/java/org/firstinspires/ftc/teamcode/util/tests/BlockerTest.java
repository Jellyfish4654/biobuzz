package org.firstinspires.ftc.teamcode.util.tests;

import com.jellyfishbbhs.jellytest.OnBotTest;
import com.jellyfishbbhs.jellytest.OnBotTestInfo;
import com.qualcomm.robotcore.hardware.Servo;

import org.firstinspires.ftc.teamcode.framework.scoring.ServoArm;

@OnBotTestInfo(testSetName = "servoTests")
public class BlockerTest extends OnBotTest {
    ServoArm a;
    ServoArm b;
    long sleepStartTime = 0;
    @Override
    public void preRun() {
        ServoArm b = new ServoArm(hardwareMap.get(Servo.class,"pollen_blocker"), Servo.Direction.FORWARD,  () -> ServoArm.POLLEN_POS_UP, () -> ServoArm.POLLEN_POS_DOWN);
        ServoArm a = new ServoArm(hardwareMap.get(Servo.class,"nectar_blocker"), Servo.Direction.FORWARD,  () -> ServoArm.NECTAR_POS_UP, () -> ServoArm.NECTAR_POS_DOWN);
        acceptManualApproval();
    }

    @Override
    public void loop() {
        if(System.currentTimeMillis() - sleepStartTime > 500){
            b.toggle();
            a.toggle();
            telemetry.addData("Pollen Blocker: ",b.isDown() ? "Down" : "Up");
            telemetry.addData("Nectar Blocker: ",a.isDown() ? "Down" : "Up");
            telemetry.update();
            sleepStartTime = System.currentTimeMillis();
        }
    }
}
