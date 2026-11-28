package org.firstinspires.ftc.teamcode.util;

import com.bylazar.configurables.annotations.Configurable;
import com.pedropathing.controllers.Controller;
import com.qualcomm.hardware.lynx.LynxModule;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.Utility;
import com.qualcomm.robotcore.hardware.DcMotorEx;

import org.firstinspires.ftc.robotcore.external.navigation.VoltageUnit;

import java.util.function.DoubleSupplier;

@Utility(name = "Velocity tuner", description = "Tune the velocity, kV, and kP for the shooter motors")
@Configurable
public class VelocityTuner extends OpMode {
    private DcMotorEx motor;
    private Controller velocityController;
    private double cachedMotorPower = 0;

    public static double kV = 0;
    public static double kP = 0;
    public static double targetVel = 0;


    @Override
    public void init() {
        motor = hardwareMap.get(DcMotorEx.class, "shooter_motor"); // Might need to be changed for pollen/nectar
        LynxModule controlHub = hardwareMap.get(LynxModule.class, "Control Hub");
        DoubleSupplier voltage = ()-> controlHub.getInputVoltage(VoltageUnit.VOLTS);
        velocityController = Controller.sum(
                Controller.proportionalFeedforward(() -> kV * (12.0 / voltage.getAsDouble())),
                Controller.proportional(() -> kP)
        );
    }


    private void ensureMotorPower(double desired) {
        if (cachedMotorPower != desired) {
            cachedMotorPower = desired;
            motor.setPower(cachedMotorPower);
        }
    }

    public void on() {
        // Hood angle offset based on velocity error (and distance?)
        ensureMotorPower(velocityController.calculate(targetVel, targetVel - motor.getVelocity()));
    }

    public void off() {
        ensureMotorPower(0);
    }

    @Override
    public void loop() {
        telemetry.addData("Motor Power", cachedMotorPower);
        if (gamepad1.squareWasPressed()) {
            on();
        }
        if (gamepad2.xWasPressed()) {
            off();
        }
    }
}
