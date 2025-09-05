package uz.ordercar.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import uz.ordercar.domain.entity.User;
import uz.ordercar.domain.enums.UserRole;
import uz.ordercar.dto.user.CreateUserRequest;
import uz.ordercar.dto.user.UserResponse;
import uz.ordercar.exception.BusinessException;
import uz.ordercar.mapper.UserMapper;
import uz.ordercar.repository.UserRepository;

import java.util.List;

@Service
@Transactional
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final UserMapper userMapper;

    @Autowired
    public UserService(UserRepository userRepository,
                       PasswordEncoder passwordEncoder,
                       UserMapper userMapper) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.userMapper = userMapper;
    }

    @Transactional(readOnly = true)
    public List<UserResponse> getAllUsers() {
        List<User> users = userRepository.findAllActive();
        return userMapper.toResponseList(users);
    }

    @Transactional(readOnly = true)
    public Page<UserResponse> getAllUsers(Pageable pageable) {
        Page<User> users = userRepository.findAll(pageable);
        return users.map(userMapper::toResponse);
    }

    @Transactional(readOnly = true)
    public UserResponse getUserById(Long id) {
        User user = userRepository.findActiveById(id)
                .orElseThrow(() -> new BusinessException("Foydalanuvchi topilmadi: " + id));
        return userMapper.toResponse(user);
    }

    @Transactional(readOnly = true)
    public UserResponse getUserByUsername(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new BusinessException("Foydalanuvchi topilmadi: " + username));
        return userMapper.toResponse(user);
    }

    public UserResponse createUser(CreateUserRequest request) {
        System.out.println("username: " + userRepository.existsByUsername(request.getUsername()));
        System.out.println("email: " + userRepository.existsByEmail(request.getEmail()));

        if (userRepository.existsByUsername(request.getUsername())) {
            throw new RuntimeException("Bunday username allaqachon mavjud: " + request.getUsername());
        }

        if (userRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("Bunday email allaqachon mavjud: " + request.getEmail());
        }
        validateCreateUserRequest(request);


        System.out.println("email: 123 " + request.getEmail());
        User user = userMapper.toEntity(request);
        user.setPassword(passwordEncoder.encode(request.getPassword()));

        User savedUser = userRepository.save(user);
        System.out.println("email: 1234 " + request.getEmail());
        return userMapper.toResponse(savedUser);

    }

    public UserResponse updateUser(Long id, CreateUserRequest request) {
        User existingUser = userRepository.findActiveById(id)
                .orElseThrow(() -> new BusinessException("Foydalanuvchi topilmadi: " + id));

        validateUpdateUserRequest(request, id);

        userMapper.updateEntityFromRequest(request, existingUser);
        if (request.getPassword() != null && !request.getPassword().trim().isEmpty()) {
            existingUser.setPassword(passwordEncoder.encode(request.getPassword()));
        }

        User updatedUser = userRepository.save(existingUser);
        return userMapper.toResponse(updatedUser);
    }

    public void deleteUser(Long id) {
        User user = userRepository.findActiveById(id)
                .orElseThrow(() -> new BusinessException("Foydalanuvchi topilmadi: " + id));

        user.setDeleted(true);
        user.setActive(false);
        userRepository.save(user);
    }

    public UserResponse toggleUserStatus(Long id) {
        User user = userRepository.findActiveById(id)
                .orElseThrow(() -> new BusinessException("Foydalanuvchi topilmadi: " + id));

        user.setActive(!user.isActive());
        User updatedUser = userRepository.save(user);
        return userMapper.toResponse(updatedUser);
    }

    @Transactional(readOnly = true)
    public List<UserResponse> getUsersByRole(UserRole role) {
        List<User> users = userRepository.findByRole(role);
        return userMapper.toResponseList(users);
    }

    private void validateCreateUserRequest(CreateUserRequest request) {
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new BusinessException("Bu username allaqachon mavjud: " + request.getUsername());
        }

        if (userRepository.existsByEmail(request.getEmail())) {
            throw new BusinessException("Bu email allaqachon mavjud: " + request.getEmail());
        }
    }

    private void validateUpdateUserRequest(CreateUserRequest request, Long userId) {
        userRepository.findByUsername(request.getUsername())
                .ifPresent(user -> {
                    if (!user.getId().equals(userId)) {
                        throw new BusinessException("Bu username allaqachon mavjud: " + request.getUsername());
                    }
                });

        userRepository.findByEmail(request.getEmail())
                .ifPresent(user -> {
                    if (!user.getId().equals(userId)) {
                        throw new BusinessException("Bu email allaqachon mavjud: " + request.getEmail());
                    }
                });
    }
}
