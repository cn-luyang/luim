package cn.luim.framework.starter.base.model;

import cn.luim.framework.starter.base.enums.IBaseEnum;
import cn.luim.framework.starter.base.enums.ResultEnum;
import cn.luim.framework.starter.base.exception.BusinessException;

import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;

/**
 * {@link Result} 链式操作工具
 *
 * @author yang.lu
 */
public class ResultOps<T> {

	private final Result<T> original;

	private ResultOps(Result<T> original) {
		this.original = original;
	}

	public static <T> ResultOps<T> ofNullable(Result<T> result) {
		return new ResultOps<>(result);
	}

	// ==================== 状态判断 ====================

	public boolean isPresent() {
		return original != null;
	}

	public boolean isSuccess() {
		return original != null && original.isSuccess();
	}

	public boolean isFailure() {
		return !isSuccess();
	}

	public String getCode() {
		return original != null ? original.getCode() : null;
	}

	public String getMessage() {
		return original != null ? original.getMessage() : null;
	}

	// ==================== 条件回调 ====================

	public ResultOps<T> ifSuccess(Consumer<T> action) {
		if (isSuccess()) {
			action.accept(original.getData());
		}
		return this;
	}

	public ResultOps<T> ifFailure(Consumer<Result<T>> action) {
		if (isFailure()) {
			action.accept(original);
		}
		return this;
	}

	// ==================== 逐层校验 ====================

	public ResultOps<T> requireNonNull() {
		return requireNonNull(ResultEnum.FAILURE);
	}

	public ResultOps<T> requireNonNull(String message) {
		return requireNonNull(() -> new BusinessException(message));
	}

	public ResultOps<T> requireNonNull(IBaseEnum<?> error) {
		return requireNonNull(() -> new BusinessException(error));
	}

	public ResultOps<T> requireNonNull(Supplier<? extends RuntimeException> exceptionSupplier) {
		if (original == null) {
			throw exceptionSupplier.get();
		}
		return this;
	}

	/** 校验成功；失败时透传原 code 与 message */
	public ResultOps<T> requireSuccess() {
		requireNonNull();
		if (original.noSuccess()) {
			throw new BusinessException(original.getCode(), original.getMessage());
		}
		return this;
	}

	/** 校验成功；保留原 code，使用自定义 message */
	public ResultOps<T> requireSuccess(String message) {
		if (original == null) {
			throw new BusinessException(message);
		}
		if (original.noSuccess()) {
			throw new BusinessException(original.getCode(), message);
		}
		return this;
	}

	public ResultOps<T> requireSuccess(IBaseEnum<?> error) {
		return requireSuccess(() -> new BusinessException(error));
	}

	public ResultOps<T> requireSuccess(Supplier<? extends RuntimeException> exceptionSupplier) {
		if (isFailure()) {
			throw exceptionSupplier.get();
		}
		return this;
	}

	/** 校验成功；业务失败时按原 Result 构造异常（入参保证非空） */
	public ResultOps<T> requireSuccess(Function<Result<T>, ? extends RuntimeException> exceptionMapper) {
		requireNonNull();
		if (original.noSuccess()) {
			throw exceptionMapper.apply(original);
		}
		return this;
	}

	/** 校验成功且 data 非空 */
	public ResultOps<T> requireData() {
		return requireData(ResultEnum.FAILURE);
	}

	public ResultOps<T> requireData(String message) {
		return requireData(() -> new BusinessException(message));
	}

	public ResultOps<T> requireData(IBaseEnum<?> error) {
		return requireData(() -> new BusinessException(error));
	}

	public ResultOps<T> requireData(Supplier<? extends RuntimeException> exceptionSupplier) {
		requireSuccess();
		if (original.getData() == null) {
			throw exceptionSupplier.get();
		}
		return this;
	}

	// ==================== 终结取值 ====================

	public T get() {
		return isSuccess() ? original.getData() : null;
	}

	public T orElse(T other) {
		T data = get();
		return data != null ? data : other;
	}

	public T orElseGet(Supplier<? extends T> supplier) {
		T data = get();
		return data != null ? data : supplier.get();
	}

	public T orElseThrow() {
		return requireData().get();
	}

	public T orElseThrow(Supplier<? extends RuntimeException> exceptionSupplier) {
		T data = get();
		if (data == null) {
			throw exceptionSupplier.get();
		}
		return data;
	}

	public Optional<T> toOptional() {
		return Optional.ofNullable(get());
	}
}
