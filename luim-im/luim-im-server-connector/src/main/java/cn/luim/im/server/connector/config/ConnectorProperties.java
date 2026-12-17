package cn.luim.im.server.connector.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.Duration;

/**
 * IM 长连接网关配置属性
 *
 * @author yang.lu
 */
@Getter
@Setter
@ConfigurationProperties(prefix = ConnectorProperties.PREFIX)
public class ConnectorProperties {

	public static final String PREFIX = "luim.im.connector";

	/** 监听地址 */
	private String host = "0.0.0.0";
	/** 监听端口 */
	private int port = 9000;
	/** WebSocket 挂载路径 */
	private String websocketPath = "/ws";
	/** Boss 线程数 */
	private int bossThreads = 1;
	/** Worker 线程数（0 表示使用 Netty 默认值） */
	private int workerThreads = 0;
	/** 全连接队列长度 */
	private int backlog = 1024;
	/** 单帧最大字节数（默认 64KB） */
	private int maxFrameSize = 65536;
	/** 读空闲超时时间 */
	private Duration readerIdleTimeout = Duration.ofSeconds(60);
	/** 优雅停机静默期 */
	private Duration shutdownQuietPeriod = Duration.ofSeconds(1);
	/** 优雅停机最大等待时间 */
	private Duration shutdownTimeout = Duration.ofSeconds(5);
}
