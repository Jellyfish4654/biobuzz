package org.firstinspires.ftc.teamcode.framework.scoring;

import com.bylazar.configurables.annotations.Configurable;
import com.pedropathing.controllers.Controller;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.Servo;

import java.util.function.DoubleSupplier;
import java.util.function.Supplier;

@Configurable
public class Shooter {
    public static double READY_VELOCITY_THRESHOLD = 200; // TODO: tune
    
    public static double POLLEN_KV = 0.00057, POLLEN_KP = 0.005;
    public static double NECTAR_KV = 0, NECTAR_KP = 0;
    
    public static double POLLEN_HOOD_ORIGIN = 0.03, POLLEN_HOOD_RANGE = 0.44;
    public static double NECTAR_HOOD_ORIGIN = 0.14, NECTAR_HOOD_RANGE = 0.45;
    
    private final Controller velocityController;
    private final DoubleSupplier hoodOrigin, hoodRange;
    
    private final DcMotorEx motor;
    private final Servo hood;
    
    private double cachedMotorPower = 0;
    private double cachedHoodPos = 0;
    
    public Shooter(
            DcMotorEx motor, DcMotorEx.Direction motorDirection, DoubleSupplier kV, Supplier<Double> kP,
            Servo hood, Servo.Direction hoodDirection, DoubleSupplier hoodOrigin, DoubleSupplier hoodRange,
            DoubleSupplier voltage
    ) {
        this.motor = motor;
        this.motor.setDirection(motorDirection);
        this.motor.setZeroPowerBehavior(DcMotorEx.ZeroPowerBehavior.FLOAT);
        
        this.velocityController = Controller.sum(
                Controller.proportionalFeedforward(() -> kV.getAsDouble() * (12.0 / voltage.getAsDouble())),
                Controller.proportional(kP)
        );
        
        this.hood = hood;
        this.hood.setDirection(hoodDirection);
        this.hoodOrigin = hoodOrigin;
        this.hoodRange = hoodRange;
    }
    
    private void ensureMotorPower(double desired) {
        desired = Math.max(-1, Math.min(desired, 1));
        if (cachedMotorPower != desired) {
            cachedMotorPower = desired;
            motor.setPower(cachedMotorPower);
        }
    }
    
    private void ensureHoodPos(double desired) {
        desired = Math.max(0, Math.min(desired, hoodRange.getAsDouble()));
        desired += hoodOrigin.getAsDouble();
        if (cachedHoodPos != desired) {
            cachedHoodPos = desired;
            hood.setPosition(cachedHoodPos);
        }
    }
    
    private double calcTargetVelocity(double distance) {
        return 0; // temp
    }
    
    public void on(double distance) {
        // Regression for velocity and hood angle thingy
        double targetVel = calcTargetVelocity(distance);
        // Hood angle offset based on velocity error (and distance?)
        ensureMotorPower(velocityController.calculate(targetVel, targetVel - motor.getVelocity()));
    }
    
    public void off() {
        ensureMotorPower(0);
    }
    
    public boolean isReady(double distance) {
        return isOn() && Math.abs(calcTargetVelocity(distance) - motor.getVelocity()) < READY_VELOCITY_THRESHOLD;
    }
    
    public boolean isOn() {
        return cachedMotorPower != 0;
    }
}
