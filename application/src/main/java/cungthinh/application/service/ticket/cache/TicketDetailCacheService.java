package cungthinh.application.service.ticket.cache;

import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;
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
public class TicketDetailCacheService {
    @Autowired
    private RedisDistributedLockService redisDistributedLockService;

    @Autowired
    private TicketDetailDomainService ticketDetailDomainService;

    @Autowired
    private RedisService redisService;

    private final static Cache<Long, TicketDetail> localCache = CacheBuilder.newBuilder()
            .initialCapacity(10)
            .concurrencyLevel(8)
            .expireAfterWrite(10, TimeUnit.MINUTES)
            .build();

    public TicketDetail getTicketDetailCached(Long ticketId) {

        TicketDetail ticketDetail = getTicketDetailLocalCache(ticketId);
        if (ticketDetail != null) {
//            log.info("TicketDetail found in local cache for ticketId: {}", ticketId);
            return ticketDetail;
        }

        ticketDetail = (TicketDetail) redisService.get(genEventItemKey(ticketId));
        if(ticketDetail != null) {
//            log.info("TicketDetail found in redis cache for ticketId: {}", ticketId);
            return ticketDetail;
        }

        RedisDistributedLocker locker = redisDistributedLockService.getDistributedLock(genEventItemKeyLock(ticketId));

        try {
            boolean isLock = locker.tryLock(1, 5, TimeUnit.SECONDS);
            if(!isLock) {
                return null;
            }

            ticketDetail = (TicketDetail) redisService.get(genEventItemKey(ticketId));

            if(ticketDetail != null) {
                return ticketDetail;
            }

            ticketDetail = ticketDetailDomainService.getTicketDetailById(ticketId);
            if(ticketDetail == null) {
                log.info("TicketDetail not found for ticketId: {}", ticketId);
                redisService.setObject(genEventItemKey(ticketId), ticketDetail);
                localCache.put(ticketId, null);
                return ticketDetail;
            }

            redisService.setObject(genEventItemKey(ticketId), ticketDetail);
            localCache.put(ticketId, ticketDetail);
            return ticketDetail;
        }catch (Exception e) {
            throw new RuntimeException(e);
        } finally {
            locker.unlock();
        }
    }

    public TicketDetail getTicketDefaultCacheNormal(Long id) {
        // 1. get ticket item by redis
        TicketDetail ticketDetail = redisService.getObject(genEventItemKey(id), TicketDetail.class);
        // 2. YES -> Hit cache
        if (ticketDetail != null) {
//            log.info("FROM CACHE {}, {}, {}", id, version, ticketDetail);
            return ticketDetail;
        }
        // 3. If NO --> Missing cache

        // 4. Get data from DBS
        ticketDetail = ticketDetailDomainService.getTicketDetailById(id);
//        log.info("FROM DBS {}, {}, {}", id, version, ticketDetail);

        // 5. check ticketitem
        if (ticketDetail != null) { // Nói sau khi code xong: Code nay co van de -> Gia su ticketItem lay ra tu dbs null thi sao, query mãi
            // 6. set cache
            redisService.setObject(genEventItemKey(id), ticketDetail);
        }
        return ticketDetail;
    }

    public TicketDetail getTicketDetailLocalCache(Long ticketId) {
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
