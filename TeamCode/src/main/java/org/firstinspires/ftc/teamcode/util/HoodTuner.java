package org.firstinspires.ftc.teamcode.util;

import com.bylazar.telemetry.JoinedTelemetry;
import com.bylazar.telemetry.PanelsTelemetry;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.Utility;
import com.qualcomm.robotcore.hardware.Servo;

import org.firstinspires.ftc.teamcode.framework.scoring.ServoArm;
import org.firstinspires.ftc.teamcode.framework.scoring.Shooter;

@Utility(name="Hood Tuner",description="Tune angle for hood when shooting")
public class HoodTuner extends OpMode {
    private Servo servoPollen;
    private Servo servoNectar;
    private ServoArm hoodPollen;
    private ServoArm hoodNectar;

    @Override
    public void init() {
        telemetry = new JoinedTelemetry(telemetry, PanelsTelemetry.INSTANCE.getFtcTelemetry());
        servoPollen = hardwareMap.get(Servo.class, "pollen_hood");
        servoNectar = hardwareMap.get(Servo.class, "nectar_hood");
        hoodPollen = new ServoArm(servoPollen, Servo.Direction.FORWARD, () -> Shooter.POLLEN_HOOD_POS_MIN, () -> Shooter.POLLEN_HOOD_POS_MAX);
        hoodNectar = new ServoArm(servoNectar, Servo.Direction.FORWARD, () -> Shooter.NECTAR_HOOD_POS_MIN, () -> Shooter.NECTAR_HOOD_POS_MAX);
    }

    @Override
    public void loop() {
        telemetry.addData("Pollen Position", servoPollen.getPosition());
        telemetry.addData("Pollen Down", hoodPollen.isDown());

        if (gamepad1.dpad_down) {
            hoodPollen.down();
        } else if (gamepad1.dpad_up) {
            hoodPollen.up();
        }

        telemetry.addData("Nectar Position", servoNectar.getPosition());
        telemetry.addData("Nectar Down", hoodNectar.isDown());

        if (gamepad1.dpad_left) {
            hoodNectar.down();
        } else if (gamepad1.dpad_right) {
            hoodNectar.up();
        }
    }
}
