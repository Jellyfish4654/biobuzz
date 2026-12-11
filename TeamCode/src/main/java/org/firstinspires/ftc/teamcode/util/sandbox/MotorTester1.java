package org.firstinspires.ftc.teamcode.util.sandbox;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.Utility;
import com.qualcomm.robotcore.hardware.DcMotor;

@Utility
public class MotorTester1 extends OpMode {
    DcMotor motor;
    boolean check=false;
    @Override
    public void init() {
        motor = hardwareMap.get(DcMotor.class, "intake");
    }
    
    @Override
    public void loop() {
    if(gamepad1.crossWasPressed()){
        if(check==false){
            check=true;
            motor.setPower(1);
        }
        else {
            check=false;
            motor.setPower(0);
        }
    }
    
    telemetry.addData("on",check);
    
    }
}
