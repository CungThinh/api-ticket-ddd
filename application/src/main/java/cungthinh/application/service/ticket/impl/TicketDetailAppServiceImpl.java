package cungthinh.application.service.ticket.impl;

import cungthinh.application.mapper.TicketDetailMapper;
import cungthinh.application.model.TicketDetailDTO;
import cungthinh.application.model.cache.TicketDetailCache;
import cungthinh.application.service.ticket.TicketDetailAppService;
import cungthinh.application.service.ticket.cache.TicketDetailCacheRefractor;
import cungthinh.application.service.ticket.cache.TicketDetailCacheService;
import cungthinh.domain.model.entity.TicketDetail;
import cungthinh.domain.repository.TicketDetailRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class TicketDetailAppServiceImpl implements TicketDetailAppService {
    @Autowired
    private TicketDetailMapper ticketDetailMapper;

    @Autowired
    private TicketDetailCacheService ticketDetailCacheService;

    @Autowired
    private TicketDetailCacheRefractor ticketDetailCacheRefractor;

    @Override
    public TicketDetailDTO getTicketDetailById(Long ticketId, Long version) {
        TicketDetailCache ticketDetailCache = ticketDetailCacheRefractor.getTicketDetailCached(ticketId, version);

        log.info("Get ticket detail from cache: {}", ticketDetailCache);
        TicketDetailDTO ticketDetailDTO = ticketDetailMapper.toTicketDetailDTO(ticketDetailCache.getTicketDetail());
        ticketDetailDTO.setVersion(ticketDetailCache.getVersion());
        return ticketDetailDTO;
    }
}
