package dev.RomaniukVladyslav.lab7;

import com.google.firebase.firestore.FirebaseFirestore;
import java.util.List;

public class FirebaseSyncHelper {
    private FirebaseFirestore db = FirebaseFirestore.getInstance();
    private SensorDao dao;

    public FirebaseSyncHelper(SensorDao dao) {
        this.dao = dao;
    }

    public void syncData(OnSyncStatusListener listener) {
        new Thread(() -> {
            // Отримуємо несинхронізовані дані з Room (Компонент 4)
            List<SensorData> unsynced = dao.getUnsyncedData();
            if (unsynced.isEmpty()) return;

            for (SensorData data : unsynced) {
                // Відправка у Firestore (Компонент 2)
                db.collection("operating_room_data")
                        .document(String.valueOf(data.timestamp))
                        .set(data)
                        .addOnSuccessListener(aVoid -> {
                            // Помічаємо успіх у локальній БД
                            new Thread(() -> dao.markAsSynced(data.id)).start();
                            listener.onStatusUpdate("Хмара: Синхронізовано");
                        })
                        .addOnFailureListener(e -> listener.onStatusUpdate("Хмара: Помилка"));
            }
        }).start();
    }

    public interface OnSyncStatusListener {
        void onStatusUpdate(String status);
    }
}