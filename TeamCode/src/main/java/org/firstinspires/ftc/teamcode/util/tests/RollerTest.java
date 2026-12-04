package org.firstinspires.ftc.teamcode.util.tests;

import com.jellyfishbbhs.jellytest.OnBotTest;
import com.jellyfishbbhs.jellytest.OnBotTestInfo;
import com.qualcomm.robotcore.hardware.DcMotor;

import org.firstinspires.ftc.teamcode.framework.scoring.Roller;

@OnBotTestInfo(manualPassFail = true, testSetName = "motorTests")
public class RollerTest extends OnBotTest {
    DcMotor motorIntake;
    DcMotor motorTransfer;
    @Override
    public void run() {
        motorIntake = hardwareMap.get(DcMotor.class, "intake_motor");
        motorTransfer = hardwareMap.get(DcMotor.class, "transfer_motor");
        Roller rollerIntake = new Roller(motorIntake, DcMotor.Direction.FORWARD, () -> Roller.INTAKE_POWER, () -> Roller.INTAKE_POWER);
        Roller rollerTransfer = new Roller(motorTransfer, DcMotor.Direction.FORWARD, () -> Roller.TRANSFER_POWER_LOW, () -> Roller.TRANSFER_POWER_HIGH);

        rollerIntake.onHigh();
        rollerTransfer.onHigh();

        waitForManualApproval();
    }

    @Override
    public void postRun(int runIndex) {
        motorIntake.setPower(0);
        motorTransfer.setPower(0);
    }
}
