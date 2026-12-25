package org.firstinspires.ftc.teamcode.util.tests;

import com.jellyfishbbhs.jellytest.OnBotTest;
import com.jellyfishbbhs.jellytest.OnBotTestInfo;
import com.qualcomm.robotcore.hardware.DcMotor;

import org.firstinspires.ftc.teamcode.framework.scoring.Roller;

@OnBotTestInfo(testSetName = "motorTests")
public class RollerTest extends OnBotTest {
    DcMotor motorIntake;
    DcMotor motorTransfer;
    Roller rollerIntake;
    Roller rollerTransfer;
    @Override
    public void preRun() {
        motorIntake = hardwareMap.get(DcMotor.class, "intake");
        motorTransfer = hardwareMap.get(DcMotor.class, "transfer");
        rollerIntake = new Roller(motorIntake, DcMotor.Direction.FORWARD, () -> Roller.INTAKE_POWER, () -> Roller.INTAKE_POWER);
        rollerTransfer = new Roller(motorTransfer, DcMotor.Direction.FORWARD, () -> Roller.TRANSFER_POWER_LOW, () -> Roller.TRANSFER_POWER_HIGH);
        acceptManualApproval();
    }

    @Override
    public void loop() {
        rollerIntake.onHigh();
        rollerTransfer.onHigh();
    }

    @Override
    public void postRun() {
        motorIntake.setPower(0);
        motorTransfer.setPower(0);
    }
}
