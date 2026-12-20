package cn.luim.im.server.connector.handler;

import io.netty.channel.ChannelHandler;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.SimpleChannelInboundHandler;
import io.netty.handler.codec.http.websocketx.TextWebSocketFrame;
import io.netty.handler.codec.http.websocketx.WebSocketFrame;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * 最小 WebSocket 帧处理器（后续替换为协议编解码与指令分发）
 *
 * @author yang.lu
 */
@Slf4j
@Component
@ChannelHandler.Sharable
public class ConnectorServerHandler extends SimpleChannelInboundHandler<WebSocketFrame> {

	@Override
	public void channelActive(ChannelHandlerContext ctx) throws Exception {
		log.debug("Channel connected: {}", ctx.channel().remoteAddress());
		super.channelActive(ctx);
	}

	@Override
	public void channelInactive(ChannelHandlerContext ctx) throws Exception {
		log.debug("Channel disconnected: {}", ctx.channel().remoteAddress());
		super.channelInactive(ctx);
	}

	@Override
	protected void channelRead0(ChannelHandlerContext ctx, WebSocketFrame frame) {
		if (frame instanceof TextWebSocketFrame textFrame) {
			String text = textFrame.text();
			log.debug("Received text frame from {}: {}", ctx.channel().remoteAddress(), text);
			ctx.writeAndFlush(new TextWebSocketFrame(text));
			return;
		}
		log.debug("Ignored unsupported frame type: {}", frame.getClass().getSimpleName());
	}

	@Override
	public void exceptionCaught(ChannelHandlerContext ctx, Throwable cause) {
		log.warn("Channel exception on {}: {}", ctx.channel().remoteAddress(), cause.getMessage());
		ctx.close();
	}
}
