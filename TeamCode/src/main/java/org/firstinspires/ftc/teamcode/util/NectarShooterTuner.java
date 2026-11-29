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

@Utility(name = "Nectar Shooter Tuner", description = "Tune the velocity and hood angle for the nectar shooter")
@Configurable
public class NectarShooterTuner extends OpMode {
    private DcMotorEx motor;
    private Controller velocityController;
    private double cachedMotorPower = 0;
    private Servo servo;
    private ServoArm hood;

    // Tune these
    public static double nectar_kV = 0;
    public static double nectar_kP = 0;
    public static double nectar_targetVel = 0;


    @Override
    public void init() {
        telemetry = new JoinedTelemetry(telemetry, PanelsTelemetry.INSTANCE.getFtcTelemetry());

        servo = hardwareMap.get(Servo.class, "nectar_hood");
        hood = new ServoArm(servo, Servo.Direction.FORWARD, () -> Shooter.NECTAR_HOOD_POS_MIN, () -> Shooter.NECTAR_HOOD_POS_MAX);

        motor = hardwareMap.get(DcMotorEx.class, "pollen_motor");
        LynxModule controlHub = hardwareMap.get(LynxModule.class, "Control Hub");
        DoubleSupplier voltage = ()-> controlHub.getInputVoltage(VoltageUnit.VOLTS);
        velocityController = Controller.sum(
                Controller.proportionalFeedforward(() -> nectar_kV * (12.0 / voltage.getAsDouble())),
                Controller.proportional(() -> nectar_kP)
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
        ensureMotorPower(velocityController.calculate(nectar_targetVel, nectar_targetVel - motor.getVelocity()));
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
        else if (gamepad1.circleWasPressed()) {
            off();
        }

        telemetry.addData("Nectar Position", servo.getPosition());
        telemetry.addData("Nectar Down", hood.isDown());

        if (gamepad1.dpad_left) {
            hood.down();
        } else if (gamepad1.dpad_right) {
            hood.up();
        }
    }
}
