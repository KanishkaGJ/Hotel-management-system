package org.example.hotelms.controllers;

import com.google.cloud.firestore.Firestore;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.concurrent.ExecutionException;

@RestController
public class TestController {
    private final Firestore db;
    public TestController(Firestore db) {
        this.db = db;
    }

    @GetMapping("/test-firebase")
    public String test() throws ExecutionException, InterruptedException {
        db.collection("testCollection").document("doc1")
                .set(new java.util.HashMap<>() {{ put("hello", "world"); }})
                .get();
        return "Wrote test document to Firestore!";
    }
}
