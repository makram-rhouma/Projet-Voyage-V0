package com.voyagesaffaires.metrics;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/metrics")
public class MetricsController {
    private final JdbcTemplate jdbc;
    public MetricsController(JdbcTemplate jdbc) { this.jdbc = jdbc; }

    @GetMapping("/overview")
    public Map<String, Object> overview() {
        Map<String, Object> res = new HashMap<>();
        Integer trips = jdbc.queryForObject("SELECT COUNT(*) FROM trips", Integer.class);
        Integer matches = jdbc.queryForObject("SELECT COUNT(*) FROM trip_matches", Integer.class);
        Integer invitations = jdbc.queryForObject("SELECT COUNT(*) FROM invitations", Integer.class);
        Integer accepted = jdbc.queryForObject("SELECT COUNT(*) FROM invitations WHERE status='ACCEPTED'", Integer.class);
        res.put("kpis", Map.of(
                "trips", trips,
                "matches", matches,
                "invitations", invitations,
                "invitationAcceptanceRate", invitations != 0 ? (double) accepted / invitations : 0.0
        ));
        List<Map<String, Object>> byDestination = jdbc.query("SELECT destination as name, COUNT(*) as value FROM trips GROUP BY destination ORDER BY 2 DESC",
                (rs, i) -> Map.of("name", rs.getString("name"), "value", rs.getInt("value")));
        List<Map<String, Object>> byPurpose = jdbc.query("SELECT purpose as name, COUNT(*) as value FROM trips GROUP BY purpose",
                (rs, i) -> Map.of("name", rs.getString("name"), "value", rs.getInt("value")));
        res.put("byDestination", byDestination);
        res.put("byPurpose", byPurpose);
        return res;
    }
}
