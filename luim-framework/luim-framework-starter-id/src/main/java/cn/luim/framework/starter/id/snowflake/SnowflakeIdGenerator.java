package cn.luim.framework.starter.id.snowflake;

import cn.luim.framework.starter.id.dubbo.snowflake.response.AllocateWorkerResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.locks.LockSupport;

/**
 * 雪花算法分布式 ID 生成器（线程安全）
 * <p>
 * 64 位结构固定预留 bit 63=0（正数）与 bit 62=0（雪花模式），剩余 62 位由服务端统一下发分配
 *
 * @author yang.lu
 */
public class SnowflakeIdGenerator {

}
