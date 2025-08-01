package net.ccvm.advancedvs.ship.forces;

import org.joml.Vector3d;

public class simplewheel {
    public static Vector3d getwheelforce(double m) {
        // 假设已有以下变量(这里用模拟值代替实际参数)
        Vector3d tForce = new Vector3d(); // 总力向量(初始为0)
        Vector3d suspensionCompression = new Vector3d(0, -0.1, 0); // 悬挂压缩向量示例
        double coefficientOfPower = 1.0; // 功率系数示例
        float suspensionStiffness = 1.5f; // 悬挂刚度示例
        double tilt = 1.0; // 倾斜因子示例
        double gravity_factor = 1.0; // 重力因子示例

// 实现核心计算
        double scaleFactor = m * 4.0 * coefficientOfPower * suspensionStiffness * tilt * gravity_factor;
        Vector3d suspensionForce = new Vector3d(
                suspensionCompression.x * scaleFactor,
                suspensionCompression.y * scaleFactor,
                suspensionCompression.z * scaleFactor
        );
        tForce.add(suspensionForce); // 将悬挂力加到总力上
        return tForce;
    }
}
