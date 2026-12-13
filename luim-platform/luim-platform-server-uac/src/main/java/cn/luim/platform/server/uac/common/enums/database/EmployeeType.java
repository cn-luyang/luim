package cn.luim.platform.server.uac.common.enums.database;

import cn.luim.framework.starter.base.enums.IBaseEnum;
import com.baomidou.mybatisplus.annotation.EnumValue;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 员工类型枚举类
 *
 * @author yang.lu
 */
@Getter
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public enum EmployeeType implements IBaseEnum<Integer> {

	REGULAR(1, "正式员工"),
	INTERN(2, "实习生"),
	OUTSOURCED(3, "外协人员"),
	;

	@EnumValue
	private final Integer code;
	private final String message;
}
