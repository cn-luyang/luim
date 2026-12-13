package cn.luim.platform.server.uaa.service;

import cn.luim.platform.server.uaa.model.command.UserLoginCommand;
import cn.luim.platform.server.uaa.model.dto.UserLoginDTO;

public interface AuthService {

	UserLoginDTO login(UserLoginCommand command);
}
