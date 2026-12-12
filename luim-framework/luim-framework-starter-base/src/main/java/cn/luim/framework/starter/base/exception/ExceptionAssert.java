package cn.luim.framework.starter.base.exception;

import cn.luim.framework.starter.base.enums.IBaseEnum;
import cn.luim.framework.starter.base.utils.ObjectUtil;
import cn.luim.framework.starter.base.utils.StringUtil;

/**
 * 业务异常断言接口，正向断言
 *
 * @author yang.lu
 */
public interface ExceptionAssert<T> extends IBaseEnum<T> {

	default BusinessException newException() {
		return new BusinessException(this);
	}

	default BusinessException newException(Throwable cause) {
		return new BusinessException(this, cause);
	}

	private BusinessException newException(Object... args) {
		return BusinessException.builder()
			.code(StringUtil.toStringOrNull(getCode()))
			.message(getMessage())
			.args(args)
			.build();
	}

	/**
	 * 若为 true 则抛出异常
	 *
	 * @param condition 待判断的布尔表达式
	 * @author yang.lu
	 */
	default void isTrue(boolean condition) {
		if (condition) {
			throw newException();
		}
	}

	default void isTrue(boolean condition, Object... args) {
		if (condition) {
			throw newException(args);
		}
	}

	/**
	 * 若为 false 则抛出异常
	 *
	 * @param condition 待判断的布尔表达式
	 * @author yang.lu
	 */
	default void isFalse(boolean condition) {
		if (!condition) {
			throw newException();
		}
	}

	/**
	 * 若为 null 则抛出异常
	 *
	 * @param object 被检查的对象
	 * @author yang.lu
	 */
	default void isNull(Object object) {
		if (ObjectUtil.isNull(object)) {
			throw newException();
		}
	}

	/**
	 * 若不为 null 则抛出异常
	 *
	 * @param object 被检查的对象
	 * @author yang.lu
	 */
	default void notNull(Object object) {
		if (ObjectUtil.isNull(object)) {
			throw newException();
		}
	}
}
