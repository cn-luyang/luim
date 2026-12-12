package cn.luim.framework.starter.web.handler;

import cn.luim.framework.starter.base.exception.BusinessException;
import cn.luim.framework.starter.base.model.Result;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * 全局异常
 *
 * @author yang.lu
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

	private static final Logger logger = LoggerFactory.getLogger(GlobalExceptionHandler.class);

	@ExceptionHandler(BusinessException.class)
	public Result<?> handleBaseException(BusinessException e) {
		logger.error("业务异常: code={}, message={}", e.getCode(), e.getMessage());
		return Result.failure(e.getMessage());
	}
}
