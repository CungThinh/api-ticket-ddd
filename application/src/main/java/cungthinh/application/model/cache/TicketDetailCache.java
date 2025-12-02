package cungthinh.application.model.cache;

import cungthinh.domain.model.entity.TicketDetail;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TicketDetailCache {
    private TicketDetail ticketDetail;
    private Long version;
}
