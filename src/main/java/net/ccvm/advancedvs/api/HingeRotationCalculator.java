package net.ccvm.advancedvs.api;

import org.joml.Quaterniond;
import org.joml.Vector3d;
import org.joml.Quaterniondc;
import org.joml.AxisAngle4d;
import org.valkyrienskies.core.api.ships.PhysShip;
import org.valkyrienskies.core.api.ships.Ship;

public class HingeRotationCalculator {

    /**
     * 通过铰链约束计算船舶绕铰链轴的转速
     * @param ship 船舶物理对象
     * @param hingeOrientation 铰链方向四元数
     * @return 转速（RPM）
     */
    public static double getRPMFromHinge(Ship ship, Quaterniondc hingeOrientation) {
        // 1. 从铰链四元数中提取旋转轴
        Vector3d hingeAxis = extractAxisFromHingeQuaternion(hingeOrientation);

        // 2. 获取船舶角速度
        Vector3d angularVelocity = (Vector3d) ship.getAngularVelocity();

        // 3. 计算角速度在铰链轴上的投影
        double angularSpeed = angularVelocity.dot(hingeAxis);

        // 4. 转换为转速（RPM）
        return angularSpeed * 9.54929658551; // 60/(2π)
    }

    /**
     * 从铰链四元数中提取旋转轴
     * 铰链约束通常绕X轴旋转，但需要根据你的旋转四元数调整
     */
    public static Vector3d extractAxisFromHingeQuaternion(Quaterniondc hingeOrientation) {
        // 铰链约束默认绕X轴旋转
        Vector3d defaultAxis = new Vector3d(1, 0, 0);

        // 用铰链方向四元数旋转X轴
        Vector3d hingeAxis = hingeOrientation.transform(defaultAxis, new Vector3d());

        // 归一化
        return hingeAxis.normalize();
    }


    /**
     * 获取完整的旋转信息
     */
    public static HingeRotationInfo getHingeRotationInfo(PhysShip ship, Quaterniondc hingeOrientation) {
        HingeRotationInfo info = new HingeRotationInfo();

        // 1. 提取铰链轴
        info.hingeAxis = extractAxisFromHingeQuaternion(hingeOrientation);

        // 2. 获取角速度
        info.angularVelocity = new Vector3d(ship.getAngularVelocity());

        // 3. 计算绕铰链轴的角速度
        double projection = info.angularVelocity.dot(info.hingeAxis);
        info.angularVelocityAlongAxis = new Vector3d(info.hingeAxis).mul(projection);

        // 4. 计算转速
        info.rpm = projection * 9.54929658551;

        // 5. 计算角速度（弧度/秒）
        info.angularSpeed = projection;

        // 6. 计算旋转角度（累积角度）
        info.currentAngle = calculateCurrentAngle(ship, info.hingeAxis);

        return info;
    }

    /**
     * 计算当前的旋转角度（相对于某个参考点）
     */
    private static double calculateCurrentAngle(PhysShip ship, Vector3d hingeAxis) {
        // 简化的角度计算
        // 在实际应用中，你可能需要记录初始旋转并计算相对角度

        // 获取船舶的当前旋转四元数
        // 注意：这需要根据你的具体实现获取
        // Quaterniond shipRotation = ship.getTransform().getRotation();

        // 临时返回0，需要你根据实际情况实现
        return 0.0;
    }

    /**
     * 计算铰链的相对旋转角度（如果你有初始状态）
     */
    public static double calculateRelativeAngle(
            Quaterniond initialRotation,
            Quaterniond currentRotation,
            Vector3d hingeAxis
    ) {
        // 1. 计算相对旋转
        Quaterniond relativeRotation = currentRotation.difference(initialRotation, new Quaterniond());

        // 2. 从四元数中提取旋转角度
        double angle = 2.0 * Math.acos(relativeRotation.w);

        // 3. 确保角度在正确范围内
        if (angle > Math.PI) {
            angle = 2.0 * Math.PI - angle;
        }

        // 4. 确定旋转方向
        Vector3d rotationAxis = new Vector3d(
                relativeRotation.x,
                relativeRotation.y,
                relativeRotation.z
        ).normalize();

        // 检查是否绕正确的轴旋转
        double axisAlignment = rotationAxis.dot(hingeAxis);
        if (axisAlignment < 0) {
            angle = -angle; // 反向旋转
        }

        return Math.toDegrees(angle);
    }

    /**
     * 为PID控制器提供转速数据
     */
    public static class HingePIDController {
        private double targetRPM = 0;
        private double integral = 0;
        private double lastError = 0;
        private double kP = 1.0, kI = 0.1, kD = 0.01;
        private double maxIntegral = 1000;

        public void setTargetRPM(double rpm) {
            this.targetRPM = -rpm;
            this.integral = 0; // 重置积分项
            this.lastError = 0;
        }

        public double update(Ship ship, Quaterniondc hingeOrientation, double deltaTime) {
            // 获取当前转速
            double currentRPM = getRPMFromHinge(ship, hingeOrientation);

            // 计算误差：目标值 - 当前值
            double error = targetRPM - currentRPM;

            // PID计算
            double proportional = kP * error;

            // 积分项（添加防饱和处理）
            integral += error * deltaTime;
            // 积分限幅
            integral = Math.max(-maxIntegral, Math.min(maxIntegral, integral));
            double integralTerm = kI * integral;

            // 微分项（需要保护除零）
            double derivative = 0;
            if (deltaTime > 1e-6) { // 防止除零
                derivative = kD * (error - lastError) / deltaTime;
            }

            // 更新上一次误差
            lastError = error;

            // 计算所需扭矩
            double requiredTorque = proportional + integralTerm + derivative;

            // 可选：限制扭矩输出范围
            //double maxTorque = 10000;
            //requiredTorque = Math.max(-maxTorque, Math.min(maxTorque, requiredTorque));

            // 调试输出
            System.out.printf("PID: targetRPM=%.1f, currentRPM=%.1f, error=%.1f, requiredTorque=%.1f\n",
                    targetRPM, currentRPM, error, requiredTorque);

            return -requiredTorque;
        }
    }

    /**
     * 旋转信息类
     */
    public static class HingeRotationInfo {
        public Vector3d hingeAxis;              // 铰链旋转轴（单位向量）
        public Vector3d angularVelocity;        // 总角速度
        public Vector3d angularVelocityAlongAxis; // 沿铰链轴的角速度
        public double rpm;                      // 转速（转/分钟）
        public double angularSpeed;             // 角速度（弧度/秒）
        public double currentAngle;             // 当前旋转角度（度）

        public void printInfo() {
            System.out.println("=== 铰链旋转信息 ===");
            System.out.println("铰链轴: " + hingeAxis);
            System.out.println("总角速度: " + angularVelocity + " (幅度: " + angularVelocity.length() + ")");
            System.out.println("轴向角速度: " + angularVelocityAlongAxis);
            System.out.println("转速: " + rpm + " RPM");
            System.out.println("角速度: " + angularSpeed + " rad/s");
            System.out.println("当前角度: " + currentAngle + " 度");
        }
    }
}