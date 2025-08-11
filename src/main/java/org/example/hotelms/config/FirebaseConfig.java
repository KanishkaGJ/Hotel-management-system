package org.example.hotelms.config;

import com.google.auth.oauth2.GoogleCredentials;
import com.google.cloud.firestore.Firestore;
import com.google.firebase.FirebaseApp;
import com.google.firebase.FirebaseOptions;
import com.google.firebase.cloud.FirestoreClient;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;

@Configuration
public class FirebaseConfig {

    @Bean
    public Firestore firestore() throws IOException {
        // Avoid re-initializing if already set up
        if (FirebaseApp.getApps().isEmpty()) {
            FirebaseOptions options;

            // 1️⃣ Try environment variable first (for prod)
            String credentialsPath = System.getenv("GOOGLE_APPLICATION_CREDENTIALS");
            if (credentialsPath != null && !credentialsPath.isBlank()) {
                try (FileInputStream serviceAccount = new FileInputStream(credentialsPath)) {
                    options = FirebaseOptions.builder()
                            .setCredentials(GoogleCredentials.fromStream(serviceAccount))
                            .build();
                }
            }
            // 2️⃣ Fallback to local resource (for dev)
            else {
                try (InputStream serviceAccount = new ClassPathResource("firebase-service-account.json").getInputStream()) {
                    options = FirebaseOptions.builder()
                            .setCredentials(GoogleCredentials.fromStream(serviceAccount))
                            .build();
                }
            }

            FirebaseApp.initializeApp(options);
        }

        return FirestoreClient.getFirestore();
    }
}
