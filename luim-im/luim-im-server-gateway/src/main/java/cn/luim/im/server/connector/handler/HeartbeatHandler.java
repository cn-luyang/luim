package cn.luim.im.server.connector.handler;

import io.netty.channel.ChannelHandler;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelInboundHandlerAdapter;
import io.netty.handler.codec.http.websocketx.PingWebSocketFrame;
import io.netty.handler.codec.http.websocketx.PongWebSocketFrame;
import io.netty.handler.timeout.IdleState;
import io.netty.handler.timeout.IdleStateEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/**
 * 心跳与读空闲超时处理器
 *
 * @author yang.lu
 */
@Component
@ChannelHandler.Sharable
public class HeartbeatHandler extends ChannelInboundHandlerAdapter {

	private static final Logger logger = LoggerFactory.getLogger(HeartbeatHandler.class);

	@Override
	public void channelRead(ChannelHandlerContext ctx, Object msg) throws Exception {
		if (msg instanceof PingWebSocketFrame pingFrame) {
			try {
				logger.debug("Received ping from {}", ctx.channel().remoteAddress());
				ctx.writeAndFlush(new PongWebSocketFrame(pingFrame.content().retainedDuplicate()));
			} finally {
				pingFrame.release();
			}
			return;
		}
		if (msg instanceof PongWebSocketFrame pongFrame) {
			try {
				logger.debug("Received pong from {}", ctx.channel().remoteAddress());
			} finally {
				pongFrame.release();
			}
			return;
		}
		ctx.fireChannelRead(msg);
	}

	@Override
	public void userEventTriggered(ChannelHandlerContext ctx, Object evt) throws Exception {
		if (evt instanceof IdleStateEvent idleStateEvent) {
			if (idleStateEvent.state() == IdleState.READER_IDLE) {
				logger.debug("读取器空闲超时，关闭通道: {}", ctx.channel().remoteAddress());
				ctx.close();
				return;
			}
		}
		super.userEventTriggered(ctx, evt);
	}
}
