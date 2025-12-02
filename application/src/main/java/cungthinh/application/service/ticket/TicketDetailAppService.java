package cungthinh.application.service.ticket;

import cungthinh.application.model.TicketDetailDTO;
import org.springframework.stereotype.Service;

public interface TicketDetailAppService {
    TicketDetailDTO getTicketDetailById(Long ticketId, Long version);
}
