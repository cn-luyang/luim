//package cn.luim.infra.server.id.service.impl;
//
//import cn.luim.framework.starter.base.utils.AssertUtil;
//import cn.luim.infra.server.id.beans.biz.bo.ApplyWorkerIdBO;
//import cn.luim.infra.server.id.config.SnowflakeProperties;
//import cn.luim.infra.server.id.repository.SnowflakeRepository;
//import cn.luim.infra.server.id.service.SnowflakeService;
//import lombok.RequiredArgsConstructor;
//import org.slf4j.Logger;
//import org.slf4j.LoggerFactory;
//import org.springframework.stereotype.Service;
//
///**
// * 雪花算法相关业务接口实现
// *
// * @author yang.lu
// */
//@Service
//@RequiredArgsConstructor
//public class SnowflakeServiceImpl implements SnowflakeService {
//
//	private static final Logger logger = LoggerFactory.getLogger(SnowflakeServiceImpl.class);
//
//	private final SnowflakeRepository snowflakeRepository;
//	private final SnowflakeProperties snowflakeProperties;
//
//	@Override
//	public ApplyWorkerIdBO applyWorkerId(String instanceId) {
//		logger.info("进入 [applyWorkerId] 方法 | instanceId: {}", instanceId);
//		AssertUtil.notBlank(instanceId, "instanceId 不能为空");
//
//		int capacity = 1 << snowflakeProperties.getWorkerIdBits();
//		long leaseTtlMs = snowflakeProperties.getLeaseTtl().toMillis();
//
//		return null;
//	}
//}
