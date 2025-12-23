package net.ccvm.advancedvs.api;

/**
 * 基础角速度PD控制器
 * 输入：当前角速度、目标角速度
 * 输出：所需扭矩
 */
public class AngularVelocityPDController {
    // 控制器参数
    private double Kp = 0.5;     // 比例增益
    private double Kd = 0.1;     // 微分增益
    private double Ki = 0.1;      // 积分增益（可选）

    // 系统参数
    private double inertia = 50.0; // 转动惯量 (kg·m²)
    private double maxTorque = Double.MAX_VALUE; // 最大扭矩限制

    // 状态变量
    private double previousError = 0.0;
    private double integralError = 0.0;
    private long lastUpdateTime = System.nanoTime();

    /**
     * 计算所需扭矩
     * @param currentOmega 当前角速度 (rad/s)
     * @param targetOmega 目标角速度 (rad/s)
     * @return 需要施加的扭矩 (N·m)
     */
    public double computeTorque(double currentOmega, double targetOmega) {
        // 计算时间步长
        long currentTime = System.nanoTime();
        double dt = (currentTime - lastUpdateTime) * 1e-9; // 转换为秒

        // 防止除零或过大的dt
        if (dt <= 0 || dt > 0.1) {
            dt = 0.016; // 假设60Hz
        }

        // 计算角速度误差
        double speedError = targetOmega - currentOmega;

        // 计算误差导数
        double errorDerivative = 0.0;
        if (previousError != 0.0 || speedError != 0.0) {
            errorDerivative = (speedError - previousError) / dt;
        }

        // 积分项（可选）
        integralError += speedError * dt;

        // PD控制器计算基本扭矩
        double rawTorque = Kp * speedError + Kd * errorDerivative + Ki * integralError;

        // 考虑转动惯量
        double torque = rawTorque * inertia;

        // 扭矩限制
        torque = clamp(torque, -maxTorque, maxTorque);

        // 更新状态
        previousError = speedError;
        lastUpdateTime = currentTime;

        return torque;
    }

    /**
     * 简化的计算版本（不需要时间步长跟踪）
     */
    public double computeTorqueSimple(double currentOmega, double targetOmega, double dt) {
        // 角速度误差
        double error = targetOmega - currentOmega;

        // 计算误差导数（需要上一次的误差）
        double errorDerivative = (error - previousError) / dt;

        // PD控制器
        double rawTorque = Kp * error + Kd * errorDerivative;

        // 考虑转动惯量
        double torque = rawTorque * inertia;

        // 更新误差
        previousError = error;

        return torque;
    }

    private double clamp(double value, double min, double max) {
        return Math.max(min, Math.min(max, value));
    }

    // Getter/Setter方法
    public void setGains(double Kp, double Kd) {
        this.Kp = Kp;
        this.Kd = Kd;
    }

    public void setInertia(double inertia) {
        this.inertia = inertia;
    }

    public void setMaxTorque(double maxTorque) {
        this.maxTorque = maxTorque;
    }

    public void reset() {
        this.previousError = 0.0;
        this.integralError = 0.0;
    }
}
