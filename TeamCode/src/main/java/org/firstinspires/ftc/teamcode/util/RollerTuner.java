package org.firstinspires.ftc.teamcode.util;

import com.bylazar.telemetry.JoinedTelemetry;
import com.bylazar.telemetry.PanelsTelemetry;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.Utility;
import com.qualcomm.robotcore.hardware.DcMotor;

import org.firstinspires.ftc.teamcode.framework.scoring.Roller;

@Utility(name="Roller Tuner",description="Tune speed of intake and transfer rollers")
public class RollerTuner extends OpMode {
    private DcMotor motorIntake;
    private DcMotor motorTransfer;
    private Roller rollerIntake;
    private Roller rollerTransfer;

    @Override
    public void init() {
        telemetry = new JoinedTelemetry(telemetry, PanelsTelemetry.INSTANCE.getFtcTelemetry());
        motorIntake = hardwareMap.get(DcMotor.class, "intake_motor");
        motorTransfer = hardwareMap.get(DcMotor.class, "transfer_motor");
        rollerIntake = new Roller(motorIntake, DcMotor.Direction.FORWARD, () -> Roller.INTAKE_POWER, () -> Roller.INTAKE_POWER);
        rollerTransfer = new Roller(motorTransfer, DcMotor.Direction.REVERSE, () -> Roller.TRANSFER_POWER_LOW, () -> Roller.TRANSFER_POWER_HIGH);
    }

    @Override
    public void loop() {
        telemetry.addData("Intake Power", motorIntake.getPower());
        telemetry.addData("Intake On", rollerIntake.isOn());

        if (gamepad1.dpad_down) {
            rollerIntake.onHigh();
        } else if (gamepad1.dpad_up) {
            rollerIntake.off();
        }

        telemetry.addData("Transfer Power", motorTransfer.getPower());
        telemetry.addData("Transfer On", rollerTransfer.isOn());

        if (gamepad1.dpad_left) {
            rollerTransfer.onHigh();
        } else if (gamepad1.dpad_right) {
            rollerTransfer.off();
        }
    }

}
