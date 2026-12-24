package cn.luim.im.server.gateway.codec;

import cn.luim.im.server.gateway.protocol.GatewayRequest;
import cn.luim.im.server.gateway.protocol.GatewayResponse;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.ByteBufInputStream;
import io.netty.channel.ChannelHandler;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.MessageToMessageCodec;
import io.netty.handler.codec.http.websocketx.BinaryWebSocketFrame;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * WebSocket 二进制帧与 GatewayPacket 编解码器
 *
 * @author yang.lu
 */
@Component
@ChannelHandler.Sharable
public class WebSocketProtobufCodec extends MessageToMessageCodec<BinaryWebSocketFrame, GatewayResponse> {

	private static final Logger logger = LoggerFactory.getLogger(WebSocketProtobufCodec.class);

	/**
	 * 出站编码：将 GatewayPacket 序列化为 WebSocket 二进制帧
	 *
	 * @param ctx 通道上下文
	 * @param response 待发送的网关响应
	 * @param out 编码输出列表
	 */
	@Override
	protected void encode(ChannelHandlerContext ctx, GatewayResponse response, List<Object> out) throws Exception {
		byte[] bytes = response.toByteArray();
		ByteBuf buffer = ctx.alloc().buffer(bytes.length);
		buffer.writeBytes(bytes);
		out.add(new BinaryWebSocketFrame(buffer));
	}

	/**
	 * 入站解码：将 WebSocket 二进制帧反序列化为 GatewayRequest
	 *
	 * @param ctx   通道上下文
	 * @param frame 收到的二进制帧
	 * @param out   解码输出列表
	 */
	@Override
	protected void decode(ChannelHandlerContext ctx, BinaryWebSocketFrame frame, List<Object> out) throws Exception {
		ByteBuf content = frame.content();
		if (!content.isReadable()) {
			logger.debug("忽略空的二进制帧, remote:{}", ctx.channel().remoteAddress());
			return;
		}
		// 通过 ByteBufInputStream 直接反序列化，避免额外拷贝中间 byte[]
		GatewayRequest request = GatewayRequest.parseFrom(new ByteBufInputStream(content));
		out.add(request);
	}
}
