package cn.luim.platform.server.uaa.service;

import cn.luim.platform.server.uaa.controller.request.ClientCreateRequest;
import cn.luim.platform.server.uaa.controller.response.ClientCreateResponse;
import cn.luim.platform.server.uaa.model.dto.ClientDetailDTO;

public interface ClientService {

	ClientCreateResponse create(ClientCreateRequest clientCreateRequest);

	ClientDetailDTO getDetail(String clientId);
}
