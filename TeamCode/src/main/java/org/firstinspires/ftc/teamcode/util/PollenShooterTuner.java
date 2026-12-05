package org.firstinspires.ftc.teamcode.util;

import static com.pedropathing.ivy.commands.Commands.conditional;
import static com.pedropathing.ivy.commands.Commands.instant;
import static com.pedropathing.ivy.commands.Commands.lazy;
import static com.pedropathing.ivy.pedro.PedroCommands.follow;

import com.bylazar.configurables.annotations.Configurable;
import com.bylazar.telemetry.JoinedTelemetry;
import com.bylazar.telemetry.PanelsTelemetry;
import com.pedropathing.api.Paths;
import com.pedropathing.controllers.Controller;
import com.pedropathing.follower.Follower;
import com.pedropathing.ivy.Command;
import com.pedropathing.ivy.Scheduler;
import com.pedropathing.ivy.commands.Commands;
import com.pedropathing.ivy.groups.Groups;
import com.pedropathing.math.Pose;
import com.pedropathing.paths.Path;
import com.qualcomm.hardware.lynx.LynxModule;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.Utility;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.Servo;

import org.firstinspires.ftc.robotcore.external.navigation.CurrentUnit;
import org.firstinspires.ftc.robotcore.external.navigation.VoltageUnit;
import org.firstinspires.ftc.teamcode.framework.pedro.Constants;
import org.firstinspires.ftc.teamcode.framework.scoring.Roller;
import org.firstinspires.ftc.teamcode.framework.scoring.ServoArm;

import java.util.function.DoubleSupplier;
import java.util.function.Supplier;

@Utility(name = "Pollen shooter tuner", description = "Tune hood angle + velocity controller")
@Configurable
public class PollenShooterTuner extends OpMode {
    private DcMotorEx motor;
    private Servo hood;
    private Controller velocityController;
    private Roller intake, transfer;
    private ServoArm blocker;
    
    // Tune these
    public static double KV = 0.00046, KP = 0.003;
    public static double TARGET_VELOCITY = 0;
    public static double HOOD_POSITION = 0.16;
    public static double MANUAL_POWER = 0;

    public static double TARGET_DISTANCE = 0;
    private double cachedDistance = -0;
    private Follower follower;
    private Supplier<Command> followerCommand;
    
    private double cachedMotorPower = 0;
    private int state = 0;


    
    @Override
    public void init() {

        telemetry = new JoinedTelemetry(telemetry, PanelsTelemetry.INSTANCE.getFtcTelemetry());

        follower = Constants.createFollower(hardwareMap);
        follower.setPose(new Pose(0,0,Math.toRadians(90)));

        followerCommand = () -> Groups.loop(
                Groups.sequential(
                        Commands.waitUntil(()->cachedDistance!=-TARGET_DISTANCE),
                        Groups.sequential(
                                lazy(()->follow(follower, Paths.line(new Pose(0, cachedDistance),new Pose(0, -TARGET_DISTANCE)).constant(Math.toRadians(90)))),
                                instant(()-> {
                                    cachedDistance = -TARGET_DISTANCE;
                                    follower.stop();
                                })
                        )
                )
        );

        hood = hardwareMap.get(Servo.class, "pollen_hood");
        hood.setDirection(Servo.Direction.REVERSE);
        
        motor = hardwareMap.get(DcMotorEx.class, "pollen_motor");
        LynxModule controlHub = hardwareMap.get(LynxModule.class, "Control Hub");
        DoubleSupplier voltage = ()-> controlHub.getInputVoltage(VoltageUnit.VOLTS);
        velocityController = Controller.sum(
                Controller.proportionalFeedforward(() -> KV * (12.0 / voltage.getAsDouble())),
                Controller.proportional(() -> KP)
        );
        
        intake = new Roller(hardwareMap.get(DcMotor.class, "intake"), DcMotorSimple.Direction.FORWARD, ()-> Roller.INTAKE_POWER, ()-> Roller.INTAKE_POWER);
        transfer = new Roller(hardwareMap.get(DcMotor.class, "transfer"), DcMotorSimple.Direction.REVERSE, ()-> Roller.TRANSFER_POWER_LOW, ()-> Roller.TRANSFER_POWER_HIGH);
        blocker = new ServoArm(hardwareMap.get(Servo.class,"pollen_blocker"), Servo.Direction.FORWARD, ()-> ServoArm.POLLEN_POS_UP, ()-> ServoArm.POLLEN_POS_DOWN);
        Scheduler.schedule(followerCommand.get());
    }


    private void ensureMotorPower(double desired) {
        desired = Math.max(0, Math.min(desired, 1));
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
        Scheduler.execute();
        if (gamepad1.crossWasPressed()) {
            state++;
            if (state > 3) {
                state = 0;
            }
        }
        
        if (state == 1) {
            off();
            
            intake.onHigh();
            transfer.onLow();
            blocker.down();
        }
        else if (state == 2) {
            if (MANUAL_POWER != 0) {
                ensureMotorPower(MANUAL_POWER);
            } else {
                on();
            }
            
            intake.off();
            transfer.off();
            blocker.down();
        } else if (state == 3) {
            if (MANUAL_POWER != 0) {
                ensureMotorPower(MANUAL_POWER);
            } else {
                on();
            }
            
            intake.onHigh();
            transfer.onHigh();
            blocker.up();
        } else {
            off();
            
            intake.off();
            transfer.off();
            blocker.down();
        }
        
        telemetry.addData("State", state);
        
        telemetry.addData("Motor Power", cachedMotorPower);
        telemetry.addData("Motor Current", motor.getCurrent(CurrentUnit.AMPS));
        
        telemetry.addData("Target Velocity", TARGET_VELOCITY);
        telemetry.addData("Motor Velocity", motor.getVelocity());
        
        telemetry.addData("Hood Pos", hood.getPosition());

        telemetry.addData("Target Position",TARGET_DISTANCE);
        telemetry.addData("Current Position",follower.pose().y());
        telemetry.addData("Cached Position",cachedDistance);
        hood.setPosition(HOOD_POSITION);

        follower.update();
    }

    @Override
    public void stop() {
        Scheduler.reset();
    }
}
