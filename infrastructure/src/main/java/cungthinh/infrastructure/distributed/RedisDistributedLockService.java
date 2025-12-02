package cungthinh.infrastructure.distributed;

public interface RedisDistributedLockService {
    RedisDistributedLocker getDistributedLock(String lockKey);
}
