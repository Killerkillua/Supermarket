package lyons.tools;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * 精确浮点数运算工具类。
 * <p>
 * Java 的 {@code double} 无法精确表示部分小数，本类基于 {@link BigDecimal} 提供
 * 加减乘除及四舍五入，适用于金额等场景。除法默认保留 {@value #DEF_DIV_SCALE} 位小数。
 */
public class Arith {

	private static final int DEF_DIV_SCALE = 2;

	private Arith() {
	}

	private static BigDecimal toBigDecimal(double value) {
		return new BigDecimal(Double.toString(value));
	}

	/**
	 * 精确的加法运算。
	 *
	 * @param v1 被加数
	 * @param v2 加数
	 * @return 两个参数的和
	 */
	public static double add(double v1, double v2) {
		return toBigDecimal(v1).add(toBigDecimal(v2)).doubleValue();
	}

	/**
	 * 精确的减法运算。
	 *
	 * @param v1 被减数
	 * @param v2 减数
	 * @return 两个参数的差
	 */
	public static double sub(double v1, double v2) {
		return toBigDecimal(v1).subtract(toBigDecimal(v2)).doubleValue();
	}

	/**
	 * 精确的乘法运算。
	 *
	 * @param v1 被乘数
	 * @param v2 乘数
	 * @return 两个参数的积
	 */
	public static double mul(double v1, double v2) {
		return toBigDecimal(v1).multiply(toBigDecimal(v2)).doubleValue();
	}

	/**
	 * 相对精确的除法运算；除不尽时保留 {@value #DEF_DIV_SCALE} 位小数，四舍五入。
	 *
	 * @param v1 被除数
	 * @param v2 除数
	 * @return 两个参数的商
	 */
	public static double div(double v1, double v2) {
		return div(v1, v2, DEF_DIV_SCALE);
	}

	/**
	 * 相对精确的除法运算；除不尽时按 {@code scale} 保留小数位，四舍五入。
	 *
	 * @param v1    被除数
	 * @param v2    除数
	 * @param scale 保留的小数位数
	 * @return 两个参数的商
	 */
	public static double div(double v1, double v2, int scale) {
		if (scale < 0) {
			throw new IllegalArgumentException("scale 必须为非负整数");
		}
		if (v2 == 0) {
			throw new IllegalArgumentException("除数不能为零");
		}
		return toBigDecimal(v1).divide(toBigDecimal(v2), scale, RoundingMode.HALF_UP).doubleValue();
	}

	/**
	 * 精确的小数位四舍五入。
	 *
	 * @param v     需要四舍五入的数字
	 * @param scale 保留的小数位数
	 * @return 四舍五入后的结果
	 */
	public static double round(double v, int scale) {
		if (scale < 0) {
			throw new IllegalArgumentException("scale 必须为非负整数");
		}
		return toBigDecimal(v).setScale(scale, RoundingMode.HALF_UP).doubleValue();
	}
}
