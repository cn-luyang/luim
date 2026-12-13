package cn.luim.platform.server.uac.mapper;

import cn.luim.platform.server.uac.mapper.entity.EmployeeDO;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface EmployeeMapper extends BaseMapper<EmployeeDO> {
}
