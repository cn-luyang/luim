package cn.luim.support.id.common.convert;

import cn.luim.support.id.controller.request.SegmentConfigCreateRequest;
import cn.luim.support.id.mapper.entity.SegmentConfigDO;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface SegmentConfigConvert {

	SegmentConfigDO toSegmentConfigDO(SegmentConfigCreateRequest request);
}
