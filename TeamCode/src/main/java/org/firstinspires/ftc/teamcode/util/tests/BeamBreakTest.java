package org.firstinspires.ftc.teamcode.util.tests;

import com.jellyfishbbhs.jellytest.OnBotTest;
import com.jellyfishbbhs.jellytest.OnBotTestInfo;
import com.qualcomm.robotcore.hardware.DigitalChannel;

import org.firstinspires.ftc.teamcode.framework.scoring.BeamBreak;

@OnBotTestInfo(testSetName = "sensorTests")
public class BeamBreakTest extends OnBotTest {

    @Override
    public void run() {
        BeamBreak sensor = new BeamBreak(hardwareMap.get(DigitalChannel.class, "intake_sensor"));
        int balls = 0;
        long startTime = System.currentTimeMillis();
        while(!Thread.interrupted() && !done){
            sensor.update();
            telemetry.addData("balls",balls);
            telemetry.update();
            if(sensor.justUnbroke()){
                balls++;
                if(balls>=3){
                    passTest();
                    return;
                }
                if(System.currentTimeMillis()-startTime > 60000){
                    failTest();
                    return;
                }
            }
        }

    }
}
