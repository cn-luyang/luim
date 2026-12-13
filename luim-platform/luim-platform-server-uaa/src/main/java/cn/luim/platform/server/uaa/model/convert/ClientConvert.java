package cn.luim.platform.server.uaa.model.convert;

import cn.luim.framework.starter.base.utils.id.IdUtil;
import cn.luim.platform.server.uaa.controller.request.ClientCreateRequest;
import cn.luim.platform.server.uaa.mapper.entity.ClientDO;
import cn.luim.platform.server.uaa.model.dto.ClientDetailDTO;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

/**
 * 客户端相关对象转换
 *
 * @author yang.lu
 */
@Mapper(
	componentModel = "spring",
	imports = {
		IdUtil.class
	})
public interface ClientConvert {

	@Mapping(target = "clientId", expression = "java(\"cli_\" + IdUtil.nanoId(16))")
	ClientDO toEntity(ClientCreateRequest clientCreateRequest, String clientSecret);

	ClientDetailDTO toClientDetailDTO(ClientDO clientDO);
}
