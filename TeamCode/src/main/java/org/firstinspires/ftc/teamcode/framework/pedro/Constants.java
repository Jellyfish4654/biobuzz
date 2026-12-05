package org.firstinspires.ftc.teamcode.framework.pedro;

import com.pedropathing.algorithm.Foresight;
import com.pedropathing.algorithm.ForesightConfig;
import com.pedropathing.controllers.Controller;
import com.pedropathing.follower.Follower;
import com.pedropathing.math.Matrix;
import com.pedropathing.math.Vector2D;
import com.pedropathing.revhub.drivetrains.Mecanum;
import com.pedropathing.revhub.drivetrains.MecanumConfig;
import com.pedropathing.revhub.localizers.PinpointConfig;
import com.pedropathing.revhub.localizers.PinpointLocalizer;
import com.qualcomm.hardware.gobilda.GoBildaPinpointDriver;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;

public class Constants {
    public static PinpointConfig localizerConfig = new PinpointConfig(c -> {
        c.name.set("pinpoint");
        c.podType.set(GoBildaPinpointDriver.GoBildaOdometryPods.goBILDA_SWINGARM_POD);
        
        // CAD 10/23
        c.offsetUnits.set(DistanceUnit.MM);
        c.xPodOffset.set(4.0); // X (forward) pod's distance left of the center of rotation
        c.yPodOffset.set(-90.3); // Y (Strafe) pod's distance forward of the center of rotation
        
        // Spring 2026 Team Fish bot
//        c.offsetUnits.set(DistanceUnit.INCH);
//        c.xPodOffset.set(-0.25); // found with tape measure
//        c.yPodOffset.set(-4.00625); // found with tape measure
        
        c.xPodDirection.set(GoBildaPinpointDriver.EncoderDirection.FORWARD);
        c.yPodDirection.set(GoBildaPinpointDriver.EncoderDirection.REVERSED);

//        c.encoderResolutionUnit.set(DistanceUnit.INCH);
//        c.ticksPerUnit.set(OptionalDouble.of(337.909515460958)); // found with AutoTune
    });
    
    public static MecanumConfig drivetrainConfig = new MecanumConfig(c -> {
        c.frontLeftName.set("drive_fl");
        c.frontLeftDirection.set(DcMotorSimple.Direction.REVERSE);
        
        c.frontRightName.set("drive_fr");
        c.frontRightDirection.set(DcMotorSimple.Direction.FORWARD);
        
        c.backLeftName.set("drive_bl");
        c.backLeftDirection.set(DcMotorSimple.Direction.REVERSE);
        
        c.backRightName.set("drive_br");
        c.backRightDirection.set(DcMotorSimple.Direction.FORWARD);
        
        c.manualBrakeMode.set(false);
        c.powerThreshold.set(0.001);
    });
    
    public static ForesightConfig foresightConfig = new ForesightConfig(c -> {
                Controller primaryTranslationalForward = Controller.proportional(0.5378317523198326);
                Controller secondaryTranslationalForward = Controller.proportional(0.19871446135307927);
                Controller primaryTranslationalLateral = Controller.proportional(1.3990865423411618);
                Controller secondaryTranslationalLateral = Controller.proportional(0.5169250931141318);
                
                c.forwardTranslational.set(Controller.piecewise(secondaryTranslationalForward).put(2.5, primaryTranslationalForward));
                c.strafeTranslational.set(Controller.piecewise(secondaryTranslationalLateral).put(2.5, primaryTranslationalLateral));
                
                c.coast.set(Controller.proportionalFeedforward(0.018571804146516203));
                c.brake.set(Controller.proportionalFeedforward(0.01578603352453877));
                
                c.headingFeedback.set(Controller.proportional(1.5)); // AutoTune shaky: 8.028188607936693
                c.headingBrakeCoefficients.set(Vector2D.cartesian(0.048859138953483754, 0.004783203386449967));
                
                c.linearBrakeCoefficients.set(Matrix.diag(0.08263207773542736, 0.05359322546035974));
                c.quadraticBrakeCoefficients.set(Matrix.diag(0.0014278543934263302, 0.001649348871476538));
                
                c.maxAchievableForwardVelocity.set(64.0668578026305);
                c.maxAchievableStrafeVelocity.set(46.884503414609085);
                c.naturalForwardDeceleration.set(52.80995152165223);
                c.naturalStrafeDeceleration.set(94.45229084703203);
                
                c.brakeAggression.set(0.95);
    });

    public static Follower createFollower(HardwareMap hardwareMap) {
        return new Follower(
                new PinpointLocalizer(hardwareMap, localizerConfig),
                new Mecanum(hardwareMap, drivetrainConfig),
                new Foresight(foresightConfig)
        );
    }
}
