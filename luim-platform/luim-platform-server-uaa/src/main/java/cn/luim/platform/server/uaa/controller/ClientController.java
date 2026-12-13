package cn.luim.platform.server.uaa.controller;

import cn.luim.framework.starter.base.model.Result;
import cn.luim.framework.starter.security.annotation.Anonymous;
import cn.luim.platform.server.uaa.controller.request.ClientCreateRequest;
import cn.luim.platform.server.uaa.controller.response.ClientCreateResponse;
import cn.luim.platform.server.uaa.service.ClientService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @author yang.lu
 */
@Anonymous
@RestController
@RequiredArgsConstructor
@RequestMapping("/client")
public class ClientController {

	private final ClientService clientService;

	@PostMapping
	public Result<ClientCreateResponse> create(@RequestBody ClientCreateRequest clientCreateRequest) {
		return Result.success(clientService.create(clientCreateRequest));
	}
}
