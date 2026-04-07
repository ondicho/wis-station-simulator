CREATE TABLE IF NOT EXISTS weather_readings (
                                                id            INTEGER PRIMARY KEY AUTOINCREMENT,
                                                station_id    TEXT    NOT NULL,
                                                gps_location  TEXT    NOT NULL,
                                                temperature_c REAL    NOT NULL,
                                                wind_speed_kmh REAL   NOT NULL,
                                                pressure_hpa  REAL    NOT NULL,
                                                battery_level REAL    NOT NULL,
                                                captured_at   TEXT    NOT NULL
);

CREATE TABLE IF NOT EXISTS outbox_records (
                                              id           INTEGER PRIMARY KEY AUTOINCREMENT,
                                              station_id   TEXT    NOT NULL,
                                              payload      TEXT    NOT NULL,
                                              sync_status  TEXT    NOT NULL DEFAULT 'PENDING',
                                              created_at   TEXT    NOT NULL,
                                              synced_at    TEXT,
                                              retry_count  INTEGER NOT NULL DEFAULT 0
);

CREATE INDEX IF NOT EXISTS idx_outbox_sync_status ON outbox_records (sync_status);
