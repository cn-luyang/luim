package cn.luim.im.server.gateway.handler;

import cn.luim.im.server.gateway.protocol.CmdType;
import cn.luim.im.server.gateway.protocol.GatewayRequest;
import cn.luim.im.server.gateway.protocol.GatewayResponse;
import io.netty.channel.ChannelHandler;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelInboundHandlerAdapter;
import io.netty.handler.timeout.IdleState;
import io.netty.handler.timeout.IdleStateEvent;
import org.jspecify.annotations.NonNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/**
 * 心跳与空闲检测处理器
 *
 * @author yang.lu
 */
@Component
@ChannelHandler.Sharable
public class HeartbeatHandler extends ChannelInboundHandlerAdapter {

	private static final Logger logger = LoggerFactory.getLogger(HeartbeatHandler.class);

	/** 默认心跳响应（无 requestId 时直接复用，避免高频心跳产生额外对象分配） */
	private static final GatewayResponse DEFAULT_HEARTBEAT_RESPONSE = GatewayResponse.newBuilder()
		.setCmd(CmdType.HEARTBEAT_RESPONSE)
		.build();

	/**
	 * 拦截应用层心跳请求并回复响应，其他指令继续向后传递
	 *
	 * @param ctx 通道上下文
	 * @param msg 入站消息对象
	 */
	@Override
	public void channelRead(@NonNull ChannelHandlerContext ctx, @NonNull Object msg) throws Exception {
		if (msg instanceof GatewayRequest request && request.getCmd() == CmdType.HEARTBEAT_REQUEST) {
			String requestId = request.getRequestId();
			if (requestId.isBlank()) {
				ctx.writeAndFlush(DEFAULT_HEARTBEAT_RESPONSE);
				return;
			}
			GatewayResponse response = GatewayResponse.newBuilder()
				.setCmd(CmdType.HEARTBEAT_RESPONSE)
				.setRequestId(requestId)
				.build();
			ctx.writeAndFlush(response);
			return;
		}
		super.channelRead(ctx, msg);
	}

	/**
	 * 处理管道触发的用户事件（读空闲时主动关闭连接）
	 *
	 * @param ctx 通道上下文
	 * @param evt 事件对象
	 */
	@Override
	public void userEventTriggered(@NonNull ChannelHandlerContext ctx, @NonNull Object evt) throws Exception {
		if (evt instanceof IdleStateEvent idleEvent && idleEvent.state() == IdleState.READER_IDLE) {
			logger.debug("连接读空闲超时，主动关闭, remote:{}", ctx.channel().remoteAddress());
			ctx.close();
			return;
		}
		super.userEventTriggered(ctx, evt);
	}
}
