package cn.luim.im.server.gateway.pipeline;

import cn.luim.im.server.gateway.codec.WebSocketProtobufCodec;
import cn.luim.im.server.gateway.config.GatewayProperties;
import cn.luim.im.server.gateway.handler.HeartbeatHandler;
import io.netty.channel.ChannelInitializer;
import io.netty.channel.ChannelPipeline;
import io.netty.channel.socket.SocketChannel;
import io.netty.handler.codec.http.HttpObjectAggregator;
import io.netty.handler.codec.http.HttpServerCodec;
import io.netty.handler.codec.http.websocketx.WebSocketServerProtocolConfig;
import io.netty.handler.codec.http.websocketx.WebSocketServerProtocolHandler;
import io.netty.handler.timeout.IdleStateHandler;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;

/**
 * 管道初始化
 *
 * @author yang.lu
 */
@Component
@RequiredArgsConstructor
public class GatewayChannelInitializer extends ChannelInitializer<SocketChannel> {

	private static final Logger logger = LoggerFactory.getLogger(GatewayChannelInitializer.class);

	/** Netty 配置属性 */
	private final GatewayProperties.Netty properties;
	/** 心跳与空闲检测 */
	private final HeartbeatHandler heartbeatHandler;
	/** WebSocket Protobuf 编解码器 */
	private final WebSocketProtobufCodec webSocketProtobufCodec;

	@Override
	protected void initChannel(SocketChannel ch) throws Exception {

		ChannelPipeline pipeline = ch.pipeline();

		// 读空闲检测：超时未收到客户端数据时触发 IdleStateEvent
		pipeline.addLast("idleState", new IdleStateHandler(properties.getReaderIdleSeconds(), 0, 0, TimeUnit.SECONDS));

		// HTTP 编解码与聚合：WebSocket 握手基于 HTTP Upgrade 请求
		pipeline.addLast("httpCodec", new HttpServerCodec());
		pipeline.addLast("httpAggregator", new HttpObjectAggregator(properties.getMaxFrameSize()));

		// WebSocket 协议处理：完成握手以及 Close/Ping/Pong 控制帧处理
		WebSocketServerProtocolConfig wsConfig = WebSocketServerProtocolConfig.newBuilder()
			.websocketPath(properties.getWebsocketPath())
			.handshakeTimeoutMillis(properties.getHandshakeTimeoutMillis())
			.maxFramePayloadLength(properties.getMaxFrameSize())
			.checkStartsWith(true)
			.build();

		// WebSocket 协议处理：完成握手以及 Close/Ping/Pong 控制帧处理
		pipeline.addLast("wsProtocol", new WebSocketServerProtocolHandler(wsConfig));

		// WebSocket 二进制帧 <-> GatewayRequest / GatewayResponse 编解码
		pipeline.addLast("protobufCodec", webSocketProtobufCodec);

		// 心跳与空闲检测处理
		pipeline.addLast("heartbeat", heartbeatHandler);

		logger.debug("Netty channel 初始化完成, remote:{}", ch.remoteAddress());
	}
}
