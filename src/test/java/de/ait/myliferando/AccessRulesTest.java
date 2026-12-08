package de.ait.myliferando;

import de.ait.myliferando.config.JwtAuthFilter;
import de.ait.myliferando.config.SecurityConfig;
import de.ait.myliferando.service.JwtService;
import de.ait.myliferando.service.interfaces.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest
@Import({SecurityConfig.class, JwtAuthFilter.class, JwtService.class})
public class AccessRulesTest {

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private JwtService jwtService;

    @MockitoBean
    private CourierService courierService;
    @MockitoBean
    private ClientService clientService;
    @MockitoBean
    private OrderService orderService;
    @MockitoBean
    private UserService userService;

    private String tokenFor(String role) {
        return "Bearer " + jwtService.generateToken("someUser", role);
    }


}
