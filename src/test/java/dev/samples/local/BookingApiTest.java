package dev.samples.local;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.beans.factory.annotation.Autowired;
import static org.junit.jupiter.api.Assertions.*;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@AutoConfigureMockMvc
@SpringBootTest(properties="spring.datasource.url=jdbc:h2:mem:local;DB_CLOSE_DELAY=-1")
class BookingApiTest {
    @Autowired MockMvc api;

    @Test void filtersAndBounds() throws Exception {
        api.perform(get("/api/shops?guest=lin&district=河西&service=摄影&q=远山"))
            .andExpect(jsonPath("$.cards.length()").value(1))
            .andExpect(jsonPath("$.cards[0].shop.id").value(2));
        api.perform(get("/api/shops?guest=lin&offset=4")).andExpect(status().isBadRequest());
    }

    private int send(String path, String who, int hour) throws Exception {
        String json = """
            {"shop":1,"day":"%s","hour":%d,"guest":"%s"}
            """.formatted(BookingApi.today().plusDays(1),hour,who);
        return api.perform(post("/api/bookings"+path).contentType("application/json").content(json))
            .andReturn().getResponse().getStatus();
    }

    @Test void onlyTheOwnerCanReleaseASlot() throws Exception {
        assertEquals(400,send("","lin",23));
        assertEquals(201,send("","lin",14));
        assertEquals(409,send("/cancel","yu",14));
        assertEquals(200,send("/cancel","lin",14));
        assertEquals(201,send("","yu",14));
    }

    @Test void onlyOneGuestWins() throws Exception {
        var pool = java.util.concurrent.Executors.newFixedThreadPool(2);
        var gate = new java.util.concurrent.CyclicBarrier(2);
        try {
            var a = pool.submit(() -> { gate.await(); return send("","lin",10); });
            var b = pool.submit(() -> { gate.await(); return send("","yu",10); });
            assertEquals(java.util.Set.of(201,409),java.util.Set.of(a.get(),b.get()));
        } finally { pool.shutdownNow(); }
    }
}
