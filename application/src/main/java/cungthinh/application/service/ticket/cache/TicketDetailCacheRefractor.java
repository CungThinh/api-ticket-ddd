package cungthinh.application.service.ticket.cache;

import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;
import cungthinh.application.model.cache.TicketDetailCache;
import cungthinh.domain.model.entity.TicketDetail;
import cungthinh.domain.service.TicketDetailDomainService;
import cungthinh.infrastructure.cache.redis.RedisService;
import cungthinh.infrastructure.distributed.RedisDistributedLockService;
import cungthinh.infrastructure.distributed.RedisDistributedLocker;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.concurrent.TimeUnit;

@Slf4j
@Service
public class TicketDetailCacheRefractor {
    @Autowired
    private RedisDistributedLockService redisDistributedLockService;

    @Autowired
    private TicketDetailDomainService ticketDetailDomainService;

    @Autowired
    private RedisService redisService;

    private final static Cache<Long, TicketDetailCache> localCache = CacheBuilder.newBuilder()
            .initialCapacity(10)
            .concurrencyLevel(8)
            .expireAfterWrite(10, TimeUnit.MINUTES)
            .build();

    public TicketDetailCache getTicketDetailCached(Long ticketId, Long version) {
        TicketDetailCache ticketDetailCache = getTicketDetailLocalCache(ticketId);

        if (ticketDetailCache != null) {
            if (version == null) {
                return ticketDetailCache;
            }

            if (version < ticketDetailCache.getVersion()) {
                return ticketDetailCache;
            }

            if (version.equals(ticketDetailCache.getVersion())) {
                return ticketDetailCache;
            }
            return getTicketDetailDistributedCache(ticketId);
        }
        return getTicketDetailDistributedCache(ticketId);
    }

    public TicketDetailCache getTicketDetailDatabase(Long ticketId) {
        RedisDistributedLocker locker = redisDistributedLockService.getDistributedLock(genEventItemKeyLock(ticketId));
        try {
            boolean isLock = locker.tryLock(1, 5, TimeUnit.SECONDS);
            if(!isLock) {
                return null;
            }

            TicketDetailCache ticketDetailCache = (TicketDetailCache) redisService.get(genEventItemKey(ticketId));

            if(ticketDetailCache != null) {
                return ticketDetailCache;
            }

            TicketDetail ticketDetail = ticketDetailDomainService.getTicketDetailById(ticketId);
            ticketDetailCache = TicketDetailCache.builder()
                    .ticketDetail(ticketDetail)
                    .version(System.currentTimeMillis()).build();

            redisService.setObject(genEventItemKey(ticketId), ticketDetailCache);
            return ticketDetailCache;
        }catch (Exception e) {
            throw new RuntimeException(e);
        } finally {
            locker.unlock();
        }
    }

    public TicketDetailCache getTicketDetailDistributedCache(Long ticketId) {
        TicketDetailCache ticketDetailCache = (TicketDetailCache) redisService.get(genEventItemKey(ticketId));
        if (ticketDetailCache != null) {
            log.info("Get ticket detail from distributed cache");
            localCache.put(ticketId, ticketDetailCache);
            return ticketDetailCache;
        }
        ticketDetailCache = getTicketDetailDatabase(ticketId);
        return ticketDetailCache;
    }

    public TicketDetailCache getTicketDetailLocalCache(Long ticketId) {
        try{
            return localCache.getIfPresent(ticketId);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private String genEventItemKey(Long ticketId) {
        return "PRO_TICKET:ITEM:" + ticketId;
    }

    private String genEventItemKeyLock(Long ticketId) {
        return "PRO_TICKET:LOCK:" + ticketId;
    }
}
