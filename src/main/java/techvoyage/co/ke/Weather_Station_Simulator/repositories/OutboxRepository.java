package techvoyage.co.ke.Weather_Station_Simulator.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import techvoyage.co.ke.Weather_Station_Simulator.enums.SyncStatus;
import techvoyage.co.ke.Weather_Station_Simulator.models.OutboxRecord;

import java.util.List;

@Repository
public interface OutboxRepository extends JpaRepository<OutboxRecord, Long> {

    List<OutboxRecord> findBySyncStatusOrderByCreatedAtAsc(SyncStatus syncStatus);
}
