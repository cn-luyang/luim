package cn.luim.platform.server.uaa.controller;

import cn.luim.framework.starter.base.model.Result;
import cn.luim.framework.starter.security.annotation.Anonymous;
import cn.luim.platform.server.uaa.model.command.UserLoginCommand;
import cn.luim.platform.server.uaa.model.dto.UserLoginDTO;
import cn.luim.platform.server.uaa.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 认证相关控制器
 *
 * @author yang.lu
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/auth")
public class AuthController {

	private final AuthService authService;

	@Anonymous
	@PostMapping("/login")
	public Result<UserLoginDTO> login(@RequestBody UserLoginCommand command) {
		return Result.success(authService.login(command));
	}
}
