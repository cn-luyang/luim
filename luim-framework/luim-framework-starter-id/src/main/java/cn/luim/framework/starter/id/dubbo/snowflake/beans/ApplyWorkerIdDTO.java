//package cn.luim.framework.starter.id.dubbo.snowflake.beans;
//
//import cn.luim.framework.starter.base.utils.ObjectUtil;
//import lombok.Getter;
//import lombok.Setter;
//
//import java.io.Serial;
//import java.io.Serializable;
//
///**
// * 申请 workerId 响应
// *
// * @author yang.lu
// */
//@Getter
//@Setter
//public class ApplyWorkerIdDTO implements Serializable {
//
//	@Serial
//	private static final long serialVersionUID = 1L;
//
//	/** 机器ID */
//	private Long workerId;
//	/** 起始时间戳（毫秒） */
//	private Long epoch;
//	/** 时间戳位数 */
//	private Integer timestampBits;
//	/** 机器ID位数 */
//	private Integer workerIdBits;
//	/** 毫秒内序列号占用位数 */
//	private Integer sequenceBits;
//	/** 租约有效期（毫秒） */
//	private Long leaseTtlMs;
//	/** 续期间隔（毫秒） */
//	private Long renewIntervalMs;
//
//	public void validate() {
//		if (ObjectUtil.hasNull(workerId, epoch, timestampBits, workerIdBits, sequenceBits, leaseTtlMs, renewIntervalMs)) {
//			throw new IllegalArgumentException("workerId、epoch、各 bits 字段及租约参数均不能为空");
//		}
//
//		if (leaseTtlMs > 0L && renewIntervalMs > 0L) {
//			throw new IllegalArgumentException("leaseTtlMs 和 renewIntervalMs 必须为正数");
//		}
//
//		if (renewIntervalMs >= leaseTtlMs) {
//			throw new IllegalArgumentException("renewIntervalMs 应小于 leaseTtlMs");
//		}
//	}
//}
