package mydao.SpringPractice.system.service;

import lombok.RequiredArgsConstructor;
import mydao.SpringPractice.system.common.StringUtils;
import mydao.SpringPractice.system.entity.Role;
import mydao.SpringPractice.system.entity.User;
import mydao.SpringPractice.system.entity.UserRole;
import mydao.SpringPractice.system.common.RoleType;
import mydao.SpringPractice.system.exception.RoleNotFoundException;
import mydao.SpringPractice.system.exception.UserNameAlreadyExistException;
import mydao.SpringPractice.system.exception.UserNameNotFoundException;
import mydao.SpringPractice.system.repository.RoleRepository;
import mydao.SpringPractice.system.repository.UserRepository;
import mydao.SpringPractice.system.repository.UserRoleRepository;
import mydao.SpringPractice.web.UserRegisterRequest;
import mydao.SpringPractice.web.UserRepresentation;
import mydao.SpringPractice.web.UserUpdateRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;
import java.util.Objects;

@Service
@RequiredArgsConstructor(onConstructor = @__(@Autowired))
public class UserService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final UserRoleRepository userRoleRepository;
    private final BCryptPasswordEncoder bCryptPasswordEncoder;

    @Transactional(rollbackFor = Exception.class)
    public void save(UserRegisterRequest userRegisterRequest) {
        ensureUserNameNotExist(userRegisterRequest.getUserName());
        User user = userRegisterRequest.toUser();
        user.setPassword(bCryptPasswordEncoder.encode(userRegisterRequest.getPassword()));
        userRepository.save(user);
        // Assign two roles to users: user and administrator.
        Role studentRole = roleRepository
                .findByName(RoleType.USER.getName())
                .orElseThrow(() -> new RoleNotFoundException(Map.of("roleName", RoleType.USER.getName())));
        Role managerRole = roleRepository
                .findByName(RoleType.MANAGER.getName())
                .orElseThrow(() -> new RoleNotFoundException(Map.of("roleName", RoleType.MANAGER.getName())));
        userRoleRepository.save(new UserRole(user, studentRole));
        userRoleRepository.save(new UserRole(user, managerRole));
    }

    public User find(String userName) {
        return userRepository.findByUserName(userName)
                .orElseThrow(() -> new UserNameNotFoundException(Map.of(StringUtils.USERNAME, userName)));
    }

    public void update(UserUpdateRequest userUpdateRequest) {
        User user = find(userUpdateRequest.getUserName());
        if (Objects.nonNull(userUpdateRequest.getFullName())) {
            user.setFullName(userUpdateRequest.getFullName());
        }
        if (Objects.nonNull(userUpdateRequest.getPassword())) {
            user.setPassword(bCryptPasswordEncoder.encode(userUpdateRequest.getPassword()));
        }
        if (Objects.nonNull(userUpdateRequest.getEnabled())) {
            user.setEnabled(userUpdateRequest.getEnabled());
        }
        userRepository.save(user);
    }

    public void delete(String userName) {
        if (!userRepository.existsByUserName(userName)) {
            throw new UserNameNotFoundException(Map.of(StringUtils.USERNAME, userName));
        }
        userRepository.deleteByUserName(userName);
    }

    public Page<UserRepresentation> getAll(int pageNum, int pageSize) {
        return userRepository.findAll(PageRequest.of(pageNum, pageSize)).map(User::toUserRepresentation);
    }

    public boolean check(String currentPassword, String password) {
        return this.bCryptPasswordEncoder.matches(currentPassword, password);
    }

    private void ensureUserNameNotExist(String userName) {
        boolean exist = userRepository.findByUserName(userName).isPresent();
        if (exist) {
            throw new UserNameAlreadyExistException(Map.of(StringUtils.USERNAME, userName));
        }
    }
}
