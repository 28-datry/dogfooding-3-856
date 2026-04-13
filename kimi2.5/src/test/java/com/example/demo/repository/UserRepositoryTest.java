package com.example.demo.repository;

import com.example.demo.entity.User;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.test.context.ActiveProfiles;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@ActiveProfiles("test")
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@DisplayName("用户仓库单元测试")
class UserRepositoryTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private UserRepository userRepository;

    @Test
    @DisplayName("测试保存用户")
    void testSaveUser() {
        // Given
        User user = User.builder()
                .username("testuser")
                .email("test@example.com")
                .phone("1234567890")
                .address("Test Address")
                .build();

        // When
        User savedUser = userRepository.save(user);

        // Then
        assertThat(savedUser.getId()).isNotNull();
        assertThat(savedUser.getUsername()).isEqualTo("testuser");
        assertThat(savedUser.getEmail()).isEqualTo("test@example.com");
        assertThat(savedUser.getCreatedAt()).isNotNull();
        assertThat(savedUser.getUpdatedAt()).isNotNull();
    }

    @Test
    @DisplayName("测试根据ID查询用户")
    void testFindById() {
        // Given
        User user = User.builder()
                .username("testuser")
                .email("test@example.com")
                .build();
        User savedUser = entityManager.persist(user);
        entityManager.flush();

        // When
        Optional<User> foundUser = userRepository.findById(savedUser.getId());

        // Then
        assertThat(foundUser).isPresent();
        assertThat(foundUser.get().getUsername()).isEqualTo("testuser");
    }

    @Test
    @DisplayName("测试根据用户名查询用户 - 存在")
    void testFindByUsername_Exists() {
        // Given
        User user = User.builder()
                .username("testuser")
                .email("test@example.com")
                .build();
        entityManager.persist(user);
        entityManager.flush();

        // When
        Optional<User> foundUser = userRepository.findByUsername("testuser");

        // Then
        assertThat(foundUser).isPresent();
        assertThat(foundUser.get().getEmail()).isEqualTo("test@example.com");
    }

    @Test
    @DisplayName("测试根据用户名查询用户 - 不存在")
    void testFindByUsername_NotExists() {
        // When
        Optional<User> foundUser = userRepository.findByUsername("nonexistent");

        // Then
        assertThat(foundUser).isEmpty();
    }

    @Test
    @DisplayName("测试根据邮箱查询用户 - 存在")
    void testFindByEmail_Exists() {
        // Given
        User user = User.builder()
                .username("testuser")
                .email("test@example.com")
                .build();
        entityManager.persist(user);
        entityManager.flush();

        // When
        Optional<User> foundUser = userRepository.findByEmail("test@example.com");

        // Then
        assertThat(foundUser).isPresent();
        assertThat(foundUser.get().getUsername()).isEqualTo("testuser");
    }

    @Test
    @DisplayName("测试根据邮箱查询用户 - 不存在")
    void testFindByEmail_NotExists() {
        // When
        Optional<User> foundUser = userRepository.findByEmail("nonexistent@example.com");

        // Then
        assertThat(foundUser).isEmpty();
    }

    @Test
    @DisplayName("测试检查用户名是否存在 - 存在")
    void testExistsByUsername_Exists() {
        // Given
        User user = User.builder()
                .username("testuser")
                .email("test@example.com")
                .build();
        entityManager.persist(user);
        entityManager.flush();

        // When
        boolean exists = userRepository.existsByUsername("testuser");

        // Then
        assertThat(exists).isTrue();
    }

    @Test
    @DisplayName("测试检查用户名是否存在 - 不存在")
    void testExistsByUsername_NotExists() {
        // When
        boolean exists = userRepository.existsByUsername("nonexistent");

        // Then
        assertThat(exists).isFalse();
    }

    @Test
    @DisplayName("测试检查邮箱是否存在 - 存在")
    void testExistsByEmail_Exists() {
        // Given
        User user = User.builder()
                .username("testuser")
                .email("test@example.com")
                .build();
        entityManager.persist(user);
        entityManager.flush();

        // When
        boolean exists = userRepository.existsByEmail("test@example.com");

        // Then
        assertThat(exists).isTrue();
    }

    @Test
    @DisplayName("测试检查邮箱是否存在 - 不存在")
    void testExistsByEmail_NotExists() {
        // When
        boolean exists = userRepository.existsByEmail("nonexistent@example.com");

        // Then
        assertThat(exists).isFalse();
    }

    @Test
    @DisplayName("测试删除用户")
    void testDeleteUser() {
        // Given
        User user = User.builder()
                .username("testuser")
                .email("test@example.com")
                .build();
        User savedUser = entityManager.persist(user);
        entityManager.flush();

        // When
        userRepository.deleteById(savedUser.getId());
        entityManager.flush();

        // Then
        Optional<User> deletedUser = userRepository.findById(savedUser.getId());
        assertThat(deletedUser).isEmpty();
    }

    @Test
    @DisplayName("测试更新用户")
    void testUpdateUser() {
        // Given
        User user = User.builder()
                .username("testuser")
                .email("test@example.com")
                .phone("1234567890")
                .build();
        User savedUser = entityManager.persist(user);
        entityManager.flush();

        // When
        savedUser.setUsername("updateduser");
        savedUser.setEmail("updated@example.com");
        userRepository.save(savedUser);
        entityManager.flush();

        // Then
        User updatedUser = entityManager.find(User.class, savedUser.getId());
        assertThat(updatedUser.getUsername()).isEqualTo("updateduser");
        assertThat(updatedUser.getEmail()).isEqualTo("updated@example.com");
    }

    @Test
    @DisplayName("测试查询所有用户")
    void testFindAll() {
        // Given
        User user1 = User.builder()
                .username("user1")
                .email("user1@example.com")
                .build();
        User user2 = User.builder()
                .username("user2")
                .email("user2@example.com")
                .build();
        entityManager.persist(user1);
        entityManager.persist(user2);
        entityManager.flush();

        // When
        Iterable<User> users = userRepository.findAll();

        // Then
        assertThat(users).hasSize(2);
    }

}
