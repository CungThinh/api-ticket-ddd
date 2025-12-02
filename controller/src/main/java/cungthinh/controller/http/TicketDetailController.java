package cungthinh.controller.http;

import cungthinh.application.service.ticket.TicketDetailAppService;
import cungthinh.controller.model.ApiResponse;
import cungthinh.controller.model.enums.ResultCode;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/ticket")
@Slf4j
public class TicketDetailController {
    @Autowired
    private TicketDetailAppService ticketDetailAppService;

    /**
     * Get ticket detail
     * @param ticketId
     * @return TicketDetailDTO
     */
    @GetMapping("/{ticketId}/detail/{detailId}")
    public ApiResponse<Object> getTicketDetail(
            @PathVariable("ticketId") Long ticketId,
            @PathVariable("detailId") Long detailId,
            @RequestParam(name = "version", required = false) Long version
    ) {
        return ApiResponse.success(
                ticketDetailAppService.getTicketDetailById(detailId, version),
                ResultCode.SUCCESS.getMessage()
        );
    }
}
