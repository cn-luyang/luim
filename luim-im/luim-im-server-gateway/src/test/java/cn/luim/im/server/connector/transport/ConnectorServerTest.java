package cn.luim.im.server.connector.transport;

import cn.luim.im.server.connector.config.ConnectorProperties;
import cn.luim.im.server.connector.handler.ConnectorServerHandler;
import cn.luim.im.server.connector.handler.HeartbeatHandler;
import cn.luim.im.server.connector.server.ConnectorServer;
import org.junit.jupiter.api.Test;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.WebSocket;
import java.time.Duration;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionStage;
import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Netty 4.2 最小启动服务测试
 *
 * @author yang.lu
 */
class ConnectorServerTest {

	@Test
	void shouldStartAcceptWebSocketAndStopGracefully() throws Exception {
		ConnectorProperties properties = new ConnectorProperties();
		properties.setHost("127.0.0.1");
		properties.setPort(0);
		properties.setShutdownQuietPeriod(Duration.ZERO);
		properties.setShutdownTimeout(Duration.ofSeconds(2));

		HeartbeatHandler heartbeatHandler = new HeartbeatHandler();
		ConnectorServerHandler handler = new ConnectorServerHandler();
		ConnectorChannelInitializer initializer = new ConnectorChannelInitializer(properties, heartbeatHandler, handler);
		ConnectorServer server = new ConnectorServer(properties, initializer);

		server.start();
		try {
			assertThat(server.isRunning()).isTrue();
			int port = server.getBoundPort();
			assertThat(port).isPositive();

			CompletableFuture<String> received = new CompletableFuture<>();
			try (HttpClient client = HttpClient.newHttpClient()) {
				WebSocket ws = client.newWebSocketBuilder()
					.buildAsync(URI.create("ws://127.0.0.1:" + port + properties.getWebsocketPath()), new WebSocket.Listener() {
						@Override
						public CompletionStage<?> onText(WebSocket webSocket, CharSequence data, boolean last) {
							received.complete(data.toString());
							return CompletableFuture.completedFuture(null);
						}
					})
					.get(5, TimeUnit.SECONDS);

				ws.sendText("ping-netty-4.2", true).get(5, TimeUnit.SECONDS);
				assertThat(received.get(5, TimeUnit.SECONDS)).isEqualTo("ping-netty-4.2");
				ws.sendClose(WebSocket.NORMAL_CLOSURE, "done").get(5, TimeUnit.SECONDS);
			}
		} finally {
			server.stop();
		}
		assertThat(server.isRunning()).isFalse();
	}
}
