package org.firstinspires.ftc.teamcode.framework.scoring;

import com.bylazar.configurables.annotations.Configurable;
import com.pedropathing.controllers.Controller;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.Servo;

import java.util.function.DoubleSupplier;
import java.util.function.Supplier;

@Configurable
public class Shooter {
    // TODO: retune, esp after target poses changed
    public static double READY_VELOCITY_THRESHOLD = 100;
    
    public static double POLLEN_KV = 0.00046, POLLEN_KP = 0.003;
    public static double NECTAR_KV = 0, NECTAR_KP = 0;
    
    public static double POLLEN_HOOD_ORIGIN = 0.16, POLLEN_HOOD_RANGE = 0.44;
    public static double NECTAR_HOOD_ORIGIN = 0.14, NECTAR_HOOD_RANGE = 0.45;
    
    private final Controller velocityController;
    private final DoubleSupplier hoodOrigin, hoodRange;
    
    private final DcMotorEx motor;
    private final Servo hood;
    
    private double cachedMotorPower = 0;
    private double cachedHoodPos = 0;
    public double reactive;
    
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
        desired = Math.max(0, Math.min(desired, 1));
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
    
    public double calcTargetVelocity(double distance) {
        return 1050.22902 * Math.pow(distance, 0.120887);
    }
    
    private double calcHoodPos(double distance, double velocityDeficit) {
        double regression = -0.468913 + (0.138768 * Math.log(distance));
        //reactive = 1.94474 * Math.sin(0.00523607 * (velocityDeficit) + 0.540084) - 1.0;
        reactive = 0.00001 * Math.pow(velocityDeficit, 2); //0.000007
        return regression - reactive;
    }
    
    public void on(double distance) {
        double actualVelocity  = motor.getVelocity();
        
        double targetVel = calcTargetVelocity(distance);
        ensureMotorPower(velocityController.calculate(targetVel, targetVel - actualVelocity));
        
        ensureHoodPos(calcHoodPos(distance, targetVel - actualVelocity));
    }
    
    public void off() {
        ensureMotorPower(0);
    }
    
    public boolean isReady(double distance) {
        return isOn() && Math.abs(calcTargetVelocity(distance) - motor.getVelocity()) < READY_VELOCITY_THRESHOLD;
    }
    
    public double getVelocity() {
        return motor.getVelocity();
    }
    
    public double getMotorPower() {
        return cachedMotorPower;
    }
    
    public double getHoodPos(double distance) {
        return cachedHoodPos;
    }
    
    public boolean isOn() {
        return cachedMotorPower != 0;
    }
}
