package cn.luim.infra.server.id.common.enums;

import cn.luim.framework.starter.base.exception.ExceptionAssert;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;


@Getter
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public enum ErrorCode implements ExceptionAssert<String> {
;

	private final String code;
	private final String message;
}
