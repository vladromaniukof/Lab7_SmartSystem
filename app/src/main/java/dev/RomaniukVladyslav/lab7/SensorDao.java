package dev.RomaniukVladyslav.lab7;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import java.util.List;

@Dao
public interface SensorDao {
    @Insert
    void insert(SensorData data);

    @Query("SELECT * FROM sensor_data ORDER BY timestamp DESC LIMIT 50")
    LiveData<List<SensorData>> getAllData(); // LiveData дозволяє графіку оновлюватися самому [cite: 139]

    @Query("SELECT * FROM sensor_data WHERE isSynced = 0")
    List<SensorData> getUnsyncedData(); // Для відвантаження в хмару [cite: 143]

    @Query("UPDATE sensor_data SET isSynced = 1 WHERE id = :id")
    void markAsSynced(int id);
}