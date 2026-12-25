package org.firstinspires.ftc.teamcode.util.tests;

import com.jellyfishbbhs.jellytest.OnBotTest;
import com.jellyfishbbhs.jellytest.OnBotTestInfo;
import com.qualcomm.hardware.limelightvision.Limelight3A;

import org.firstinspires.ftc.teamcode.framework.Vision;

@OnBotTestInfo(testSetName = "sensorTests")
public class VisionTest extends OnBotTest {
    Vision v;
    long start;
    @Override
    public void preRun() {
        start = System.currentTimeMillis();
        v = new Vision(hardwareMap.get(Limelight3A.class,"limelight"));
        v.setPipeline(0);
        v.start();
    }

    @Override
    public void loop() {
        //red flower tags
        if(v.areTagsVisible(new int[]{30, 31, 32, 33})){
            passTest();
            return;
        }
        if(System.currentTimeMillis() - start >= 100000){
            failTest();
        }
    }

    @Override
    public void postRun() {
        v.stop();
    }
}
