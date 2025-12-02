package cungthinh.application.mapper;

import cungthinh.application.model.TicketDetailDTO;
import cungthinh.application.model.cache.TicketDetailCache;
import cungthinh.domain.model.entity.Ticket;
import cungthinh.domain.model.entity.TicketDetail;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface TicketDetailMapper {
    TicketDetailDTO toTicketDetailDTO(TicketDetail ticketDetail);
    TicketDetailDTO toTicketDetailDTO(TicketDetailCache ticketDetailCache);
}
