package net.ccvm.advancedvs.api;

import net.minecraft.core.Direction;
import org.joml.Vector3d;
import org.valkyrienskies.core.api.ships.ServerShip;

public class DirectionRotationCalculator {

    /**
     * 计算绕某个Direction方向轴的转速
     * @param ship 船舶物理对象
     * @param direction 旋转轴方向（如Direction.UP表示绕Y轴旋转）
     * @return 转速（RPM）
     */
    public static double getRPMAroundDirection(ServerShip ship, Direction direction) {
        // 1. 获取船舶的角速度（弧度/秒）
        Vector3d angularVelocity = (Vector3d) ship.getAngularVelocity();

        // 2. 将Direction转换为单位向量
        Vector3d axis = directionToVector3d(direction);

        // 3. 计算角速度在轴上的投影（点积）
        double angularSpeed = angularVelocity.dot(axis);

        // 4. 转换为转速（RPM）
        return angularSpeed * 9.54929658551; // 60/(2π)
    }

    /**
     * 将Minecraft的Direction转换为Vector3d单位向量
     */
    private static Vector3d directionToVector3d(Direction direction) {
        return switch (direction) {
            case DOWN -> new Vector3d(0, -1, 0);   // 向下（负Y轴）
            case UP -> new Vector3d(0, 1, 0);      // 向上（正Y轴）
            case NORTH -> new Vector3d(0, 0, -1);  // 向北（负Z轴）
            case SOUTH -> new Vector3d(0, 0, 1);   // 向南（正Z轴）
            case WEST -> new Vector3d(-1, 0, 0);   // 向西（负X轴）
            case EAST -> new Vector3d(1, 0, 0);    // 向东（正X轴）
        };
    }

    /**
     * 获取绕Direction轴的实际角速度向量
     */
    public static Vector3d getAngularVelocityAroundDirection(ServerShip ship, Direction direction) {
        Vector3d angularVelocity = (Vector3d) ship.getAngularVelocity();
        Vector3d axis = directionToVector3d(direction);

        // 投影到方向轴上
        double magnitude = angularVelocity.dot(axis);

        // 返回沿该轴的角速度向量
        return new Vector3d(axis).mul(magnitude);
    }

    /**
     * 检查旋转是否主要是绕特定Direction轴
     * @return 0-1的值，1表示完全绕该轴旋转
     */
    public static double getRotationStability(ServerShip ship, Direction direction) {
        Vector3d angularVelocity = (Vector3d) ship.getAngularVelocity();
        Vector3d axis = directionToVector3d(direction);

        double totalMagnitude = angularVelocity.length();
        if (totalMagnitude == 0) return 1.0; // 完全静止

        // 计算绕该轴的分量大小
        double axisMagnitude = Math.abs(angularVelocity.dot(axis));

        return axisMagnitude / totalMagnitude;
    }
}