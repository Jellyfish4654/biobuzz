package org.firstinspires.ftc.teamcode.framework.scoring;

import com.bylazar.configurables.annotations.Configurable;
import com.qualcomm.robotcore.hardware.DcMotor;

import java.util.function.DoubleSupplier;

@Configurable
public class Roller {
    public static double INTAKE_POWER = 1;
    public static double TRANSFER_POWER_LOW = 1, TRANSFER_POWER_HIGH = 0.9;
    private final DoubleSupplier powerLow, powerHigh;
    private final DcMotor motor;
    private double cachedPower = 0;

    public Roller(DcMotor motor, DcMotor.Direction direction, DoubleSupplier powerLow, DoubleSupplier powerHigh) {
        this.motor = motor;
        this.motor.setDirection(direction);
        this.motor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        this.powerLow = powerLow;
        this.powerHigh = powerHigh;
    }

    private void ensurePower(double desired) {
        desired = Math.max(-1, Math.min(desired, 1));
        if (cachedPower != desired) {
            cachedPower = desired;
            motor.setPower(cachedPower);
        }
    }

    public void onLow() {
        ensurePower(powerLow.getAsDouble());
    }
    
    public void onHigh() {
        ensurePower(powerHigh.getAsDouble());
    }
    
    public void reverse() {
        ensurePower(-powerHigh.getAsDouble());
    }

    public void off() {
        ensurePower(0);
    }

    public boolean isOn() {
        return cachedPower != 0;
    }
}
