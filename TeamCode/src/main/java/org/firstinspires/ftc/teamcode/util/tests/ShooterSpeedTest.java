package org.firstinspires.ftc.teamcode.util.tests;

import com.jellyfishbbhs.jellytest.OnBotTest;
import com.jellyfishbbhs.jellytest.OnBotTestInfo;
import com.pedropathing.controllers.Controller;
import com.qualcomm.hardware.lynx.LynxModule;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.Servo;

import org.firstinspires.ftc.robotcore.external.navigation.VoltageUnit;
import org.firstinspires.ftc.teamcode.framework.scoring.Scorer;
import org.firstinspires.ftc.teamcode.framework.scoring.ServoArm;

import java.util.function.DoubleConsumer;
import java.util.function.DoubleSupplier;

//@OnBotTestInfo(testSetName = "motorTests")
public class ShooterSpeedTest extends OnBotTest {
    private Controller pollenVelocityController;
    private Controller nectarVelocityController;
    private double cachedPollenPower = 0;
    private double cachedNectarPower = 0;

    private DcMotorEx pollenMotor = hardwareMap.get(DcMotorEx.class,"pollen_motor");
    private DcMotorEx nectarMotor = hardwareMap.get(DcMotorEx.class,"nectar_motor");


    public static double nectar_kV = 0;
    public static double nectar_kP = 0;
    public static double nectar_targetVel = 1866;

    public static double pollen_kV = 0;
    public static double pollen_kP = 0;
    public static double pollen_targetVel = 1866;
    @Override
    public void run() {

        long startTime = System.currentTimeMillis();
        LynxModule controlHub = hardwareMap.get(LynxModule.class, "Control Hub");
        DoubleSupplier voltage = ()-> controlHub.getInputVoltage(VoltageUnit.VOLTS);

        nectarVelocityController = Controller.sum(
                Controller.proportionalFeedforward(() -> nectar_kV * (12.0 / voltage.getAsDouble())),
                Controller.proportional(() -> nectar_kP)
        );

        pollenVelocityController = Controller.sum(
                Controller.proportionalFeedforward(() -> pollen_kV * (12.0 / voltage.getAsDouble())),
                Controller.proportional(() -> pollen_kP)
        );
        while(System.currentTimeMillis()-startTime < 5000){
            on(nectarMotor,nectarVelocityController,()->cachedNectarPower,(double z)->{cachedNectarPower=z;});
            on(pollenMotor,pollenVelocityController,()->cachedPollenPower,(double z)->{cachedPollenPower=z;});
            telemetry.addData("nectar vel:",nectarMotor.getVelocity());
            telemetry.addData("pollen vel:",pollenMotor.getVelocity());
            telemetry.update();

            if(Math.abs(nectarMotor.getVelocity()-nectar_targetVel) < 50 && Math.abs(pollenMotor.getVelocity()-pollen_targetVel) < 50){
                passTest();
                return;
            }
        }
        failTest();
    }

    private void ensureMotorPower(double desired, DcMotorEx motor, DoubleSupplier cachedMotorPowerSupplier, DoubleConsumer cachedMotorPowerSetter) {
        if (cachedMotorPowerSupplier.getAsDouble() != desired) {
            cachedMotorPowerSetter.accept(desired);
            motor.setPower(cachedMotorPowerSupplier.getAsDouble());
        }
    }

    public void on(DcMotorEx motor, Controller velocityController, DoubleSupplier cachedMotorPowerSupplier, DoubleConsumer cachedMotorPowerSetter) {
        // Hood angle offset based on velocity error (and distance?)
        ensureMotorPower(velocityController.calculate(nectar_targetVel, nectar_targetVel - motor.getVelocity()),motor,cachedMotorPowerSupplier,cachedMotorPowerSetter);
    }


    @Override
    public void postRun(int runIndex) {
        nectarMotor.setPower(0);
        pollenMotor.setPower(0);
    }

}
