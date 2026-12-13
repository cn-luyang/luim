package cn.luim.framework.starter.base.utils;

import cn.luim.framework.starter.base.exception.UtilException;
import lombok.experimental.UtilityClass;
import org.apache.commons.lang3.Strings;

import java.net.Inet4Address;
import java.net.InetAddress;
import java.net.NetworkInterface;
import java.net.SocketException;
import java.net.UnknownHostException;
import java.util.List;

/**
 * 网络操作工具类
 *
 * @author yang.lu
 */
@UtilityClass
public class NetUtil {

	/** 常见容器、虚拟化与隧道网卡名称前缀（忽略大小写） */
	private static final String[] IGNORED_INTERFACE_PREFIXES = {
		"docker", "br-", "veth", "virbr", "vmnet", "vboxnet", "tun", "tap", "flannel", "cni", "cali", "utun", "lo"
	};

	/** 云厂商与容器编排场景下优先读取的节点 IP 环境变量 */
	private static final String[] PREFERRED_IP_ENV_KEYS = {"POD_IP", "HOST_IP"};

	/**
	 * 获取本机有效 IPv4 地址对象
	 * <p>
	 * 过滤回环地址、链路本地地址（169.254.x.x）及常见虚拟网卡，优先返回内网私网 IPv4
	 *
	 * @return 本机 IP 地址，获取失败则返回 null
	 */
	public static InetAddress getLocalhost() {
		try {
			/*
			 * 筛选真实可用网卡的 IPv4 地址：
			 * 1. 排除未启用、回环、虚拟及 docker0/veth/flannel 等容器虚拟网桥
			 * 2. 排除 127.0.0.1 与 169.254.x.x 等无效链路地址
			 * 3. 示例：K8s Pod 内同时存在 eth0(10.244.1.23) 与 lo(127.0.0.1)，过滤后精准命中 eth0
			 */
			List<InetAddress> addresses = NetworkInterface.networkInterfaces()
				.filter(NetUtil::isCandidateInterface)
				.flatMap(NetworkInterface::inetAddresses)
				.filter(NetUtil::isCandidateIpv4)
				.toList();

			if (!addresses.isEmpty()) {
				// 优先返回内网私网地址，云厂商与 K8s 集群内更稳定
				return addresses.stream()
					.filter(InetAddress::isSiteLocalAddress)
					.findFirst()
					.orElseGet(addresses::getFirst);
			}
		} catch (SocketException ignored) {
			// 网卡枚举异常时转入 JDK 默认机制兜底
		}

		try {
			return InetAddress.getLocalHost();
		} catch (UnknownHostException e) {
			return null;
		}
	}

	/**
	 * 获取本机 IP 地址字符串（如 192.168.1.10）
	 *
	 * @return IP 地址字符串，获取失败则返回 null
	 */
	public static String getLocalhostStr() {
		InetAddress localhost = getLocalhost();
		return localhost != null ? localhost.getHostAddress() : null;
	}

	/**
	 * 获取适用于跨环境部署的实例 IP（优先读取 POD_IP / HOST_IP 环境变量）
	 *
	 * @param defaultIp 无法识别时的兜底 IP
	 * @return 实例 IP 字符串
	 */
	public static String resolveInstanceIp(String defaultIp) {
		for (String envKey : PREFERRED_IP_ENV_KEYS) {
			String envIp = System.getenv(envKey);
			if (StringUtil.isNotBlank(envIp)) {
				return envIp.trim();
			}
		}
		return StringUtil.blankToDefault(getLocalhostStr(), defaultIp);
	}

	/**
	 * 获取指定 IP 对应的物理网卡 MAC 地址
	 *
	 * @param inetAddress 网络目标 IP 对象
	 * @return MAC 地址字节数组（6 字节），未获取到或入参为 null 时返回 null
	 */
	public static byte[] getHardwareAddress(InetAddress inetAddress) {
		if (inetAddress == null) {
			return null;
		}

		try {
			NetworkInterface networkInterface = NetworkInterface.getByInetAddress(inetAddress);
			return networkInterface != null ? networkInterface.getHardwareAddress() : null;
		} catch (SocketException e) {
			throw new UtilException(e);
		}
	}

	/**
	 * 获取本机主网卡的 MAC 地址
	 *
	 * @return 本机 MAC 地址字节数组，获取失败则返回 null
	 */
	public static byte[] getLocalHardwareAddress() {
		return getHardwareAddress(getLocalhost());
	}

	/**
	 * 判断网卡是否为可采集 IP 的候选物理或容器主网卡
	 *
	 * @param ni 网卡对象
	 * @return true 表示为有效候选网卡
	 */
	private static boolean isCandidateInterface(NetworkInterface ni) {
		try {
			if (!ni.isUp() || ni.isLoopback() || ni.isVirtual() || ni.isPointToPoint()) {
				return false;
			}
			return !Strings.CI.startsWithAny(ni.getName(), IGNORED_INTERFACE_PREFIXES);
		} catch (SocketException e) {
			return false;
		}
	}

	/**
	 * 判断地址是否为可用的 IPv4 地址
	 *
	 * @param addr IP 地址对象
	 * @return true 表示为有效 IPv4 地址
	 */
	private static boolean isCandidateIpv4(InetAddress addr) {
		return addr instanceof Inet4Address
			&& !addr.isLoopbackAddress()
			&& !addr.isLinkLocalAddress()
			&& !addr.isAnyLocalAddress()
			&& !addr.isMulticastAddress();
	}
}
