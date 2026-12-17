package cn.luim.im.server.connector.transport;

import cn.luim.im.server.connector.config.ConnectorProperties;
import cn.luim.im.server.connector.handler.ConnectorServerHandler;
import cn.luim.im.server.connector.handler.HeartbeatHandler;
import io.netty.channel.ChannelInitializer;
import io.netty.channel.ChannelPipeline;
import io.netty.channel.socket.SocketChannel;
import io.netty.handler.codec.http.HttpObjectAggregator;
import io.netty.handler.codec.http.HttpServerCodec;
import io.netty.handler.codec.http.websocketx.WebSocketServerProtocolConfig;
import io.netty.handler.codec.http.websocketx.WebSocketServerProtocolHandler;
import io.netty.handler.timeout.IdleStateHandler;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;

/**
 * Netty Channel 管道初始化器
 *
 * @author yang.lu
 */
@Component
@RequiredArgsConstructor
public class ConnectorChannelInitializer extends ChannelInitializer<SocketChannel> {

	private final ConnectorProperties properties;
	private final HeartbeatHandler heartbeatHandler;
	private final ConnectorServerHandler serverHandler;

	@Override
	protected void initChannel(SocketChannel ch) {
		ChannelPipeline pipeline = ch.pipeline();
		pipeline.addLast("idleState", new IdleStateHandler(
			properties.getReaderIdleTimeout().toMillis(), 0, 0, TimeUnit.MILLISECONDS));
		pipeline.addLast("httpCodec", new HttpServerCodec());
		pipeline.addLast("httpAggregator", new HttpObjectAggregator(properties.getMaxFrameSize()));

		WebSocketServerProtocolConfig wsConfig = WebSocketServerProtocolConfig.newBuilder()
			.websocketPath(properties.getWebsocketPath())
			.maxFramePayloadLength(properties.getMaxFrameSize())
			.dropPongFrames(false)
			.checkStartsWith(true)
			.build();
		pipeline.addLast("wsProtocol", new WebSocketServerProtocolHandler(wsConfig));
		pipeline.addLast("heartbeatHandler", heartbeatHandler);
		pipeline.addLast("connectorHandler", serverHandler);
	}
}
