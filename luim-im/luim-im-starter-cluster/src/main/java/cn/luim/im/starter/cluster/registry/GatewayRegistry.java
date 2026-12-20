package cn.luim.im.starter.cluster.registry;

import java.util.List;
import java.util.function.Consumer;

/**
 * 网关注册中心相关接口
 *
 * @author yang.lu
 */
public interface GatewayRegistry extends AutoCloseable {

	/**
	 * 获取注册中心类型
	 */
	String type();

	/**
	 * 注册临时实例节点
	 *
	 * @param node 网关节点
	 */
	void register(GatewayNode node);

	/**
	 * 摘除节点
	 *
	 * @param node 网关节点
	 */
	void deregister(GatewayNode node);

	/**
	 * 查询所有健康节点
	 *
	 * @return 健康网关节点列表
	 */
	List<GatewayNode> fetchNodes();

	/**
	 * 订阅节点变更
	 *
	 * @param listener 节点变更回调
	 * @return 用于取消订阅的资源对象
	 */
	AutoCloseable subscribe(Consumer<List<GatewayNode>> listener);

	@Override
	void close();
}
