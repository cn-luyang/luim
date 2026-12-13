package cn.luim.support.id.remote;

import cn.luim.framework.starter.base.enums.ResultEnum;
import cn.luim.framework.starter.base.model.Result;
import cn.luim.framework.starter.base.utils.StringUtil;
import cn.luim.framework.starter.id.dubbo.snowflake.SnowflakeRpcService;
import cn.luim.framework.starter.id.dubbo.snowflake.response.ApplyWorkerIdResponse;
import lombok.RequiredArgsConstructor;
import org.apache.dubbo.config.annotation.DubboService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * 雪花算法 Dubbo 远程服务实现
 *
 * @author yang.lu
 */
@DubboService
@RequiredArgsConstructor
public class SnowflakeRpcServiceImpl implements SnowflakeRpcService {

	private static final Logger logger = LoggerFactory.getLogger(SnowflakeRpcServiceImpl.class);

	@Override
	public Result<ApplyWorkerIdResponse> applyWorkerId(String instanceId) {

		logger.info("[RPC-接收] 申请 WorkerId | instanceId: {}", instanceId);

		if (StringUtil.isBlank(instanceId)) {
			return Result.failure(ResultEnum.PARAM_MISSING, "instanceId 为空");
		}

		return null;
	}
}
