package dev.RomaniukVladyslav.lab7;

import android.content.Context;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

@Database(entities = {SensorData.class}, version = 1)
public abstract class AppDatabase extends RoomDatabase {
    public abstract SensorDao sensorDao();

    private static AppDatabase instance;

    public static synchronized AppDatabase getInstance(Context context) {
        if (instance == null) {
            instance = Room.databaseBuilder(context.getApplicationContext(),
                    AppDatabase.class, "smart_hospital_db").build();
        }
        return instance;
    }
}