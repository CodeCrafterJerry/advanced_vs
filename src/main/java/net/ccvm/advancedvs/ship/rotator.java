package net.ccvm.advancedvs.ship;

import org.joml.Math;
import org.joml.Quaterniond;
import org.joml.Vector3d;

public class rotator {
    /**
     * 在指定位置产生旋转效果
     * @param rotationVector 旋转向量 (定义旋转轴和大小)
     *                      - 方向: 旋转轴方向
     *                      - 大小: 旋转强度/扭矩大小 (N·m)
     * @param position 旋转作用位置 (模型空间坐标)
     * @param leverArm 力臂长度 (米，可选)
     */
    public static rotatordata applyRotationAtPosition(
            Vector3d rotationVector,
            Vector3d position,
            double leverArm
    ) {
        // 1. 从旋转向量提取信息
        double rotationStrength = rotationVector.length();
        if (rotationStrength < 0.001) {
            return new rotatordata(new Vector3d(0, 0, 0), new Vector3d(0, 0, 0),
                    new Vector3d(0, 0, 0), new Vector3d(0, 0, 0));
        }

        Vector3d rotationAxis = new Vector3d(rotationVector).normalize();

        // 2. 直接创建力对，简化处理
        return applyTorqueAsForceCouple(
                rotationVector,  // 扭矩向量
                position,
                leverArm
        );
    }

    /**
     * 简化的方法：使用默认力臂
     */
    public static rotatordata applyRotationAtPosition(
            Vector3d rotationVector,
            Vector3d position
    ) {
        double autoLeverArm = calculateOptimalLeverArm(rotationVector.length());
        return applyRotationAtPosition(rotationVector, position, autoLeverArm);
    }

    /**
     * 计算最优力臂
     */
    private static double calculateOptimalLeverArm(double torqueMagnitude) {
        double baseLever = 2.0;

        if (torqueMagnitude < 100) {
            return 0.5;
        } else if (torqueMagnitude < 1000) {
            return 1.0;
        } else if (torqueMagnitude < 10000) {
            return 2.0;
        } else {
            return 5.0;
        }
    }

    /**
     * 应用力对产生扭矩 - 修正版本
     */
    private static rotatordata applyTorqueAsForceCouple(
            Vector3d torque,
            Vector3d center,
            double leverArm
    ) {
        double torqueMagnitude = torque.length();
        if (torqueMagnitude < 0.001) {
            return new rotatordata(new Vector3d(0, 0, 0), new Vector3d(0, 0, 0),
                    new Vector3d(0, 0, 0), new Vector3d(0, 0, 0));
        }

        Vector3d rotationAxis = new Vector3d(torque).normalize();

        // 1. 选择力方向（必须垂直于旋转轴）
        Vector3d forceDirection = findOrthogonalVector(rotationAxis);

        // 2. 计算力大小：τ = F * d  => F = τ / d
        double forceMagnitude = torqueMagnitude / leverArm;
        Vector3d force = new Vector3d(forceDirection).mul(forceMagnitude);

        // 3. 计算偏移方向（垂直于力和旋转轴）
        Vector3d offsetDirection = new Vector3d(forceDirection).cross(rotationAxis).normalize();

        // 如果交叉积结果太小（向量几乎平行），选择另一个方向
        if (offsetDirection.length() < 0.1) {
            // 尝试另一个正交向量
            Vector3d ortho1 = findOrthogonalVector(rotationAxis);
            Vector3d ortho2 = new Vector3d(rotationAxis).cross(ortho1).normalize();
            offsetDirection = ortho2;
        }

        // 4. 计算两个力作用点
        Vector3d offset = new Vector3d(offsetDirection).mul(leverArm / 2.0);
        Vector3d point1 = new Vector3d(center).add(offset);
        Vector3d point2 = new Vector3d(center).sub(offset);

        // 5. 计算两个力（大小相等，方向相反）
        Vector3d force1 = new Vector3d(force);
        Vector3d force2 = new Vector3d(force).negate();

        // 验证净力为零
        Vector3d netForce = new Vector3d(force1).add(force2);
        if (Math.abs(netForce.length()) > 0.001) {
            System.err.println("Warning: Non-zero net force: " + netForce.length());
        }

        // 6. 验证扭矩
        Vector3d r1 = new Vector3d(point1).sub(center);
        Vector3d r2 = new Vector3d(point2).sub(center);
        Vector3d calcTorque = new Vector3d(r1).cross(force1).add(new Vector3d(r2).cross(force2));

        // 调试输出
//        System.out.printf("Applied rotation at %s:\n", center);
//        System.out.printf("  Desired torque: %s (%.1f N·m)\n", rotationAxis, torqueMagnitude);
//        System.out.printf("  Calculated torque: %s (%.1f N·m)\n", calcTorque.normalize(), calcTorque.length());
//        System.out.printf("  Force: %.1f N, Lever: %.2f m\n", forceMagnitude, leverArm);
//        System.out.printf("  Points: %s and %s\n", point1, point2);
//        System.out.printf("  Offset direction: %s\n\n", offsetDirection);

        return new rotatordata(force1, force2, point1, point2);
    }

    /**
     * 找到与给定向量正交的向量
     */
    private static Vector3d findOrthogonalVector(Vector3d axis) {
        axis = new Vector3d(axis).normalize();

        // 尝试标准轴
        if (Math.abs(axis.dot(new Vector3d(1, 0, 0))) < 0.9) {
            Vector3d result = new Vector3d(1, 0, 0);
            result.sub(new Vector3d(axis).mul(axis.dot(result))); // 正交化
            return result.normalize();
        } else if (Math.abs(axis.dot(new Vector3d(0, 1, 0))) < 0.9) {
            Vector3d result = new Vector3d(0, 1, 0);
            result.sub(new Vector3d(axis).mul(axis.dot(result))); // 正交化
            return result.normalize();
        } else {
            Vector3d result = new Vector3d(0, 0, 1);
            result.sub(new Vector3d(axis).mul(axis.dot(result))); // 正交化
            return result.normalize();
        }
    }
}