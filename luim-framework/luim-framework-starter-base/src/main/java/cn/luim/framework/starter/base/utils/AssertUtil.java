package cn.luim.framework.starter.base.utils;

import lombok.experimental.UtilityClass;

/**
 * 参数与状态断言工具类
 * <p>
 * 参考 Hutool Assert 风格，校验通过后返回原值便于单行赋值
 *
 * @author yang.lu
 */
@UtilityClass
public class AssertUtil {

	/**
	 * 断言布尔表达式为 true，否则抛出 {@link IllegalArgumentException}
	 *
	 * @param expression 布尔表达式
	 * @param message    异常信息模板（支持 %s、%d 占位符）
	 * @param params     模板参数
	 * @throws IllegalArgumentException 表达式为 false 时抛出
	 */
	public static void isTrue(boolean expression, String message, Object... params) {
		if (!expression) {
			throw new IllegalArgumentException(formatMessage(message, params));
		}
	}

	/**
	 * 断言运行状态为 true，否则抛出 {@link IllegalStateException}
	 *
	 * @param expression 状态表达式
	 * @param message    异常信息模板
	 * @param params     模板参数
	 * @throws IllegalStateException 状态为 false 时抛出
	 */
	public static void state(boolean expression, String message, Object... params) {
		if (!expression) {
			throw new IllegalStateException(formatMessage(message, params));
		}
	}

	/**
	 * 断言对象非 null，校验通过后返回原对象
	 *
	 * @param object  待检查对象
	 * @param message 异常信息模板
	 * @param params  模板参数
	 * @param <T>     对象类型
	 * @return 非 null 的原对象
	 * @throws IllegalArgumentException 对象为 null 时抛出
	 */
	public static <T> T notNull(T object, String message, Object... params) {
		if (ObjectUtil.isNull(object)) {
			throw new IllegalArgumentException(formatMessage(message, params));
		}
		return object;
	}

	/**
	 * 断言字符串非空白，校验通过后返回原字符串
	 *
	 * @param text    待检查字符序列
	 * @param message 异常信息模板
	 * @param params  模板参数
	 * @param <T>     字符序列类型
	 * @return 非空白的原字符序列
	 * @throws IllegalArgumentException 字符序列为 null、空串或仅含空白符时抛出
	 */
	public static <T extends CharSequence> T notBlank(T text, String message, Object... params) {
		if (StringUtil.isBlank(text)) {
			throw new IllegalArgumentException(formatMessage(message, params));
		}
		return text;
	}

	/**
	 * 断言长整型数值处于闭区间 [min, max] 内，校验通过后返回原值
	 *
	 * @param value   待检查数值
	 * @param min     最小值（包含）
	 * @param max     最大值（包含）
	 * @param message 异常信息模板
	 * @param params  模板参数
	 * @return 合法的原数值
	 * @throws IllegalArgumentException 数值超出区间时抛出
	 */
	public static long checkBetween(long value, long min, long max, String message, Object... params) {
		if (value < min || value > max) {
			throw new IllegalArgumentException(formatMessage(message, params));
		}
		return value;
	}

	/**
	 * 格式化异常信息，无参数时原样返回避免普通百分号触发格式化异常
	 *
	 * @param template 信息模板
	 * @param params   模板参数
	 * @return 格式化后的文本
	 */
	private static String formatMessage(String template, Object... params) {
		if (StringUtil.isBlank(template) || ArrayUtil.isEmpty(params)) {
			return template;
		}
		return StringUtil.format(template, params);
	}
}
