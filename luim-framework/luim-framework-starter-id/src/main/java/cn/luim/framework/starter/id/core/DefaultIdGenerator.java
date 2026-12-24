//package cn.luim.framework.starter.id.core;
//
//import cn.luim.framework.starter.id.snowflake.SnowflakeIdGenerator;
//
///**
// * 分布式 ID 默认门面实现
// *
// * @author yang.lu
// */
//public class DefaultIdGenerator implements IdGenerator {
//
//	/** 雪花算法发号器，未启用雪花模式时为 null */
//	private final SnowflakeIdGenerator snowflakeIdGenerator;
//
//	/**
//	 * 构建默认发号门面
//	 *
//	 * @param snowflakeIdGenerator 雪花算法发号器，未启用时可为 null
//	 */
//	public DefaultIdGenerator(SnowflakeIdGenerator snowflakeIdGenerator) {
//		this.snowflakeIdGenerator = snowflakeIdGenerator;
//	}
//
//	/**
//	 * 生成雪花模式 64 位 ID
//	 *
//	 * @return 全局唯一且趋势递增的 64 位正整数 ID
//	 * @throws IllegalStateException 未启用雪花模式时抛出
//	 */
//	@Override
//	public long nextSnowflakeId() {
//		if (snowflakeIdGenerator == null) {
//			throw new IllegalStateException("雪花模式未启用，请检查 luim.id.snowflake.enabled 配置");
//		}
//		return snowflakeIdGenerator.nextId();
//	}
//}
