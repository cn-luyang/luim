package cn.luim.im.starter.cluster.registry;

import java.util.Map;


/**
 * 网关节点
 *
 * @param nodeId   节点唯一标识
 * @param epoch    启动标识（防止节点重启后新旧实例无法区分）
 * @param host     集群内跨节点推送地址
 * @param port     集群内跨节点推送端口
 * @param metadata 扩展属性
 * @author yang.lu
 */
public record GatewayNode(
	String nodeId,
	String epoch,
	String host,
	int port,
	Map<String, String> metadata
) {

	/**
	 * 获取跨节点推送地址（host:port）
	 */
	public String address() {
		return host.contains(":") ? "[" + host + "]:" + port : host + ":" + port;
	}
}
