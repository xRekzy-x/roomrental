package com.hung.roomrental;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.cache.CacheManager;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
class RoomrentalApplicationTests {

	@Autowired
	private WebApplicationContext wac;

	@Autowired
	private CacheManager cacheManager;

	@Test
	void contextLoads() {
	}

	@Test
	void benchmarkAndSmokeTestEndpoints() throws Exception {
		MockMvc mockMvc = MockMvcBuilders.webAppContextSetup(wac).build();
		cacheManager.getCacheNames().forEach(name -> {
			var c = cacheManager.getCache(name);
			if (c != null) c.clear();
		});

		String[] urls = {
			"/api/ping",
			"/api/rooms",
			"/api/renters",
			"/api/vehicles",
			"/api/utility-bills/board?month=2026-12",
			"/api/utility-bills?month=2026-12&page=0&size=20",
			"/api/payments/room-status?month=2026-12",
			"/api/payments?month=2026-12&page=0&size=20",
			"/api/payments/summary"
		};

		System.out.println("=== BENCHMARK RESULTS AFTER OPTIMIZATION (COLD vs WARM) ===");
		for (String url : urls) {
			long t1 = System.nanoTime();
			mockMvc.perform(get(url)).andExpect(status().isOk());
			long coldMs = (System.nanoTime() - t1) / 1_000_000;

			long t2 = System.nanoTime();
			mockMvc.perform(get(url)).andExpect(status().isOk());
			long warmMs = (System.nanoTime() - t2) / 1_000_000;

			System.out.printf("ENDPOINT %-48s | Cold: %4d ms | Warm: %4d ms%n", url, coldMs, warmMs);
		}

		mockMvc.perform(get("/actuator/health")).andExpect(status().isOk());
	}

}
