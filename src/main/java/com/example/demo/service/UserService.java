package com.example.demo.service;

import com.example.demo.exceptions.NoFoundException;
import com.example.demo.model.CreateUserRequest;
import com.example.demo.model.User;
import com.example.demo.model.UserDto;
import com.example.demo.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Slf4j
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;

    @Transactional
    public UserDto createUser(CreateUserRequest createUserRequest) {
        User user = new User();
        user.setFirstName(createUserRequest.getFirstName());
        user.setLastName(createUserRequest.getLastName());
        user.setPosition(createUserRequest.getPosition());

        User save = userRepository.save(user);
        return new UserDto(user.getFirstName(), user.getLastName(), user.getPosition());
    }

    @Transactional(readOnly = true)
    public List<UserDto> findAll() {
        return userRepository.findAll().stream()
                .map(user -> new UserDto(user.getFirstName(), user.getLastName(), user.getPosition())).toList();
    }

    @Transactional(readOnly = true)
    public UserDto findByPosition(String position) {
        Optional<User> user = userRepository.findByPosition(position);
        if (user.isPresent()) {
            User userReturn = user.get();
            return new UserDto(userReturn.getFirstName(), userReturn.getLastName(), userReturn.getPosition());
        } else {
            throw new NoFoundException("no found " + position);
        }
    }

    @Transactional(readOnly = true)
    public UserDto findById(Long id) {
        Optional<User> user = userRepository.findById(id);
        if (user.isPresent()) {
            User returnUser = user.get();
            return new UserDto(returnUser.getFirstName(), returnUser.getLastName(), returnUser.getPosition());
        } else {
            throw new NoFoundException("no found " + id);
        }
    }

    @Transactional
    public void deleteUser(Long id) {
        if (userRepository.findById(id).isPresent()) {
            userRepository.deleteById(id);
        } else {
            throw new NoFoundException("no found that");
        }
    }
}
