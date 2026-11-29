package org.firstinspires.ftc.teamcode.util;

import com.bylazar.configurables.annotations.Configurable;
import com.bylazar.telemetry.JoinedTelemetry;
import com.bylazar.telemetry.PanelsTelemetry;
import com.pedropathing.controllers.Controller;
import com.qualcomm.hardware.lynx.LynxModule;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.Utility;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.Servo;

import org.firstinspires.ftc.robotcore.external.navigation.VoltageUnit;
import org.firstinspires.ftc.teamcode.framework.scoring.ServoArm;
import org.firstinspires.ftc.teamcode.framework.scoring.Shooter;

import java.util.function.DoubleSupplier;

@Utility(name = "Pollen shooter tuner", description = "Tune hood angle + velocity, kV, and kP")
@Configurable
public class PollenShooterTuner extends OpMode {
    private Servo servo;
    private ServoArm hood;

    private DcMotorEx motor;
    private Controller velocityController;
    private double cachedMotorPower = 0;

    public static double pollen_kV = 0;
    public static double pollen_kP = 0;
    public static double pollenTargetVel = 0;


    @Override
    public void init() {
        telemetry = new JoinedTelemetry(telemetry, PanelsTelemetry.INSTANCE.getFtcTelemetry());

        servo = hardwareMap.get(Servo.class, "pollen_hood");
        hood = new ServoArm(servo, Servo.Direction.FORWARD, () -> Shooter.POLLEN_HOOD_POS_MIN, () -> Shooter.POLLEN_HOOD_POS_MAX);

        motor = hardwareMap.get(DcMotorEx.class, "pollen_motor");
        LynxModule controlHub = hardwareMap.get(LynxModule.class, "Control Hub");
        DoubleSupplier voltage = ()-> controlHub.getInputVoltage(VoltageUnit.VOLTS);
        velocityController = Controller.sum(
                Controller.proportionalFeedforward(() -> pollen_kV * (12.0 / voltage.getAsDouble())),
                Controller.proportional(() -> pollen_kP)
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
        ensureMotorPower(velocityController.calculate(pollenTargetVel, pollenTargetVel - motor.getVelocity()));
    }

    public void off() {
        ensureMotorPower(0);
    }

    @Override
    public void loop() {
        telemetry.addData("Pollen Motor Power", cachedMotorPower);
        if (gamepad1.xWasPressed()) {
            off();
        } else if (gamepad2.triangleWasPressed()) {
            on();
        }

        telemetry.addData("Pollen Position", servo.getPosition());
        telemetry.addData("Pollen Down", hood.isDown());

        if (gamepad1.dpad_down) {
            hood.down();
        } else if (gamepad1.dpad_up) {
            hood.up();
        }

    }
}
