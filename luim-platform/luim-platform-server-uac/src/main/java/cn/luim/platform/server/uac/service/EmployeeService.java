package cn.luim.platform.server.uac.service;

import cn.luim.platform.server.uac.service.command.CreateEmployeeCommand;

public interface EmployeeService {

	public void create(CreateEmployeeCommand command);
}
