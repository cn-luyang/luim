//package cn.luim.framework.starter.id.snowflake;
//
//import cn.luim.framework.starter.base.exception.BusinessException;
//import cn.luim.framework.starter.base.model.Result;
//import cn.luim.framework.starter.base.model.ResultOps;
//import cn.luim.framework.starter.base.utils.AssertUtil;
//import cn.luim.framework.starter.base.utils.NetUtil;
//import cn.luim.framework.starter.base.utils.RuntimeUtil;
//import cn.luim.framework.starter.base.utils.SpringUtil;
//import cn.luim.framework.starter.base.utils.constant.StringPool;
//import cn.luim.framework.starter.id.dubbo.snowflake.SnowflakeRpcService;
//import cn.luim.framework.starter.id.dubbo.snowflake.beans.ApplyWorkerIdDTO;
//import org.slf4j.Logger;
//import org.slf4j.LoggerFactory;
//
///**
// * 雪花机器标识租约管理器
// * <p>
// * 负责调用远程发号服务申请机器标识与位宽配置，并维护后台心跳续期、异常换号与停机释放
// *
// * @author yang.lu
// */
//public class SnowflakeWorkerManager {
//
//	private static final Logger logger = LoggerFactory.getLogger(SnowflakeWorkerManager.class);
//
//	/** 雪花远程服务接口 */
//	private final SnowflakeRpcService snowflakeRpcService;
//
//	public SnowflakeWorkerManager(SnowflakeRpcService snowflakeRpcService) {
//		this.snowflakeRpcService = snowflakeRpcService;
//	}
//
//	private String buildInstanceId() {
//		logger.info("进入 [buildInstanceId] 方法");
//
//		String appName = SpringUtil.getApplicationName();
//		AssertUtil.notBlank(appName, "spring.application.name 为空");
//
//		String env = SpringUtil.getActiveProfile("default");
//		String ip = NetUtil.getLocalhostStr();
//		String port = SpringUtil.getProperty("server.port");
//		String startTime = String.valueOf(RuntimeUtil.getJvmStartTime());
//
//		String instanceId = String.join(StringPool.POUND, env, appName, ip, port, startTime);
//		logger.info("实例 ID 构建完成 | instanceId: {}", instanceId);
//
//		return instanceId;
//	}
//
//	/**
//	 * 申请 workerId
//	 *
//	 * @param instanceId 实例 ID
//	 * @return 合法的机器标识与位宽配置响应
//	 * @throws IllegalStateException 远程调用失败或服务端返回配置不完整时抛出
//	 */
//	private ApplyWorkerIdDTO applyWorkerId(String instanceId) {
//
//		logger.info("进入 [applyWorkerId] 方法 | instanceId: {}", instanceId);
//		AssertUtil.notBlank(instanceId, "instanceId 不能为空");
//
//		logger.info("[RPC-请求] 申请 WorkerId | instanceId: {}", instanceId);
//		Result<ApplyWorkerIdDTO> result = snowflakeRpcService.applyWorkerId(instanceId);
//		logger.info("[RPC-响应] 申请 WorkerId | result: {}", result);
//
//		ApplyWorkerIdDTO data = ResultOps.ofNullable(result)
//			.requireNonNull("申请 WorkerId 响应为空")
//			.requireSuccess(r -> new BusinessException(r.getCode(), "申请 WorkerId 失败: " + r.getMessage()))
//			.requireData("申请 WorkerId 数据为空")
//			.get();
//
//		logger.info("WorkerId 申请成功 | instanceId: {}, workerId: {}, bits: {}+{}+{}",
//			instanceId,
//			data.getWorkerId(),
//			data.getTimestampBits(),
//			data.getWorkerIdBits(),
//			data.getSequenceBits()
//		);
//
//		return data;
//	}
//}
