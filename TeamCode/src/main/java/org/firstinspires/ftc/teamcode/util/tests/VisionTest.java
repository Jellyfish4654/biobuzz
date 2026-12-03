package org.firstinspires.ftc.teamcode.util.tests;

import com.jellyfishbbhs.jellytest.OnBotTest;
import com.jellyfishbbhs.jellytest.OnBotTestInfo;
import com.qualcomm.hardware.limelightvision.Limelight3A;

import org.firstinspires.ftc.teamcode.framework.Vision;

@OnBotTestInfo(testSetName = "sensorTests")
public class VisionTest extends OnBotTest {
    Vision v;
    @Override
    public void run() {
        long start = System.currentTimeMillis();
        v  = new Vision(hardwareMap.get(Limelight3A.class,"limelight"));
        v.setPipeline(0);
        v.start();

        while(System.currentTimeMillis() - start < 100000){
            //red flower tags
            if(v.areTagsVisible(new int[]{30, 31, 32, 33})){
                passTest();
                return;
            }
        }


        failTest();
    }

    @Override
    public void postRun(int runIndex) {
        v.stop();
    }
}
