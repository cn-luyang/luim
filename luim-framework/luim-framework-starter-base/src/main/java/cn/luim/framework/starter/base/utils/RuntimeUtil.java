package cn.luim.framework.starter.base.utils;

import lombok.experimental.UtilityClass;
import org.apache.commons.lang3.SystemUtils;

import java.lang.management.ManagementFactory;
import java.net.InetAddress;

/**
 * JVM 运行时信息工具类
 *
 * @author yang.lu
 */
@UtilityClass
public class RuntimeUtil {

	/**
	 * 获取当前 JVM 进程启动时间戳（毫秒）
	 *
	 * @return JVM 启动时间戳（毫秒）
	 */
	public static long getJvmStartTime() {
		return ManagementFactory.getRuntimeMXBean().getStartTime();
	}

	/**
	 * 获取当前 JVM 进程 PID
	 *
	 * @return 当前进程 PID
	 */
	public static long getPid() {
		return ProcessHandle.current().pid();
	}

	/**
	 * 获取当前主机名，优先读取系统环境变量并兜底查询本机网络标识
	 *
	 * @param defaultHost 获取失败时的默认主机名
	 * @return 主机名字符串
	 */
	public static String getHostName(String defaultHost) {
		String hostName = SystemUtils.getHostName();
		if (StringUtil.isNotBlank(hostName)) {
			return hostName;
		}
		try {
			return StringUtil.blankToDefault(InetAddress.getLocalHost().getHostName(), defaultHost);
		} catch (Exception e) {
			return defaultHost;
		}
	}
}
