//package cn.luim.framework.starter.id.config;
//
//import cn.luim.framework.starter.id.core.DefaultIdGenerator;
//import cn.luim.framework.starter.id.core.IdGenerator;
//import cn.luim.framework.starter.id.core.IdHelper;
//import cn.luim.framework.starter.id.dubbo.snowflake.SnowflakeRpcService;
//import cn.luim.framework.starter.id.snowflake.SnowflakeIdGenerator;
//import cn.luim.framework.starter.id.snowflake.SnowflakeWorkerManager;
//import org.apache.dubbo.config.annotation.DubboReference;
//import org.springframework.beans.factory.ObjectProvider;
//import org.springframework.beans.factory.annotation.Value;
//import org.springframework.boot.autoconfigure.AutoConfiguration;
//import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
//import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
//import org.springframework.boot.context.properties.EnableConfigurationProperties;
//import org.springframework.context.annotation.Bean;
//import org.springframework.context.annotation.Configuration;
//
///**
// * 分布式 ID 自动配置类
// *
// * @author yang.lu
// */
//@AutoConfiguration
//@EnableConfigurationProperties(IdProperties.class)
//@ConditionalOnProperty(prefix = "luim.id", name = "enabled", havingValue = "true", matchIfMissing = true)
//public class IdAutoConfiguration {
//
//	/**
//	 * Dubbo 消费者代理装配，仅在容器内不存在本地 {@link SnowflakeRpcService} 时生效
//	 * <p>
//	 * 业务服务自动走 Dubbo 远程调用；发号服务端因已存在本地实现 Bean 会自动跳过，避免自调死锁
//	 *
//	 * @author yang.lu
//	 */
//	@Configuration(proxyBeanMethods = false)
//	@ConditionalOnMissingBean(SnowflakeRpcService.class)
//	@ConditionalOnProperty(prefix = "luim.id.snowflake", name = "enabled", havingValue = "true", matchIfMissing = true)
//	static class SnowflakeRpcConsumerConfiguration {
//
//		@DubboReference(check = true, retries = 0)
//		private SnowflakeRpcService snowflakeRpcService;
//
//		/**
//		 * 暴露雪花远程服务代理 Bean
//		 *
//		 * @return Dubbo 远程代理对象
//		 */
//		@Bean
//		public SnowflakeRpcService snowflakeRpcService() {
//			return snowflakeRpcService;
//		}
//	}
//
//	/**
//	 * 注册雪花机器标识租约管理器，并在容器停机时自动优雅释放
//	 *
//	 * @param snowflakeRpcService 雪花远程服务（业务端为 Dubbo 代理，服务端为本地实现）
//	 * @param applicationName     当前业务应用名称
//	 * @return 机器标识租约管理器
//	 */
//	@Bean(destroyMethod = "release")
//	@ConditionalOnMissingBean
//	@ConditionalOnProperty(prefix = "luim.id.snowflake", name = "enabled", havingValue = "true", matchIfMissing = true)
//	public SnowflakeWorkerManager snowflakeWorkerManager(
//		SnowflakeRpcService snowflakeRpcService,
//		@Value("${spring.application.name:}") String applicationName
//	) {
//		return new SnowflakeWorkerManager(snowflakeRpcService, applicationName);
//	}
//
//	/**
//	 * 注册雪花算法发号器
//	 *
//	 * @param workerManager 机器标识租约管理器
//	 * @param properties    客户端配置属性
//	 * @return 雪花算法发号器实例
//	 */
//	@Bean
//	@ConditionalOnMissingBean
//	@ConditionalOnProperty(prefix = "luim.id.snowflake", name = "enabled", havingValue = "true", matchIfMissing = true)
//	public SnowflakeIdGenerator snowflakeIdGenerator(
//		SnowflakeWorkerManager workerManager,
//		IdProperties properties
//	) {
//		IdProperties.Snowflake config = properties.getSnowflake();
//		return new SnowflakeIdGenerator(
//			workerManager,
//			config.getMaxBackwardMs(),
//			config.isReallocateOnBackward(),
//			config.isFailFastOnLeaseExpired(),
//			config.getRandomSequenceBound()
//		);
//	}
//
//	/**
//	 * 注册统一分布式 ID 门面并绑定静态访问工具
//	 *
//	 * @param snowflakeProvider 雪花算法发号器提供者
//	 * @return 分布式 ID 门面实例
//	 */
//	@Bean
//	@ConditionalOnMissingBean
//	public IdGenerator idGenerator(ObjectProvider<SnowflakeIdGenerator> snowflakeProvider) {
//		IdGenerator generator = new DefaultIdGenerator(snowflakeProvider.getIfAvailable());
//		IdHelper.setIdGenerator(generator);
//		return generator;
//	}
//}
