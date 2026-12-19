package org.firstinspires.ftc.teamcode.util.tests;

import com.jellyfishbbhs.jellytest.OnBotTest;
import com.jellyfishbbhs.jellytest.OnBotTestInfo;
import com.qualcomm.robotcore.hardware.Servo;

import org.firstinspires.ftc.teamcode.framework.scoring.ServoArm;

@OnBotTestInfo(testSetName = "servoTests")
public class BlockerTest extends OnBotTest {
    @Override
    public void run() {
        ServoArm b = new ServoArm(hardwareMap.get(Servo.class,"pollen_blocker"), Servo.Direction.FORWARD,  () -> ServoArm.POLLEN_POS_UP, () -> ServoArm.POLLEN_POS_DOWN);
        ServoArm a = new ServoArm(hardwareMap.get(Servo.class,"nectar_blocker"), Servo.Direction.FORWARD,  () -> ServoArm.NECTAR_POS_UP, () -> ServoArm.NECTAR_POS_DOWN);
        acceptManualApproval();
        while(testIsRunning()){
            b.toggle();
            a.toggle();
            telemetry.addData("Pollen Blocker: ",b.isDown() ? "Down" : "Up");
            telemetry.addData("Nectar Blocker: ",a.isDown() ? "Down" : "Up");
            telemetry.update();
            sleep(500);
        }
    }
}
