package com.swimmanager.util;

import com.swimmanager.model.User;
import com.swimmanager.model.Swimmer;
import com.swimmanager.model.Trainer;


public class SessionManager {
    private static SessionManager instance;
    private User currentUser;
    private Swimmer currentSwimmer;
    private Trainer currentTrainer;

    private SessionManager() {
    }

    public static synchronized SessionManager getInstance() {
        if (instance == null) {
            instance = new SessionManager();
        }
        return instance;
    }

    public void login(User user) {
        this.currentUser = user;
    }

    public void setCurrentSwimmer(Swimmer swimmer) {
        this.currentSwimmer = swimmer;
    }

    public void setCurrentTrainer(Trainer trainer) {
        this.currentTrainer = trainer;
    }

    public void logout() {
        this.currentUser = null;
        this.currentSwimmer = null;
        this.currentTrainer = null;
    }

    public User getCurrentUser() {
        return currentUser;
    }

    public Swimmer getCurrentSwimmer() {
        return currentSwimmer;
    }

    public Trainer getCurrentTrainer() {
        return currentTrainer;
    }

    public boolean isLoggedIn() {
        return currentUser != null;
    }

    public boolean isAdmin() {
        return currentUser != null &&
                currentUser.getRole().name().equals("ADMIN");
    }

    public boolean isTrainer() {
        return currentUser != null &&
                currentUser.getRole().name().equals("TRAINER");
    }

    public boolean isSwimmer() {
        return currentUser != null &&
                currentUser.getRole().name().equals("SWIMMER");
    }
}
