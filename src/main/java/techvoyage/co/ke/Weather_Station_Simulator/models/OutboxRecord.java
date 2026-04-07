package techvoyage.co.ke.Weather_Station_Simulator.models;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import techvoyage.co.ke.Weather_Station_Simulator.enums.SyncStatus;

@Entity
@Table(name = "outbox_records")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OutboxRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "station_id", nullable = false)
    private String stationId;

    @Column(name = "payload", nullable = false, columnDefinition = "TEXT")
    private String payload;

    @Enumerated(EnumType.STRING)
    @Column(name = "sync_status", nullable = false)
    private SyncStatus syncStatus;

    @Column(name = "created_at", nullable = false)
    private String createdAt;        // ISO string: "2026-04-05T00:12:53"

    @Column(name = "synced_at")
    private String syncedAt;

    @Builder.Default
    @Column(name = "retry_count")
    private int retryCount = 0;
}