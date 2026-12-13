package cn.luim.infra.server.id.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.Duration;

/**
 * 雪花算法配置属性
 *
 * @author yang.lu
 */
@Getter
@Setter
@ConfigurationProperties(prefix = SnowflakeProperties.PREFIX)
public class SnowflakeProperties {

	public static final String PREFIX = "luim.id.snowflake";

	/** 起始纪元时间戳（2024-01-01 00:00:00 UTC），上线后不可修改 */
	private long epoch = 1704067200000L;
	/** 时间戳位数（40 位约可用 34.8 年） */
	private int timestampBits = 40;
	/** 机器标识位数（12 位支持 4096 并发节点） */
	private int workerIdBits = 12;
	/** 毫秒内序列号位数（10 位支持单机 102.4 万 QPS） */
	private int sequenceBits = 10;

	/** Redis Key 命名空间前缀 */
	private String namespace = "luim:id:worker";
	/** 租约过期时长 */
	private Duration leaseTtl = Duration.ofSeconds(60);
	/** 建议客户端心跳续期间隔 */
	private Duration renewInterval = Duration.ofSeconds(20);
	/** 优雅释放后的冷却保护时长 */
	private Duration cooldown = Duration.ofSeconds(10);
}
