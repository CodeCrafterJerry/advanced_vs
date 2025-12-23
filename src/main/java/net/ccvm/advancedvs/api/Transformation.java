package net.ccvm.advancedvs.api;

import org.joml.Vector3d;

public class Transformation {

    // 计算绕特定轴的转速
    public double getRotationSpeed(Vector3d axis,Vector3d angularVelocity) {
        // 1. 归一化旋转轴
        Vector3d normalizedAxis = new Vector3d(axis).normalize();

        // 2. 角速度在轴上的投影（点积）
        // 这得到绕该轴的角速度分量
        double angularSpeed = angularVelocity.dot(normalizedAxis);

        // 3. 转换为 RPM（转/分钟）
        // 弧度/秒 → 转/分钟: 乘以 60/(2π) ≈ 9.5493
        double rpm = angularSpeed * 9.54929658551;

        return rpm;
    }
}
