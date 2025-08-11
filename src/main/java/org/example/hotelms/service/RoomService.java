package org.example.hotelms.service;

import com.google.api.core.ApiFuture;
import com.google.cloud.firestore.*;
import org.example.hotelms.models.Room;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.ExecutionException;

@Service
public class RoomService {
    private static final String COLLECTION = "rooms";
    private final Firestore db;

    public RoomService(Firestore db) { this.db = db; }

    public List<Room> findAll() {
        try {
            ApiFuture<QuerySnapshot> fut = db.collection(COLLECTION).get();
            List<QueryDocumentSnapshot> docs = fut.get().getDocuments();
            List<Room> list = new ArrayList<>();
            for (QueryDocumentSnapshot d : docs) list.add(fromDoc(d));
            return list;
        } catch (InterruptedException | ExecutionException e) {
            throw new RuntimeException(e);
        }
    }

    public Optional<Room> findById(String id) {
        try {
            DocumentSnapshot snap = db.collection(COLLECTION).document(id).get().get();
            return snap.exists() ? Optional.of(fromDoc(snap)) : Optional.empty();
        } catch (InterruptedException | ExecutionException e) {
            throw new RuntimeException(e);
        }
    }

    public void save(Room r) {
        if (r.getId() == null || r.getId().isBlank()) {
            throw new IllegalArgumentException("Room id (number) is required");
        }
        Map<String, Object> data = new HashMap<>();
        data.put("id", r.getId());
        data.put("typeId", r.getTypeId());
        data.put("capacity", r.getCapacity());
        data.put("baseRate", r.getBaseRate());
        data.put("active", r.getActive() != null ? r.getActive() : Boolean.TRUE);
        try {
            db.collection(COLLECTION).document(r.getId()).set(data).get();
        } catch (InterruptedException | ExecutionException e) {
            throw new RuntimeException(e);
        }
    }

    public void delete(String id) {
        try {
            db.collection(COLLECTION).document(id).delete().get();
        } catch (InterruptedException | ExecutionException e) {
            throw new RuntimeException(e);
        }
    }

    private Room fromDoc(DocumentSnapshot d) {
        Room r = new Room();
        r.setId(d.getString("id"));
        r.setTypeId(d.getString("typeId"));
        Long capacity = d.getLong("capacity");
        r.setCapacity(capacity == null ? null : capacity.intValue());
        r.setBaseRate(d.getDouble("baseRate"));
        Boolean active = d.getBoolean("active");
        r.setActive(active != null ? active : Boolean.TRUE);
        return r;
    }
}
