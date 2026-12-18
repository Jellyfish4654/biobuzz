package org.firstinspires.ftc.teamcode.util;


import com.bylazar.telemetry.JoinedTelemetry;
import com.bylazar.telemetry.PanelsTelemetry;
import com.jellyfishbbhs.jellytest.RunJellyTest;
import com.jellyfishbbhs.jellytest.TestSet;
import com.jellyfishbbhs.jellytestplugin.PanelsJellyTest;
import com.qualcomm.robotcore.eventloop.opmode.Utility;

@Utility(name = "JellyTest", description = "Run the JellyTest OnBot test suite")
public class RunTests extends RunJellyTest {
    @Override
    public void init() {
        telemetry = new JoinedTelemetry(telemetry, PanelsTelemetry.INSTANCE.getFtcTelemetry());
        testPluginManager = PanelsJellyTest.INSTANCE.getJellyTestPlugin();
        testSets = new TestSet[]{
                new TestSet("servoTests", true),
                new TestSet("motorTests", true),
                new TestSet("sensorTests", true)
        };
        super.init();
    }
}
