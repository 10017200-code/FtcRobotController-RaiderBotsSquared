// Copyright (c) 2026, Raider Bots Squared
// Licensed under the BSD 3-Clause License.
// FTC SDK copyright FIRST.

package org.firstinspires.ftc.teamcode;

import com.qualcomm.hardware.gobilda.GoBildaPinpointDriver;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.hardware.rev.RevHubOrientationOnRobot;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.IMU;
import com.qualcomm.robotcore.hardware.Servo;
import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
//We will need Servo, so ignore this warning.
//import com.qualcomm.robotcore.hardware.Servo;

@TeleOp(name="ControllerDrive", group="Robot")
public class ControllerDrive extends LinearOpMode
{
    //You guys should be glad I did it this way.
    //TODO:
    //Fix this. We set everything here to a DcMotor wile some are servos and other things.
    //That WILL take a long time.
    //[11/30 11:11] Seems that there is no direct Servo class, as com.quallcom.robotcore.hardware.Servo is just some interfaces.
    private DcMotor flDrive, frDrive, blDrive, brDrive = null;
    private Servo rightIntakeLift, rightRamp, nectarGate = null;
    private Servo pollenGate, leftRamp, leftIntakeLift = null;
    private DcMotor intake, mag, nectarShooter, pollenShooter = null;
    private IMU imu = null;
    private GoBildaPinpointDriver odometerPinPointComputer = null;

    @Override
    public void runOpMode()
    {
        //TODO:
        //Replace deviceName with actual names
        //Make all vars
        //EXPANSION HUB 1
        flDrive =                   hardwareMap.get(DcMotor.class, "drive_frontleft");
        frDrive =                   hardwareMap.get(DcMotor.class, "drive_frontright");
        blDrive =                   hardwareMap.get(DcMotor.class, "drive_backleft");
        brDrive =                   hardwareMap.get(DcMotor.class, "drive_backright");
        pollenGate =                hardwareMap.get(Servo.class, "gate_pollen");
        leftRamp =                  hardwareMap.get(Servo.class, "lift_leftramp");
        leftIntakeLift =            hardwareMap.get(Servo.class, "lift_leftintake");

        //CONTROL HUB
        nectarGate =                hardwareMap.get(Servo.class, "gate_nectar");
        intake =                    hardwareMap.get(DcMotor.class, "motor_intake");
        mag =                       hardwareMap.get(DcMotor.class, "motor_mag");
        rightRamp =                 hardwareMap.get(Servo.class, "lift_rightramp");
        rightIntakeLift =           hardwareMap.get(Servo.class, "lift_rightintakelift");
        nectarShooter =             hardwareMap.get(DcMotor.class, "shooter_nectar");
        pollenShooter =             hardwareMap.get(DcMotor.class, "shooter_pollen");
        imu =                       hardwareMap.get(IMU.class, "izc_imu");
        odometerPinPointComputer =  hardwareMap.get(GoBildaPinpointDriver.class, "izc_odometerpinpoint");

        //Flip side
        flDrive.setDirection(DcMotor.Direction.REVERSE);
        blDrive.setDirection(DcMotor.Direction.REVERSE);

        //Direction
        mag.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        mag.setDirection(DcMotor.Direction.REVERSE);
        pollenGate.setDirection(Servo.Direction.REVERSE);
        nectarGate.setDirection(Servo.Direction.REVERSE);
        rightIntakeLift.setDirection(Servo.Direction.FORWARD);
        leftIntakeLift.setDirection(Servo.Direction.REVERSE);
        intake.setDirection(DcMotor.Direction.REVERSE);
        nectarShooter.setDirection(DcMotor.Direction.REVERSE);
        pollenShooter.setDirection(DcMotor.Direction.FORWARD);
        //Zero power behaviour
        flDrive.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        frDrive.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        blDrive.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        brDrive.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        waitForStart();

        if (isStopRequested()) return;
        while (opModeIsActive())
        {
            //This declares gamepad sticks.
            double y = -gamepad1.left_stick_y;
            double x = gamepad1.left_stick_x;
            double t = gamepad1.right_stick_x;

            //Power vars
            double flp = (y + x + t) / Math.max(Math.abs(y) + Math.abs(x) + Math.abs(t), 1.0);
            double frp = (y - x - t) / Math.max(Math.abs(y) + Math.abs(x) + Math.abs(t), 1.0);
            double blp = (y - x + t) / Math.max(Math.abs(y) + Math.abs(x) + Math.abs(t), 1.0);
            double brp = (y + x - t) / Math.max(Math.abs(y) + Math.abs(x) + Math.abs(t), 1.0);

            //Setting power. I seperated this so we dont have to hunt through one giant line to fix something
            flDrive.setPower(flp);
            frDrive.setPower(frp);
            blDrive.setPower(blp);
            brDrive.setPower(brp);
            if (gamepad1.right_trigger >= 0.5)
            {
                nectarGate.setPosition(0.6);
                pollenGate.setPosition(0.6);
            }
            else
            {
                nectarGate.setPosition(0);
                pollenGate.setPosition(0);
            }

            if (gamepad1.dpad_up)
            {
                //300
                leftIntakeLift.setPosition(0.22);
                rightIntakeLift.setPosition(0.22);
            }
            else if (gamepad1.dpad_down)
            {
                //300
                leftIntakeLift.setPosition(0.62);
                rightIntakeLift.setPosition(0.62);
            }

            if (gamepad1.dpad_left)
            {
                //300
                pollenShooter.setPower(1);
            }
            else if (gamepad1.dpad_right)
            {
                //300
                nectarShooter.setPower(1);
            }


            if (gamepad1.x)
            {
                //300
                pollenGate.setPosition(0);
            }
            else if (gamepad1.b)
            {
                //300
                nectarGate.setPosition(0);
            }

            if (gamepad1.left_bumper) {
                mag.setPower(1);
            } else {
                mag.setPower(0);
            }
            if (gamepad1.right_bumper) {
                intake.setPower(1);
            } else {
                intake.setPower(0);
            }
        }
    }
}
