package cn.luim.im.server.gateway.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * 网关配置属性
 *
 * @author yang.lu
 */
@Getter
@Setter
@ConfigurationProperties(prefix = GatewayProperties.PREFIX)
public class GatewayProperties {

	public static final String PREFIX = "luim.im.gateway";

	private Netty netty = new Netty();

	@Getter
	@Setter
	public static class Netty{
		/** Netty 监听端口 */
		private int port = 9000;
		/** Boss 线程数（负责接收连接） */
		private int bossThreads = 1;
		/** Worker 线程数（负责读写 IO，0 表示使用 Netty 默认值：CPU 核数 * 2） */
		private int workerThreads = 0;
		/** 服务端等待 accept 的连接队列长度 */
		private int backlog = 2048;
		/** WebSocket 握手路径 */
		private String websocketPath = "/ws";
		/** WebSocket 握手超时时间（毫秒） */
		private long handshakeTimeoutMillis = 10_000L;
		/** 单帧最大字节数（默认 64KB） */
		private int maxFrameSize = 65536;
		/** 读空闲超时时间（秒），超过未收到客户端数据则触发空闲事件 */
		private int readerIdleSeconds = 60;
	}
}
