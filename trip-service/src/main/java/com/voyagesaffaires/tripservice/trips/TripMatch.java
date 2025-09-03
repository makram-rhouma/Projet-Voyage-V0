package com.voyagesaffaires.tripservice.trips;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "trip_matches", uniqueConstraints = @UniqueConstraint(name = "uq_trip_pair", columnNames = {"trip_id","matched_trip_id"}))
public class TripMatch {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "trip_id", nullable = false)
    private Long tripId;
    @Column(name = "matched_trip_id", nullable = false)
    private Long matchedTripId;
    @Column(nullable = false)
    private double score;
    @Column(name = "created_at", nullable = false)
    private Instant createdAt = Instant.now();
    public Long getId() { return id; }
    public Long getTripId() { return tripId; }
    public void setTripId(Long tripId) { this.tripId = tripId; }
    public Long getMatchedTripId() { return matchedTripId; }
    public void setMatchedTripId(Long matchedTripId) { this.matchedTripId = matchedTripId; }
    public double getScore() { return score; }
    public void setScore(double score) { this.score = score; }
}
