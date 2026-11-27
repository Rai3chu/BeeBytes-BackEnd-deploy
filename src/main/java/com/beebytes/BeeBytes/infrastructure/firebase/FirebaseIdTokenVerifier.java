package com.beebytes.BeeBytes.infrastructure.firebase;

import com.google.auth.oauth2.GoogleCredentials;
import com.google.firebase.FirebaseApp;
import com.google.firebase.FirebaseOptions;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseAuthException;
import com.google.firebase.auth.FirebaseToken;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

@Service
public class FirebaseIdTokenVerifier {

    private static final String APP_NAME = "beebytes-google-login";

    private final String projectId;
    private volatile FirebaseAuth firebaseAuth;

    public FirebaseIdTokenVerifier(@Value("${firebase.project-id:beebytes-4b093}") String projectId) {
        this.projectId = projectId;
    }

    public FirebaseToken verify(String idToken) throws IOException, FirebaseAuthException {
        return getFirebaseAuth().verifyIdToken(idToken);
    }

    private FirebaseAuth getFirebaseAuth() throws IOException {
        FirebaseAuth auth = firebaseAuth;
        if (auth != null) {
            return auth;
        }

        synchronized (this) {
            if (firebaseAuth == null) {
                FirebaseApp app = FirebaseApp.getApps().stream()
                        .filter(existingApp -> APP_NAME.equals(existingApp.getName()))
                        .findFirst()
                        .orElseGet(this::initializeFirebaseApp);
                firebaseAuth = FirebaseAuth.getInstance(app);
            }
            return firebaseAuth;
        }
    }

    private FirebaseApp initializeFirebaseApp() {
        String json = System.getenv("FIREBASE_CREDENTIALS_JSON");
        if (json == null || json.isBlank()) {
            throw new FirebaseCredentialsUnavailableException(
                    new IOException("Variável FIREBASE_CREDENTIALS_JSON não definida"));
        }

        try (InputStream serviceAccount =
                     new ByteArrayInputStream(json.getBytes(StandardCharsets.UTF_8))) {
            return FirebaseApp.initializeApp(
                    FirebaseOptions.builder()
                            .setCredentials(GoogleCredentials.fromStream(serviceAccount))
                            .setProjectId(projectId)
                            .build(),
                    APP_NAME
            );
        } catch (IOException exception) {
            throw new FirebaseCredentialsUnavailableException(exception);
        }
    }

    public static class FirebaseCredentialsUnavailableException extends RuntimeException {
        public FirebaseCredentialsUnavailableException(IOException cause) {
            super(cause);
        }
    }
}
