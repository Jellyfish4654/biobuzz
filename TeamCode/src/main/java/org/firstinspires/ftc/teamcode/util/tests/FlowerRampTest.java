package org.firstinspires.ftc.teamcode.util.tests;

import com.jellyfishbbhs.jellytest.OnBotTest;
import com.jellyfishbbhs.jellytest.OnBotTestInfo;
import com.qualcomm.robotcore.hardware.Servo;

import org.firstinspires.ftc.teamcode.framework.scoring.ServoArm;

@OnBotTestInfo(testSetName = "servoTests")
public class FlowerRampTest extends OnBotTest {
    ServoArm b;
    long sleepTime = 0;
    @Override
    public void preRun() {
        b = new ServoArm(hardwareMap.get(Servo.class,"flower_ramp"), Servo.Direction.FORWARD, () -> ServoArm.FLOWER_POS_UP, () -> ServoArm.FLOWER_POS_DOWN);
        acceptManualApproval();
    }

    @Override
    public void loop() {
        if(System.currentTimeMillis()-sleepTime > 500) {
            b.toggle();
            telemetry.addData("Flower Ramp: ", b.isDown() ? "Down" : "Up");
            telemetry.update();
            sleepTime = System.currentTimeMillis();
        }
    }
}
