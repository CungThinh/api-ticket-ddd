package cungthinh.controller.http;

import io.github.resilience4j.ratelimiter.annotation.RateLimiter;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/hello")
public class HiController {
    @RequestMapping("/hi")
    @RateLimiter(name="default", fallbackMethod = "hiFallback")
    public String hi() {
        return "Hello, World!";
    }

    public String hiFallback(Throwable throwable) {
        return "Too many request";
    }
}
