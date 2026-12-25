package org.firstinspires.ftc.teamcode.util.tests;

import com.jellyfishbbhs.jellytest.OnBotTest;
import com.jellyfishbbhs.jellytest.OnBotTestInfo;
import com.qualcomm.robotcore.hardware.DigitalChannel;

import org.firstinspires.ftc.teamcode.framework.scoring.BeamBreak;

@OnBotTestInfo(testSetName = "sensorTests")
public class BeamBreakTest extends OnBotTest {
    long startTime;
    int balls;
    BeamBreak sensor;

    @Override
    public void preRun() {
        sensor = new BeamBreak(hardwareMap.get(DigitalChannel.class, "intake_sensor"));
        balls = 0;
        startTime = System.currentTimeMillis();
    }

    @Override
    public void loop() {
        sensor.update();
        telemetry.addData("balls",balls);
        telemetry.update();
        if(sensor.justUnbroke()){
            balls++;
            if(balls>=3){
                passTest();
            }
            if(System.currentTimeMillis()-startTime > 60000){
                failTest();
            }
        }
    }
}
