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

import org.firstinspires.ftc.robotcore.external.navigation.CurrentUnit;
import org.firstinspires.ftc.robotcore.external.navigation.VoltageUnit;

import java.util.function.DoubleSupplier;

@Utility(name = "Nectar Shooter Tuner", description = "Tune hood angle + velocity controller")
@Configurable
public class NectarShooterTuner extends OpMode {
    private DcMotorEx motor;
    private Servo hood;
    private Controller velocityController;

    // Tune these
    public static double KV = 0, KP = 0;
    public static double TARGET_VELOCITY = 0;
    public static double HOOD_POSITION = 0;
    public static double MANUAL_POWER = 0;
    
    private double cachedMotorPower = 0;
    private boolean motorOn = false;

    @Override
    public void init() {
        telemetry = new JoinedTelemetry(telemetry, PanelsTelemetry.INSTANCE.getFtcTelemetry());

        hood = hardwareMap.get(Servo.class, "nectar_hood");
        hood.setDirection(Servo.Direction.REVERSE);

        motor = hardwareMap.get(DcMotorEx.class, "nectar_motor");
        LynxModule controlHub = hardwareMap.get(LynxModule.class, "Control Hub");
        DoubleSupplier voltage = ()-> controlHub.getInputVoltage(VoltageUnit.VOLTS);
        velocityController = Controller.sum(
                Controller.proportionalFeedforward(() -> KV * (12.0 / voltage.getAsDouble())),
                Controller.proportional(() -> KP)
        );
    }


    private void ensureMotorPower(double desired) {
        desired = Math.max(-1, Math.min(desired, 1));
        if (cachedMotorPower != desired) {
            cachedMotorPower = desired;
            motor.setPower(cachedMotorPower);
        }
    }

    public void on() {
        ensureMotorPower(velocityController.calculate(TARGET_VELOCITY, TARGET_VELOCITY - motor.getVelocity()));
    }

    public void off() {
        ensureMotorPower(0);
    }

    @Override
    public void loop() {
        if (gamepad1.crossWasPressed()) {
            motorOn = !motorOn;
        }
        if (motorOn) {
            if (MANUAL_POWER != 0) {
                ensureMotorPower(MANUAL_POWER);
            } else {
                on();
            }
        } else {
            off();
        }
        telemetry.addData("Motor Power", cachedMotorPower);
        telemetry.addData("Motor Current", motor.getCurrent(CurrentUnit.AMPS));
        
        telemetry.addData("Target Velocity", TARGET_VELOCITY);
        telemetry.addData("Motor Velocity", motor.getVelocity());

        telemetry.addData("Hood Pos", hood.getPosition());
        hood.setPosition(HOOD_POSITION);
    }
}
