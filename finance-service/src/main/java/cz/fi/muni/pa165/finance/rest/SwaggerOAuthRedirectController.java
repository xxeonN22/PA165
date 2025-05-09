package cz.fi.muni.pa165.finance.rest;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class SwaggerOAuthRedirectController {

    @GetMapping("/login/oauth2/code/muni")
    public String redirect() {
        return "forward:/swagger-ui/oauth2-redirect.html";
    }
}
