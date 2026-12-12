package cn.luim.framework.starter.id.segment;

import java.util.concurrent.atomic.AtomicLong;

public class Segment {

	private static final int SEQ_BITS = 47;
	private static final long SEQ_MASK = (1L << SEQ_BITS) - 1L;
	private static final long PREFIX_MASK = 0xFFFFL;

	private final long start;
	private final long end;
	private final int prefix;
	private final AtomicLong cursor;

	public Segment(int prefix, long start, long end) {
		if (start < 0 || start > end) {
			throw new IllegalArgumentException("非法号段: [" + start + ", " + end + "]");
		}

		if (end - start + 1 > (1L << SEQ_BITS)) {
			throw new IllegalArgumentException("号段容量超出 47 位序列位宽上限");
		}

		this.start = start;
		this.end = end;
		this.prefix = prefix;
		this.cursor = new AtomicLong(start);
	}

	public long nextId() {
		long seq = cursor.getAndIncrement();
		if (seq > end) {
			return -1L;
		}
		return ((prefix & PREFIX_MASK) << SEQ_BITS) | (seq & SEQ_MASK);
	}

	public long remain() {
		return Math.max(0L, end - cursor.get() + 1);
	}

	public long capacity() {
		return end - start + 1;
	}
}
