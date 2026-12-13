package cn.luim.platform.server.uac.common.convert;

import cn.luim.framework.starter.base.enums.IBaseEnum;
import cn.luim.platform.server.uac.common.enums.database.EmployeeType;
import cn.luim.platform.server.uac.mapper.entity.EmployeeDO;
import cn.luim.platform.server.uac.service.command.CreateEmployeeCommand;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(
	componentModel = "spring",
	imports = {
		IBaseEnum.class,
		EmployeeType.class
	})
public interface EmployeeConvert {

	@Mapping(target = "employeeType", expression = "java(IBaseEnum.getByCode(EmployeeType.class, command.getEmployeeType()))")
	EmployeeDO toEmployeeDO(CreateEmployeeCommand command);
}
