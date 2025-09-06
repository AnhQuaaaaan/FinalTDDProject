package org.example.Service;

import org.example.Model.User;

public interface UserService {
    User getUserOrThrow(Long userId);
    void addUser(User user);
}
