package cn.luim.infra.server.id.repository;

import cn.luim.framework.starter.redisson.helper.RedissonHelper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

/**
 * @author yang.lu
 */
@Repository
@RequiredArgsConstructor
public class SnowflakeRepository {

	private final RedissonHelper redissonHelper;
}
