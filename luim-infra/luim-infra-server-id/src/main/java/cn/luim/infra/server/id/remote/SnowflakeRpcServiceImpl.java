package cn.luim.infra.server.id.remote;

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
public class SnowflakeRpcServiceImpl{

	private static final Logger logger = LoggerFactory.getLogger(SnowflakeRpcServiceImpl.class);

}
