package cn.luim.im.server.gateway.server;

import cn.luim.im.server.gateway.config.GatewayProperties;
import cn.luim.im.server.gateway.pipeline.GatewayChannelInitializer;
import io.netty.bootstrap.ServerBootstrap;
import io.netty.channel.Channel;
import io.netty.channel.ChannelOption;
import io.netty.channel.EventLoopGroup;
import io.netty.channel.IoHandlerFactory;
import io.netty.channel.MultiThreadIoEventLoopGroup;
import io.netty.channel.ServerChannel;
import io.netty.channel.WriteBufferWaterMark;
import io.netty.channel.epoll.Epoll;
import io.netty.channel.epoll.EpollIoHandler;
import io.netty.channel.epoll.EpollServerSocketChannel;
import io.netty.channel.nio.NioIoHandler;
import io.netty.channel.socket.nio.NioServerSocketChannel;
import io.netty.util.concurrent.Future;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.NonNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.SmartLifecycle;
import org.springframework.stereotype.Component;

import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Netty 服务启动
 *
 * @author yang.lu
 */
@Component
@RequiredArgsConstructor
public class NettyServer implements SmartLifecycle {

	private static final Logger logger = LoggerFactory.getLogger(NettyServer.class);

	private final GatewayProperties.Netty properties;
	private final GatewayChannelInitializer gatewayChannelInitializer;

	private EventLoopGroup bossGroup;
	private EventLoopGroup workerGroup;
	private Channel serverChannel;
	private final AtomicBoolean running = new AtomicBoolean(false);

	@Override
	public void start() {
		if (!running.compareAndSet(false, true)) {
			logger.warn("Netty 网关已在运行中，忽略重复启动");
			return;
		}

		// Linux 下优先使用 epoll，其他系统（如本地 macOS）回退到 NIO
		boolean epoll = Epoll.isAvailable();
		IoHandlerFactory ioHandlerFactory = epoll ? EpollIoHandler.newFactory() : NioIoHandler.newFactory();
		Class<? extends ServerChannel> channelClass = epoll ? EpollServerSocketChannel.class : NioServerSocketChannel.class;

		// boss 负责接收连接，worker 负责读写；worker 线程数为 0 时使用 Netty 默认值（CPU 核数 * 2）
		bossGroup = new MultiThreadIoEventLoopGroup(Math.max(1, properties.getBossThreads()), ioHandlerFactory);
		workerGroup = new MultiThreadIoEventLoopGroup(properties.getWorkerThreads(), ioHandlerFactory);

		try {
			ServerBootstrap bootstrap = new ServerBootstrap()
				.group(bossGroup, workerGroup)
				.channel(channelClass)
				// 连接队列长度
				.option(ChannelOption.SO_BACKLOG, 2048)
				// 允许端口复用，重启时快速绑定
				.option(ChannelOption.SO_REUSEADDR, true)
				// 关闭 Nagle 算法，小包立即发送，降低消息延迟
				.childOption(ChannelOption.TCP_NODELAY, true)
				//写缓冲区水位线，控制背压。缓冲区超过 high 时 channel 不可写，降到 low 时恢复可写
				.childOption(ChannelOption.WRITE_BUFFER_WATER_MARK, new WriteBufferWaterMark(32 * 1024, 64 * 1024))
				.childHandler(gatewayChannelInitializer);

			serverChannel = bootstrap.bind(properties.getPort()).sync().channel();
			logger.info("Netty 服务启动成功, port:{}, transport:{}", properties.getPort(), epoll ? "epoll" : "nio");
		} catch (InterruptedException e) {
			Thread.currentThread().interrupt();
			close();
			running.set(false);
			throw new IllegalStateException("Netty 服务启动被中断", e);
		} catch (Exception e) {
			// 端口被占用等情况：释放线程后抛出，让应用启动失败
			close();
			running.set(false);
			throw new IllegalStateException(String.format("Netty 服务启动失败, port:%s", properties.getPort()), e);
		}
	}

	@Override
	public void stop(@NonNull Runnable callback) {
		try {
			stop();
		} finally {
			callback.run();
		}
	}

	@Override
	public void stop() {
		if (!running.compareAndSet(true, false)) {
			return;
		}
		close();
		logger.info("Netty 服务已关闭, port:{}", properties.getPort());
	}

	/**
	 * 释放监听端口与线程组
	 */
	private void close() {
		// 关闭监听端口，不再接收新连接
		if (serverChannel != null) {
			serverChannel.close().syncUninterruptibly();
			serverChannel = null;
		}

		Future<?> bossFuture = bossGroup == null ? null : bossGroup.shutdownGracefully();
		Future<?> workerFuture = workerGroup == null ? null : workerGroup.shutdownGracefully();
		if (bossFuture != null) {
			bossFuture.awaitUninterruptibly();
		}
		if (workerFuture != null) {
			workerFuture.awaitUninterruptibly();
		}
		bossGroup = null;
		workerGroup = null;
	}

	@Override
	public boolean isRunning() {
		return running.get();
	}

	/**
	 * 确保网关先于 Web 容器启动、晚于其停止
	 */
	@Override
	public int getPhase() {
		return Integer.MAX_VALUE - 100;
	}
}
