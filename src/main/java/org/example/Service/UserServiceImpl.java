package org.example.Service;

import org.example.Model.User;

import java.util.Map;

public class UserServiceImpl implements UserService {

    private final Map<Long, User> users;

    public UserServiceImpl(Map<Long, User> users) {
        this.users = users;
    }

    @Override
    public User getUserOrThrow(Long userId) {
        User user = users.get(userId);
        if (user == null) throw new RuntimeException("User not found: " + userId);
        return user;
    }

    @Override
    public void addUser(User user) {
        users.put(user.getId(), user);
    }
}
