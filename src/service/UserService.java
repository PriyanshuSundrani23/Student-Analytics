package service;

import dao.UserDao;
import model.User;

import java.util.logging.Logger;

public class UserService {

    private static final Logger LOGGER = Logger.getLogger(UserService.class.getName());
    private final UserDao userDao;

    public UserService(UserDao userDao) {
        if (userDao == null) {
            LOGGER.severe("UserDao dependency fatally skipped setup.");
            throw new IllegalArgumentException("UserDao cannot be null");
        }
        this.userDao = userDao;
    }

    public boolean authenticate(String username, String password) {
        if (username == null || username.trim().isEmpty()) {
            LOGGER.warning("Authentication Failed: Username string abstraction missing.");
            return false;
        }
        if (password == null || password.trim().isEmpty()) {
            LOGGER.warning("Authentication Failed: Password abstraction constraint blocked check.");
            return false;
        }

        try {
            User fetchedUser = userDao.getUserByUsername(username.trim());
            
            // Password validation constraints logic binding
            if (fetchedUser != null && fetchedUser.getPassword() != null) {
                if (fetchedUser.getPassword().equals(password)) {
                    LOGGER.info("Successfully validated authentication payload securely mapping session logic.");
                    return true;
                }
            }
            
            LOGGER.info("Authentication mapped returned incorrect mapped string values.");
            return false;
            
        } catch (Exception e) {
            LOGGER.severe("Unexpected authentication processing scope fault logic: " + e.getMessage());
            return false;
        }
    }
}
