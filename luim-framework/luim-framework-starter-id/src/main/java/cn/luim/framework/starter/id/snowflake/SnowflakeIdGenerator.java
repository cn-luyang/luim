package cn.luim.framework.starter.id.snowflake;

/**
 * 雪花 ID 生成器
 *
 * @author yang.lu
 */
public class SnowflakeIdGenerator {

	/**
	 * 序列号位数
	 */
	private static final long SEQUENCE_BITS = 12L;
	/**
	 * workerId 位数
	 */
	private static final long WORKER_ID_BITS = 10L;

	/**
	 * 序列号掩码，最大值 4095
	 */
	private static final long SEQUENCE_MASK = ~(-1L << SEQUENCE_BITS);
	/**
	 * workerId 最大值 1023
	 */
	private static final long WORKER_ID_MAX = ~(-1L << WORKER_ID_BITS);

	/**
	 * workerId 左移位数
	 */
	private static final long WORKER_ID_SHIFT = SEQUENCE_BITS;
	/**
	 * 时间戳左移位数
	 */
	private static final long TIMESTAMP_SHIFT = SEQUENCE_BITS + WORKER_ID_BITS;

	/**
	 * 自定义纪元（2024-01-01 00:00:00 UTC），上线后不可更改
	 */
	private static final long TWEPOCH = 1704067200000L;

	/**
	 * 时钟回拨容忍阈值（毫秒），超过则拒绝发号
	 */
	private static final long MAX_BACKWARD_MS = 5L;

	/**
	 * 当前节点 workerId，范围 [0, 1023]
	 */
	private final long workerId;

	/**
	 * 当前毫秒内的序列号
	 */
	private long sequence = 0L;
	/**
	 * 上一次发号的时间戳（毫秒）
	 */
	private long lastTimestamp = -1L;

	public SnowflakeIdGenerator(long workerId) {
		if (workerId < 0 || workerId > WORKER_ID_MAX) {
			throw new IllegalArgumentException("workerId must be in [0, " + WORKER_ID_MAX + "]");
		}
		this.workerId = workerId;
	}


	/**
	 * 生成下一个雪花 ID。
	 *
	 * @return 64 位雪花 ID
	 * @throws IllegalStateException 时钟回拨超过阈值时抛出
	 */
	public synchronized long nextId() {
		long timestamp = genTime();

		// 时钟回拨处理，小幅回拨自旋等待，大幅回拨抛异常
		if (timestamp < this.lastTimestamp) {
			long offset = lastTimestamp - timestamp;
			if (offset <= MAX_BACKWARD_MS) {
				timestamp = waitUntil(lastTimestamp);
			} else {
				throw new IllegalStateException("Clock moved backwards. Refusing to generate id for " + offset + "ms");
			}
		}

		// 同一毫秒内序列递增，耗尽则等待下一毫秒
		if (timestamp == this.lastTimestamp) {
			sequence = (this.sequence + 1) & SEQUENCE_MASK;
			if (sequence == 0) {
				timestamp = tilNextMillis(lastTimestamp);
			}
		} else {
			sequence = 0L;
		}

		lastTimestamp = timestamp;

		//  组装 64 位 ID：时间戳 | workerId | 序列号
		return ((timestamp - TWEPOCH) << TIMESTAMP_SHIFT)
			| (workerId << WORKER_ID_SHIFT)
			| sequence;
	}

	/**
	 * 自旋等待直到当前时间 >= target，用于小幅时钟回拨。
	 *
	 * @param target 目标时间戳（毫秒）
	 * @return 追上后的时间戳
	 */
	private long waitUntil(long target) {
		long timestamp = genTime();
		while (timestamp < target) {
			Thread.yield();
			timestamp = genTime();
		}
		return timestamp;
	}

	/**
	 * 等待到严格大于 lastTimestamp 的下一毫秒。
	 *
	 * @param lastTimestamp 上次发号时间戳
	 * @return 下一毫秒时间戳
	 */
	private long tilNextMillis(long lastTimestamp) {
		long timestamp = genTime();
		while (timestamp <= lastTimestamp) {
			Thread.yield();
			timestamp = genTime();
		}
		return timestamp;
	}


	private long genTime() {
		return System.currentTimeMillis();
	}
}
