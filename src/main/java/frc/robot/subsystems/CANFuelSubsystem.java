package frc.robot.subsystems;

import static frc.robot.Constants.FuelConstants.FEEDER_MOTOR_CURRENT_LIMIT;
import static frc.robot.Constants.FuelConstants.INTAKE_MOTOR_CURRENT_LIMIT;
import static frc.robot.Constants.FuelConstants.INTAKING_FEEDER_VOLTAGE;
import static frc.robot.Constants.FuelConstants.INTAKING_INTAKE_VOLTAGE;
import static frc.robot.Constants.FuelConstants.LAUNCHER_MOTOR_CURRENT_LIMIT;
import static frc.robot.Constants.FuelConstants.LAUNCHING_FEEDER_VOLTAGE;
import static frc.robot.Constants.FuelConstants.LAUNCHING_LAUNCHER_VOLTAGE;
import static frc.robot.Constants.FuelConstants.SPIN_UP_FEEDER_VOLTAGE;
import static frc.robot.Constants.FuelConstants.intake_1CanId;
import static frc.robot.Constants.FuelConstants.shooter_1CanId;
import static frc.robot.Constants.FuelConstants.shooter_2CanId;

import com.revrobotics.RelativeEncoder;
import com.revrobotics.spark.SparkBase.PersistMode;
import com.revrobotics.spark.SparkBase.ResetMode;
import com.revrobotics.spark.SparkLowLevel.MotorType;
import com.revrobotics.spark.SparkMax;
import com.revrobotics.spark.config.SparkBaseConfig.IdleMode;
import com.revrobotics.spark.config.SparkMaxConfig;

import edu.wpi.first.wpilibj.smartdashboard.SmartDashboard;
import edu.wpi.first.wpilibj2.command.Command;
import edu.wpi.first.wpilibj2.command.Commands;
import edu.wpi.first.wpilibj2.command.SubsystemBase;
 
public class CANFuelSubsystem extends SubsystemBase {
  private final SparkMax feederRoller;
  private final SparkMax intakeLauncherRoller;
  private final RelativeEncoder shooterEncoder;
  private final SparkMax intakeRoller;

  /*  Creates a new CANBallSubsystem. */
  public CANFuelSubsystem() {

    intakeLauncherRoller = new SparkMax(shooter_2CanId, MotorType.kBrushless);
    feederRoller = new SparkMax(shooter_1CanId, MotorType.kBrushless);
    intakeRoller = new SparkMax(intake_1CanId, MotorType.kBrushless);

    shooterEncoder = intakeLauncherRoller.getEncoder();

    SmartDashboard.putNumber("Intaking feeder roller value", INTAKING_FEEDER_VOLTAGE);
    SmartDashboard.putNumber("Intaking intake roller value", INTAKING_INTAKE_VOLTAGE);
    SmartDashboard.putNumber("Launching feeder roller value", LAUNCHING_FEEDER_VOLTAGE);
    SmartDashboard.putNumber("Launching launcher roller value", LAUNCHING_LAUNCHER_VOLTAGE);
    SmartDashboard.putNumber("Spin-up feeder roller value", SPIN_UP_FEEDER_VOLTAGE);

    SparkMaxConfig feederConfig = new SparkMaxConfig();
    feederConfig.smartCurrentLimit(FEEDER_MOTOR_CURRENT_LIMIT);
    feederRoller.configure(feederConfig, ResetMode.kResetSafeParameters, PersistMode.kPersistParameters);

    SparkMaxConfig launcherConfig = new SparkMaxConfig();
    launcherConfig.inverted(true);
    launcherConfig.smartCurrentLimit(LAUNCHER_MOTOR_CURRENT_LIMIT);
    launcherConfig.idleMode(IdleMode.kCoast);
    intakeLauncherRoller.configure(launcherConfig, ResetMode.kResetSafeParameters, PersistMode.kPersistParameters);

    SparkMaxConfig intakeConfig = new SparkMaxConfig();
    intakeConfig.inverted(true);
    intakeConfig.smartCurrentLimit(INTAKE_MOTOR_CURRENT_LIMIT);
    intakeRoller.configure(intakeConfig, ResetMode.kResetSafeParameters, PersistMode.kPersistParameters);
  }

  public void intakeShooter() {
    feederRoller.setVoltage(SmartDashboard.getNumber("Intaking feeder roller value", INTAKING_FEEDER_VOLTAGE));
    intakeRoller.setVoltage(SmartDashboard.getNumber("Intaking intake roller value", INTAKING_INTAKE_VOLTAGE));
      
  }
    

  public void eject() {
    feederRoller.setVoltage(-1 * SmartDashboard.getNumber("Intaking feeder roller value", INTAKING_FEEDER_VOLTAGE));
    intakeLauncherRoller.setVoltage(
        -1 * SmartDashboard.getNumber("Intaking launcher roller value", INTAKING_INTAKE_VOLTAGE));
            
  }

  public void shoot() {
    feederRoller.setVoltage(SmartDashboard.getNumber("Launching feeder roller value", LAUNCHING_FEEDER_VOLTAGE));
    intakeLauncherRoller.setVoltage(
        SmartDashboard.getNumber("Launching launcher roller value", LAUNCHING_LAUNCHER_VOLTAGE));
            
  }

  public void setFeederPower(double speed) {
    feederRoller.set(speed);
  }

  public void setIntakePower(double speed) {
    intakeRoller.set(speed);
  }

  public void stop() {
    feederRoller.set(0);
    intakeLauncherRoller.set(0);
    intakeRoller.set(0);
        
  }

  public void spinUp() {
    feederRoller.setVoltage(SmartDashboard.getNumber("Spin-up feeder roller value", SPIN_UP_FEEDER_VOLTAGE));
    intakeLauncherRoller.setVoltage(
        SmartDashboard.getNumber("Launching launcher roller value", LAUNCHING_LAUNCHER_VOLTAGE));
;       
  }

  public void setLaunchPower(double speed) {
    intakeLauncherRoller.set(speed);
  }

  public double getShooterRPM() {
    return shooterEncoder.getVelocity();
  }

  public Command setIntakePowerCommand(double speed){
    return Commands.runEnd(()-> setIntakePower(speed), ()-> setIntakePower(0));
  }

  public Command setLaunchPowerCommand(double speed){
    return Commands.run(() -> setLaunchPower(speed));
  }

  public Command setFeederPowerCommand(double speed) {
    return Commands.runEnd(() -> setFeederPower(speed), () -> setFeederPower(0));
  }

  public Command spinUpCommand() {
    return this.run(() -> spinUp());
  }

  public Command launchCommand() {
    return this.run(() -> shoot());
  }
  public Command intakeCommand() {
    return this.run (()-> intakeShooter());
  }

  @Override
  public void periodic() {
    SmartDashboard.putNumber("Shooter RPM", getShooterRPM());
  }
}
