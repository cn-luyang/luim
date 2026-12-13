package cn.luim.platform.server.uaa.mapper;

import cn.luim.platform.server.uaa.mapper.entity.TokenDO;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface TokenMapper extends BaseMapper<TokenDO> {
}
