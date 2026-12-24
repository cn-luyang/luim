//package cn.luim.framework.starter.id.core;
//
///**
// * 分布式 ID 统一生成门面
// * <p>
// * 选型指引：
// * 1. 雪花模式（{@link #nextSnowflakeId()}）：本地生成、趋势递增、不暴露业务量，适合消息 ID、表主键、日志与事件 ID
// * 2. 号段模式（后续扩展）：按业务紧凑递增、无时钟依赖，适合用户号、群号与连续流水号
// *
// * @author yang.lu
// */
//public interface IdGenerator {
//
//	/**
//	 * 生成雪花模式 64 位 ID
//	 * <p>
//	 * 适用于高并发本地生成、需要时间趋势递增的场景，如 IM 消息 ID、业务表主键、事件与日志 ID
//	 *
//	 * @return 全局唯一且趋势递增的 64 位正整数 ID
//	 */
//	long nextSnowflakeId();
//
//	/**
//	 * 生成字符串形式的雪花 ID
//	 * <p>
//	 * 适用于需要直接返回前端 JSON 的场景，避免超出 JS 53 位安全整数导致精度丢失
//	 *
//	 * @return 十进制字符串形式的雪花 ID
//	 */
//	default String nextSnowflakeIdStr() {
//		return Long.toString(nextSnowflakeId());
//	}
//}
