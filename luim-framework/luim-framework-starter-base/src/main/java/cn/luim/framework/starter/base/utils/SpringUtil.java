package cn.luim.framework.starter.base.utils;

import cn.luim.framework.starter.base.exception.UtilException;
import org.apache.commons.lang3.math.NumberUtils;
import org.jspecify.annotations.NonNull;
import org.springframework.beans.BeansException;
import org.springframework.beans.factory.ListableBeanFactory;
import org.springframework.beans.factory.config.BeanFactoryPostProcessor;
import org.springframework.beans.factory.config.ConfigurableListableBeanFactory;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;
import org.springframework.context.ConfigurableApplicationContext;

import java.util.Map;

/**
 * Spring 容器工具类
 *
 * @author yang.lu
 */
public class SpringUtil implements BeanFactoryPostProcessor, ApplicationContextAware {

	private static ConfigurableListableBeanFactory beanFactory;
	private static ApplicationContext applicationContext;

	@Override
	public void postProcessBeanFactory(@NonNull ConfigurableListableBeanFactory beanFactory) throws BeansException {
		SpringUtil.beanFactory = beanFactory;
	}

	@Override
	public void setApplicationContext(@NonNull ApplicationContext applicationContext) throws BeansException {
		SpringUtil.applicationContext = applicationContext;
	}

	/**
	 * 获取可用的 BeanFactory
	 *
	 * @return ListableBeanFactory 实例
	 * @throws UtilException 当 BeanFactory 未初始化时抛出
	 */
	public static ListableBeanFactory getBeanFactory() {
		if (beanFactory != null) {
			return beanFactory;
		}

		if (applicationContext instanceof ListableBeanFactory lbf) {
			return lbf;
		}

		throw new UtilException("No BeanFactory or ApplicationContext injected!");
	}

	/**
	 * 获取 ConfigurableListableBeanFactory
	 *
	 * @return ConfigurableListableBeanFactory 实例
	 * @throws UtilException 当无法获取时抛出
	 */
	public static ConfigurableListableBeanFactory getConfigurableBeanFactory() {
		if (beanFactory != null) {
			return beanFactory;
		}

		if (applicationContext instanceof ConfigurableApplicationContext cac) {
			return cac.getBeanFactory();
		}

		throw new UtilException("No ConfigurableListableBeanFactory available!");
	}

	/**
	 * 按类型获取所有 Bean
	 *
	 * @param type Bean 类型
	 * @param <T>  泛型
	 * @return Bean 名称与实例映射，可能为空但非 null
	 * @throws UtilException 当 BeanFactory 不可用时抛出
	 */
	public static <T> Map<String, T> getBeansOfType(final Class<T> type) {
		return getBeanFactory().getBeansOfType(type);
	}

	/**
	 * 按类型获取单个 Bean
	 *
	 * @param clazz Bean 类型
	 * @param <T>   泛型
	 * @return Bean 实例
	 * @throws UtilException 当 Bean 不存在或 BeanFactory 不可用时抛出
	 */
	public static <T> T getBean(Class<T> clazz) {
		return getBeanFactory().getBean(clazz);
	}

	public static String getProperty(String key) {
		if (null == applicationContext) {
			return null;
		}
		return applicationContext.getEnvironment().getProperty(key);
	}

	public static String getApplicationName() {
		return getProperty("spring.application.name");
	}

	/**
	 * 获取当前的环境配置，无配置返回null
	 *
	 * @return 当前的环境配置
	 */
	public static String[] getActiveProfiles() {
		if (null == applicationContext) {
			return null;
		}
		return applicationContext.getEnvironment().getActiveProfiles();
	}

	/**
	 * 获取当前的环境配置，当有多个环境配置时，只获取第一个
	 *
	 * @return 当前的环境配置
	 */
	public static String getActiveProfile() {
		final String[] activeProfiles = getActiveProfiles();
		return ArrayUtil.isNotEmpty(activeProfiles) ? activeProfiles[0] : null;
	}

	public static String getActiveProfile(String defaultProfile) {
		final String[] activeProfiles = getActiveProfiles();
		if (ArrayUtil.isEmpty(activeProfiles)) {
			return defaultProfile;
		}

		return activeProfiles[0];
	}

	/**
	 * 获取当前服务真实监听端口
	 * <p>
	 * 优先读取 Web 容器已绑定的 local.server.port（适配 server.port=0 随机端口），其次依次兜底 server.port 与 dubbo.protocol.port
	 *
	 * @param defaultPort 未获取到有效正整数端口时的默认值
	 * @return 端口字符串
	 */
	public static String getServerPort(String defaultPort) {
		String[] keys = {"local.server.port", "server.port", "dubbo.protocol.port"};
		for (String key : keys) {
			int port = NumberUtils.toInt(getProperty(key), 0);
			if (port > 0) {
				return Integer.toString(port);
			}
		}
		return defaultPort;
	}
}
