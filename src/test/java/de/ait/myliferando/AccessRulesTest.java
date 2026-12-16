package de.ait.myliferando;

import de.ait.myliferando.config.JwtAuthFilter;
import de.ait.myliferando.config.SecurityConfig;
import de.ait.myliferando.service.JwtService;
import de.ait.myliferando.service.interfaces.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;


import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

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
    @MockitoBean
    private ProductService productService;
    @MockitoBean
    private CatalogService catalogService;
    @MockitoBean
    private CheckoutService checkoutService;

    private String tokenFor(String role) {
        return "Bearer " + jwtService.generateToken("someUser", role);
    }

    @Test
    void getCouriers_withoutToken_returns401() throws Exception {
        mockMvc.perform(get("/couriers"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void getOrders_withoutToken_returns401() throws Exception {
        mockMvc.perform(get("/orders"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void postCouriers_withoutToken_returns401() throws Exception {
        mockMvc.perform(post("/couriers")
                        .contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void getCouriers_withGarbageToken_returns401() throws Exception {
        mockMvc.perform(get("/couriers").header("Authorization", "Bearer abc.def.ghi"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void getCouriers_asCouriers_returns403() throws Exception {
        mockMvc.perform(get("/couriers")
                        .header("Authorization", tokenFor("COURIER")))
                .andExpect(status().isForbidden());
    }

    @Test
    void getCouriers_asClient_returns403() throws Exception {
        mockMvc.perform(get("/couriers")
                        .header("Authorization", tokenFor("CLIENT")))
                .andExpect(status().isForbidden());
    }

    @Test
    void deleteCouriers_asClient_returns403() throws Exception {
        mockMvc.perform(delete("/couriers/1")
                        .header("Authorization", tokenFor("CLIENT")))
                .andExpect(status().isForbidden());
    }

    @Test
    void postOrders_asCourier_returns403() throws Exception {
        mockMvc.perform(post("/orders")
                        .header("Authorization", tokenFor("COURIER"))
                        .contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isForbidden());
    }

    @Test
    void pickUpOrder_asClient_returns403() throws Exception {
        mockMvc.perform(patch("/orders/1/pick-up")
                        .header("Authorization", tokenFor("CLIENT")))
                .andExpect(status().isForbidden());
    }

    @Test
    void getCouriers_asDispatcher_isAllowed() throws Exception {
        mockMvc.perform(get("/couriers")
                        .header("Authorization", tokenFor("DISPATCHER")))
                .andExpect(result -> assertThat(result.getResponse()
                        .getStatus()).isNotIn(401, 403));
    }

    @Test
    void getCouriersMe_asCourier_isAllowed() throws Exception {
        mockMvc.perform(get("/couriers/me")
                        .header("Authorization", tokenFor("COURIER")))
                .andExpect(result -> assertThat(result.getResponse()
                        .getStatus()).isNotIn(401, 403));
    }

    @Test
    void getClientsMe_asClient_isAllowed() throws Exception {
        mockMvc.perform(get("/clients/me")
                        .header("Authorization", tokenFor("CLIENT")))
                .andExpect(result -> assertThat(result.getResponse()
                        .getStatus()).isNotIn(401, 403));
    }

    @Test
    void deleteCourier_asDispatcher_isAllowed() throws Exception {
        mockMvc.perform(delete("/couriers/1")
                        .header("Authorization", tokenFor("DISPATCHER")))
                .andExpect(result -> assertThat(result.getResponse()
                        .getStatus()).isNotIn(401, 403));
    }

    @Test
    void login_withoutToken_isNotUnauthorized() throws Exception {
        mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void apiDocs_withoutToken_isNotBlocked() throws Exception {
        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(result -> assertThat(result.getResponse()
                        .getStatus()).isNotIn(401, 403));
    }

    @Test
    void getProducts_withoutToken_returns401() throws Exception {
        mockMvc.perform(get("/products"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void postProducts_asCourier_returns403() throws Exception {
        mockMvc.perform(post("/products")
                        .header("Authorization", tokenFor("COURIER"))
                        .contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isForbidden());
    }

    @Test
    void getProducts_asClient_isAllowed() throws Exception {
        mockMvc.perform(get("/products")
                        .header("Authorization", tokenFor("CLIENT")))
                .andExpect(result -> assertThat(result.getResponse()
                        .getStatus()).isNotIn(401, 403));
    }

    @Test
    void getCatalogPartners_withoutToken_isAllowed() throws Exception {
        mockMvc.perform(get("/catalog/partners"))
                .andExpect(result -> assertThat(result.getResponse()
                        .getStatus()).isNotIn(401, 403));
    }

    @Test
    void getCatalogMenu_withoutToken_isAllowed() throws Exception {
        mockMvc.perform(get("/catalog/partners/1/products"))
                .andExpect(result -> assertThat(result.getResponse()
                        .getStatus()).isNotIn(401, 403));
    }

    @Test
    void getOrders_asCustomer_isAllowed() throws Exception {
        mockMvc.perform(get("/orders")
                        .header("Authorization", tokenFor("CUSTOMER")))
                .andExpect(result -> assertThat(result.getResponse()
                        .getStatus()).isNotIn(401, 403));
    }

    @Test
    void getOrderById_asCustomer_isAllowedBySecurity() throws Exception {
        // Пускает SecurityConfig; свой ли это заказ, проверяет OrderService
        mockMvc.perform(get("/orders/1")
                        .header("Authorization", tokenFor("CUSTOMER")))
                .andExpect(result -> assertThat(result.getResponse()
                        .getStatus()).isNotIn(401, 403));
    }

    @Test
    void getProducts_asCustomer_returns403() throws Exception {
        mockMvc.perform(get("/products")
                        .header("Authorization", tokenFor("CUSTOMER")))
                .andExpect(status().isForbidden());
    }

    @Test
    void getUsersMe_asCustomer_isAllowed() throws Exception {
        mockMvc.perform(get("/users/me")
                        .header("Authorization", tokenFor("CUSTOMER")))
                .andExpect(result -> assertThat(result.getResponse()
                        .getStatus()).isNotIn(401, 403));
    }

    @Test
    void checkout_withoutToken_returns401() throws Exception {
        mockMvc.perform(post("/orders/checkout")
                        .contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void checkout_asClient_returns403() throws Exception {
        mockMvc.perform(post("/orders/checkout")
                        .header("Authorization", tokenFor("CLIENT"))
                        .contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isForbidden());
    }

    @Test
    void checkout_asCustomer_isAllowed() throws Exception {
        mockMvc.perform(post("/orders/checkout")
                        .header("Authorization", tokenFor("CUSTOMER"))
                        .contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(result -> assertThat(result.getResponse()
                        .getStatus()).isNotIn(401, 403));
    }

    @Test
    void cancelOrder_asCustomer_isAllowedBySecurity() throws Exception {
        mockMvc.perform(patch("/orders/1/cancel")
                        .header("Authorization", tokenFor("CUSTOMER")))
                .andExpect(result -> assertThat(result.getResponse()
                        .getStatus()).isNotIn(401, 403));
    }

    @Test
    void catalogDelivery_withoutToken_isAllowed() throws Exception {
        mockMvc.perform(get("/catalog/delivery"))
                .andExpect(result -> assertThat(result.getResponse()
                        .getStatus()).isNotIn(401, 403));
    }

}
