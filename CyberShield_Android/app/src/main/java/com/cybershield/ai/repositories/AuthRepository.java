package com.cybershield.ai.repositories;

import android.content.Context;

import com.cybershield.ai.models.User;
import com.cybershield.ai.network.ApiCallback;
import com.cybershield.ai.services.FirebaseService;
import com.cybershield.ai.utils.PrefsManager;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.auth.UserProfileChangeRequest;

/**
 * Handles user login and registration using Firebase Auth when configured,
 * or Local Demo Account authentication when google-services.json is absent.
 */
public class AuthRepository {

    private final PrefsManager prefsManager;
    private final FirebaseService firebaseService;

    public AuthRepository(Context context) {
        this.prefsManager = new PrefsManager(context);
        this.firebaseService = new FirebaseService(context);
    }

    public boolean isFirebaseConfigured() {
        return firebaseService.isFirebaseAvailable();
    }

    public void login(String email, String password, ApiCallback<User> callback) {
        FirebaseAuth auth = firebaseService.getAuthOrNull();
        if (auth == null) {
            // Honest Local Demo Mode login
            String displayName = email.contains("@") ? email.substring(0, email.indexOf('@')) : "Guardian";
            User demoUser = new User("local_" + email.hashCode(), displayName, email, true, System.currentTimeMillis());
            prefsManager.saveUserSession(demoUser);
            callback.onSuccess(demoUser);
            return;
        }

        auth.signInWithEmailAndPassword(email, password)
                .addOnSuccessListener(result -> {
                    FirebaseUser fu = result.getUser();
                    String name = (fu != null && fu.getDisplayName() != null && !fu.getDisplayName().isEmpty())
                            ? fu.getDisplayName() : email;
                    User user = new User(fu != null ? fu.getUid() : "fb_user", name, email, false, System.currentTimeMillis());
                    prefsManager.saveUserSession(user);
                    callback.onSuccess(user);
                })
                .addOnFailureListener(e -> callback.onError(e.getMessage() != null ? e.getMessage() : "Login failed"));
    }

    public void register(String fullName, String email, String password, ApiCallback<User> callback) {
        FirebaseAuth auth = firebaseService.getAuthOrNull();
        if (auth == null) {
            User demoUser = new User("local_" + email.hashCode(), fullName, email, true, System.currentTimeMillis());
            prefsManager.saveUserSession(demoUser);
            callback.onSuccess(demoUser);
            return;
        }

        auth.createUserWithEmailAndPassword(email, password)
                .addOnSuccessListener(result -> {
                    FirebaseUser fu = result.getUser();
                    if (fu != null) {
                        fu.updateProfile(new UserProfileChangeRequest.Builder().setDisplayName(fullName).build());
                    }
                    User user = new User(fu != null ? fu.getUid() : "fb_user", fullName, email, false, System.currentTimeMillis());
                    prefsManager.saveUserSession(user);
                    callback.onSuccess(user);
                })
                .addOnFailureListener(e -> callback.onError(e.getMessage() != null ? e.getMessage() : "Registration failed"));
    }

    public void signInAsDemoGuest(ApiCallback<User> callback) {
        User guest = new User("guest_demo", "Demo Guardian", "demo@cybershield.local", true, System.currentTimeMillis());
        prefsManager.saveUserSession(guest);
        callback.onSuccess(guest);
    }

    public void logout() {
        FirebaseAuth auth = firebaseService.getAuthOrNull();
        if (auth != null) {
            auth.signOut();
        }
        prefsManager.logout();
    }
}
