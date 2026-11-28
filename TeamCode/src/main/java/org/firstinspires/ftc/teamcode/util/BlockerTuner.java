package org.firstinspires.ftc.teamcode.util;

import com.bylazar.telemetry.JoinedTelemetry;
import com.bylazar.telemetry.PanelsTelemetry;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.Utility;
import com.qualcomm.robotcore.hardware.Servo;

import org.firstinspires.ftc.teamcode.framework.scoring.ServoArm;

@Utility(name = "Blocker Tuner",description = "Tune angle for up and down positions of the blockers")
public class BlockerTuner extends OpMode {
    private Servo servoPollen;
    private Servo servoNectar;
    private ServoArm blockerPollen;
    private ServoArm blockerNectar;

    @Override
    public void init() {
        telemetry = new JoinedTelemetry(telemetry, PanelsTelemetry.INSTANCE.getFtcTelemetry());
        servoPollen = hardwareMap.get(Servo.class, "pollen_blocker");
        servoNectar = hardwareMap.get(Servo.class, "nectar_blocker");
        blockerPollen = new ServoArm(servoPollen, Servo.Direction.FORWARD, () -> ServoArm.POLLEN_POS_UP, () -> ServoArm.POLLEN_POS_DOWN);
        blockerNectar = new ServoArm(servoNectar, Servo.Direction.FORWARD, () -> ServoArm.NECTAR_POS_UP, () -> ServoArm.NECTAR_POS_DOWN);
    }

    @Override
    public void loop() {
        telemetry.addData("Pollen Position", servoPollen.getPosition());
        telemetry.addData("Pollen Down", blockerPollen.isDown());

        if (gamepad1.dpad_down) {
            blockerPollen.down();
        } else if (gamepad1.dpad_up) {
            blockerPollen.up();
        }

        telemetry.addData("Nectar Position", servoNectar.getPosition());
        telemetry.addData("Nectar Down", blockerNectar.isDown());

        if (gamepad1.dpad_left) {
            blockerNectar.down();
        } else if (gamepad1.dpad_right) {
            blockerNectar.up();
        }
    }
}
