package cn.luim.framework.starter.id.segment;

import cn.luim.framework.starter.base.model.Result;
import cn.luim.framework.starter.base.utils.id.IdUtil;
import cn.luim.framework.starter.id.dubbo.IdGenRpcService;
import cn.luim.framework.starter.id.dubbo.response.GetSegmentResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Optional;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.SynchronousQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;
import java.util.concurrent.locks.ReentrantLock;

/**
 * 号段双缓冲缓存
 *
 * @author yang.lu
 */
public class SegmentBuffer {

	private static final Logger logger = LoggerFactory.getLogger(SegmentBuffer.class);

	/**
	 * 预加载阈值：当前段剩余低于该比例时触发预加载
	 */
	private static final double PRELOAD_THRESHOLD = 0.1D;
	/**
	 * 切换锁：保证 current ↔ standby 切换的串行化
	 */
	private final ReentrantLock switchLock = new ReentrantLock();
	/**
	 * 当前发号号段
	 */
	private final AtomicReference<Segment> current = new AtomicReference<>();
	/**
	 * 备用号段，当前段耗尽或快耗尽时使用
	 */
	private final AtomicReference<Segment> standby = new AtomicReference<>();
	/**
	 * 号段预加载线程池（单线程串行拉取）
	 */
	private static final ExecutorService PRELOAD_EXECUTOR = new ThreadPoolExecutor(
		1, 1, 0L, TimeUnit.MILLISECONDS,
		new SynchronousQueue<>(),
		r -> {
			Thread t = new Thread(r, "idgen-loader");
			t.setDaemon(true); // 线程工厂：守护线程，不阻止 JVM 退出
			return t;
		},
		new ThreadPoolExecutor.DiscardPolicy() // 拒绝策略：丢弃，由双重检查兜底，丢弃安全
	);

	private final IdGenRpcService idGenRpcService;

	public SegmentBuffer(IdGenRpcService idGenRpcService) {
		this.idGenRpcService = idGenRpcService;
	}

	public long nextId() {
		Segment currentSegment = current.get();
		if (null != currentSegment) {
			long id = currentSegment.nextId();
			if (id > 0) {
				loadStandbySegment(currentSegment);
				return id;
			}
		}

		supplement();

		currentSegment = current.get();
		if (currentSegment != null) {
			long id = currentSegment.nextId();
			if (id > 0) {
				return id;
			}
		}

		return IdUtil.getSnowflakeNextId();
	}

	private void supplement() {
		switchLock.lock();
		try {
			Segment currentSegment = current.get();
			if (null != currentSegment) {
				if (currentSegment.remain() > 0) {
					return;
				}
			}

			Segment standbySegment = standby.getAndSet(null);
			if (null == standbySegment) {
				standbySegment = getSegment();
			}

			if (null != standbySegment) {
				current.set(standbySegment);
			}
		} finally {
			switchLock.unlock();
		}
	}


	private void loadStandbySegment(Segment currentSegment) {
		if (null != standby.get()) {
			return;
		}

		// 检查剩余容量是否
		if (currentSegment.remain() > currentSegment.capacity() * PRELOAD_THRESHOLD) {
			return;
		}

		PRELOAD_EXECUTOR.execute(() -> {
			Segment segment = getSegment();
			if (null != segment) {
				standby.compareAndSet(null, segment);
			}
		});
	}

	private Segment getSegment() {
		Result<GetSegmentResponse> result = idGenRpcService.getSegment(null);
		return Optional.ofNullable(result)
			.filter(Result::isSuccess)
			.map(Result::getData)
			.map(resp -> new Segment(resp.getPrefix(), resp.getStart(), resp.getEnd()))
			.orElse(null);
	}
}
