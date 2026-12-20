package cn.luim.im.server.connector;

import cn.luim.im.server.connector.config.ConnectorProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

/**
 * IM 长连接网关启动类
 *
 * @author yang.lu
 */
@SpringBootApplication
@EnableConfigurationProperties(ConnectorProperties.class)
public class ConnectorApplication {

	public static void main(String[] args) {
		SpringApplication.run(ConnectorApplication.class, args);
	}
}
