package com.voyagesaffaires.trips;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "trip_matches", uniqueConstraints = @UniqueConstraint(name = "uq_trip_pair", columnNames = {"trip_id", "matched_trip_id"}))
public class TripMatch {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "trip_id", nullable = false)
    private Trip trip;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "matched_trip_id", nullable = false)
    private Trip matchedTrip;

    @Column(nullable = false)
    private double score;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt = Instant.now();

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Trip getTrip() { return trip; }
    public void setTrip(Trip trip) { this.trip = trip; }
    public Trip getMatchedTrip() { return matchedTrip; }
    public void setMatchedTrip(Trip matchedTrip) { this.matchedTrip = matchedTrip; }
    public double getScore() { return score; }
    public void setScore(double score) { this.score = score; }
    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
}
