package cn.luim.platform.server.uac.service;

import cn.luim.platform.server.uac.controller.request.CreateUserRequest;
import cn.luim.platform.server.uac.controller.response.CreateUserResponse;
import cn.luim.platform.server.uac.service.dto.UserDetailDTO;
import jakarta.validation.Valid;

public interface UserService {

	CreateUserResponse create(@Valid CreateUserRequest createUserRequest);

	UserDetailDTO getDetail(String userId);
}
