//package cn.luim.framework.starter.id.config;
//
//import lombok.Getter;
//import lombok.Setter;
//import org.springframework.boot.context.properties.ConfigurationProperties;
//
///**
// * 分布式 ID 客户端配置属性
// * <p>
// * 仅开放客户端开关与容错策略，雪花位宽与租约参数由 luim-support-id 服务端统一保管
// *
// * @author yang.lu
// */
//@Getter
//@Setter
//@ConfigurationProperties(prefix = "luim.id")
//public class IdProperties {
//
//	/** 是否启用分布式 ID 模块 */
//	private boolean enabled = true;
//	/** 雪花模式客户端配置 */
//	private Snowflake snowflake = new Snowflake();
//
//	/**
//	 * 雪花模式客户端配置项
//	 *
//	 * @author yang.lu
//	 */
//	@Getter
//	@Setter
//	public static class Snowflake {
//
//		/** 是否启用雪花模式 */
//		private boolean enabled = true;
//		/** 小幅时钟回拨允许等待的最大时长（毫秒） */
//		private long maxBackwardMs = 5L;
//		/** 大幅时钟回拨时是否自动重新申请机器标识 */
//		private boolean reallocateOnBackward = true;
//		/** 租约失活时是否快速失败拒绝发号 */
//		private boolean failFastOnLeaseExpired = true;
//		/** 跨毫秒序列起点随机上界（默认 2 即在 0 与 1 间随机） */
//		private int randomSequenceBound = 2;
//	}
//}
