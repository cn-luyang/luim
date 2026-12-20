package cn.luim.im.server.connector.server;

import cn.luim.im.server.connector.config.ConnectorProperties;
import cn.luim.im.server.connector.transport.ConnectorChannelInitializer;
import io.netty.bootstrap.ServerBootstrap;
import io.netty.channel.Channel;
import io.netty.channel.ChannelOption;
import io.netty.channel.EventLoopGroup;
import io.netty.channel.MultiThreadIoEventLoopGroup;
import io.netty.channel.nio.NioIoHandler;
import io.netty.channel.socket.nio.NioServerSocketChannel;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.SmartLifecycle;
import org.springframework.stereotype.Component;

import java.net.InetSocketAddress;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Netty 4.2 长连接服务端
 *
 * @author yang.lu
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class ConnectorServer implements SmartLifecycle {

	private final ConnectorProperties properties;
	private final ConnectorChannelInitializer channelInitializer;

	private final AtomicBoolean running = new AtomicBoolean(false);

	private EventLoopGroup bossGroup;
	private EventLoopGroup workerGroup;
	private Channel serverChannel;

	@Override
	public void start() {
		if (!running.compareAndSet(false, true)) {
			return;
		}
		bossGroup = new MultiThreadIoEventLoopGroup(properties.getBossThreads(), NioIoHandler.newFactory());
		workerGroup = new MultiThreadIoEventLoopGroup(properties.getWorkerThreads(), NioIoHandler.newFactory());
		try {
			ServerBootstrap bootstrap = new ServerBootstrap()
				.group(bossGroup, workerGroup)
				.channel(NioServerSocketChannel.class)
				.option(ChannelOption.SO_BACKLOG, properties.getBacklog())
				.option(ChannelOption.SO_REUSEADDR, true)
				.childOption(ChannelOption.TCP_NODELAY, true)
				.childOption(ChannelOption.SO_KEEPALIVE, true)
				.childHandler(channelInitializer);

			serverChannel = bootstrap.bind(properties.getHost(), properties.getPort()).sync().channel();
			log.info("IM Connector Netty server started on {}:{} (ws path: {})",
				properties.getHost(), getBoundPort(), properties.getWebsocketPath());
		} catch (InterruptedException e) {
			Thread.currentThread().interrupt();
			stop();
			throw new IllegalStateException("Interrupted while starting Netty connector server", e);
		} catch (Exception e) {
			stop();
			throw new IllegalStateException("Failed to start Netty connector server", e);
		}
	}

	@Override
	public void stop() {
		if (!running.compareAndSet(true, false)) {
			return;
		}
		log.info("Stopping IM Connector Netty server...");
		if (serverChannel != null) {
			serverChannel.close().syncUninterruptibly();
			serverChannel = null;
		}
		long quietMs = properties.getShutdownQuietPeriod().toMillis();
		long timeoutMs = properties.getShutdownTimeout().toMillis();
		if (bossGroup != null) {
			bossGroup.shutdownGracefully(quietMs, timeoutMs, TimeUnit.MILLISECONDS).syncUninterruptibly();
			bossGroup = null;
		}
		if (workerGroup != null) {
			workerGroup.shutdownGracefully(quietMs, timeoutMs, TimeUnit.MILLISECONDS).syncUninterruptibly();
			workerGroup = null;
		}
		log.info("IM Connector Netty server stopped.");
	}

	@Override
	public boolean isRunning() {
		return running.get();
	}

	public int getBoundPort() {
		if (serverChannel != null && serverChannel.localAddress() instanceof InetSocketAddress address) {
			return address.getPort();
		}
		return properties.getPort();
	}
}
