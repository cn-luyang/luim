package cn.luim.platform.server.uaa.service;

import cn.luim.platform.server.uaa.model.command.CreateUserTokenCommand;
import cn.luim.platform.server.uaa.model.dto.CreateUserTokenDTO;

/**
 * @author yang.lu
 */
public interface TokenService {

	CreateUserTokenDTO createUserToken(CreateUserTokenCommand command);
}
