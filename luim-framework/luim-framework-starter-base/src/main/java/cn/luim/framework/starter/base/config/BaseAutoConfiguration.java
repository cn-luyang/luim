package cn.luim.framework.starter.base.config;

import cn.luim.framework.starter.base.utils.SpringUtil;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;

/**
 * 基础模块自动配置
 *
 * @author yang.lu
 */
@AutoConfiguration
public class BaseAutoConfiguration {

	@Bean
	@ConditionalOnMissingBean
	public static SpringUtil springUtil() {
		return new SpringUtil();
	}
}
