package cn.luim.im.starter.cluster.registry.nacos;

import cn.luim.im.starter.cluster.registry.GatewayNode;
import cn.luim.im.starter.cluster.registry.GatewayRegistry;
import com.alibaba.nacos.api.exception.NacosException;
import com.alibaba.nacos.api.naming.NamingService;
import com.alibaba.nacos.api.naming.listener.EventListener;
import com.alibaba.nacos.api.naming.listener.NamingEvent;
import com.alibaba.nacos.api.naming.pojo.Instance;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Consumer;
import java.util.stream.Collectors;

/**
 * Nacos 网关注册中心
 *
 * @author yang.lu
 */
public class NacosGatewayRegistry implements GatewayRegistry {

	private final static Logger logger = LoggerFactory.getLogger(NacosGatewayRegistry.class);

	/** Nacos 扩展属性键：节点唯一标识 */
	private static final String META_NODE_ID = "nodeId";
	/** Nacos 扩展属性键：启动标识 */
	private static final String META_EPOCH = "epoch";

	/** Nacos 服务发现客户端 */
	private final NamingService namingService;
	/** 服务名 */
	private final String serviceName;
	/** 分组名 */
	private final String groupName;
	/** 注册到 Nacos 时使用的集群名（为空表示不指定） */
	private final String clusterName;
	/** 查询与订阅使用的集群过滤列表 */
	private final List<String> clusterFilter;

	public NacosGatewayRegistry(NamingService namingService, String serviceName, String groupName, String clusterName, List<String> clusterFilter) {
		this.namingService = namingService;
		this.serviceName = serviceName;
		this.groupName = groupName;
		this.clusterName = clusterName;
		this.clusterFilter = clusterFilter;
	}

	@Override
	public String type() {
		return "nacos";
	}

	@Override
	public void register(GatewayNode node) {
		// 构建 nacos 实例
		Instance instance = buildInstance(node);
		Map<String, String> metadata = new HashMap<>(node.metadata());
		metadata.put(META_NODE_ID, node.nodeId());
		metadata.put(META_EPOCH, node.epoch());
		instance.setMetadata(metadata);

		try {
			namingService.registerInstance(serviceName, groupName, instance);
			logger.info("注册网关节点成功: nodeId={}, addr={}, epoch={}", node.nodeId(), node.address(), node.epoch());
		} catch (NacosException e) {
			throw new IllegalStateException("注册网关节点失败: " + node.nodeId(), e);
		}
	}

	@Override
	public void deregister(GatewayNode node) {
		// 构建 nacos 实例
		Instance instance = buildInstance(node);
		try {
			namingService.deregisterInstance(serviceName, groupName, instance);
			logger.info("摘除网关节点成功: nodeId={}, addr={}", node.nodeId(), node.address());
		} catch (NacosException e) {
			logger.error("摘除网关节点失败: nodeId={}, err={}", node.nodeId(), e.getMessage());
		}
	}

	@Override
	public List<GatewayNode> fetchNodes() {
		try {
			List<Instance> instances = namingService.selectInstances(serviceName, groupName, clusterFilter, true);
			return toGatewayNodes(instances);
		} catch (NacosException e) {
			throw new IllegalStateException("查询网关节点失败: " + serviceName, e);
		}
	}

	@Override
	public AutoCloseable subscribe(Consumer<List<GatewayNode>> listener) {

		EventListener nacosListener = event -> {
			if (!(event instanceof NamingEvent namingEvent)) {
				return;
			}

			listener.accept(toGatewayNodes(namingEvent.getInstances()));
		};

		try {
			namingService.subscribe(serviceName, groupName, clusterFilter, nacosListener);
		} catch (NacosException e) {
			throw new IllegalStateException("订阅网关节点失败: " + serviceName, e);
		}

		return () -> {
			try {
				namingService.unsubscribe(serviceName, groupName, clusterFilter, nacosListener);
			} catch (NacosException e) {
				logger.warn("取消订阅网关节点失败: service={}, err={}", serviceName, e.getMessage());
			}
		};
	}

	@Override
	public void close() {
		try {
			namingService.shutDown();
		} catch (NacosException e) {
			logger.warn("关闭 Nacos 客户端失败: {}", e.getMessage());
		}
	}

	/**
	 * 构建 Nacos 实例
	 */
	private Instance buildInstance(GatewayNode node) {
		Instance instance = new Instance();
		instance.setIp(node.host());
		instance.setPort(node.port());
		// 临时实例：网关异常宕机后由 Nacos 心跳超时自动摘除
		instance.setEphemeral(true);
		instance.setHealthy(true);
		instance.setEnabled(true);
		if (null != clusterName) {
			instance.setClusterName(clusterName);
		}
		return instance;
	}

	/**
	 * 批量转换 Nacos 实例
	 */
	private List<GatewayNode> toGatewayNodes(List<Instance> instances) {
		if (instances == null || instances.isEmpty()) {
			return List.of();
		}

		return instances.stream()
			.map(this::toGatewayNode)
			.filter(Objects::nonNull)
			.collect(Collectors.toList());
	}

	/**
	 * Nacos 实例信息转网关节点信息
	 */
	private GatewayNode toGatewayNode(Instance inst) {

		Map<String, String> rawMeta = null != inst.getMetadata() ? inst.getMetadata() : Map.of();

		// 优先取注册时写入的 nodeId，未传时用 ip:port 兜底
		String nodeId = rawMeta.getOrDefault(META_NODE_ID, inst.getIp() + ":" + inst.getPort());
		String epoch = rawMeta.getOrDefault(META_EPOCH, "0");

		// 移除内置字段，其余作为扩展属性保留
		Map<String, String> extMeta = new HashMap<>(rawMeta);
		extMeta.remove(META_NODE_ID);
		extMeta.remove(META_EPOCH);

		try {
			return new GatewayNode(nodeId, epoch, inst.getIp(), inst.getPort(), extMeta);
		} catch (IllegalArgumentException e) {
			// 单条脏数据只记日志跳过，不影响其他正常节点
			logger.warn("跳过非法网关实例: ip={}, port={}, reason={}", inst.getIp(), inst.getPort(), e.getMessage());
			return null;
		}
	}
}
