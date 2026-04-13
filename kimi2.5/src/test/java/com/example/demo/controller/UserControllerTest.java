package com.example.demo.controller;

import com.example.demo.dto.UserDTO;
import com.example.demo.exception.DuplicateResourceException;
import com.example.demo.exception.ResourceNotFoundException;
import com.example.demo.service.UserService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(UserController.class)
@DisplayName("用户控制器单元测试")
class UserControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private UserService userService;

    @Autowired
    private ObjectMapper objectMapper;

    private UserDTO userDTO;

    @BeforeEach
    void setUp() {
        userDTO = UserDTO.builder()
                .id(1L)
                .username("testuser")
                .email("test@example.com")
                .phone("1234567890")
                .address("Test Address")
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();
    }

    @Test
    @DisplayName("测试获取所有用户 - 成功")
    void testGetAllUsers() throws Exception {
        // Given
        UserDTO user2 = UserDTO.builder()
                .id(2L)
                .username("testuser2")
                .email("test2@example.com")
                .build();
        when(userService.findAll()).thenReturn(Arrays.asList(userDTO, user2));

        // When & Then
        mockMvc.perform(get("/api/users"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success", is(true)))
                .andExpect(jsonPath("$.data", hasSize(2)))
                .andExpect(jsonPath("$.data[0].username", is("testuser")))
                .andExpect(jsonPath("$.data[1].username", is("testuser2")));

        verify(userService, times(1)).findAll();
    }

    @Test
    @DisplayName("测试获取所有用户 - 空列表")
    void testGetAllUsers_Empty() throws Exception {
        // Given
        when(userService.findAll()).thenReturn(Collections.emptyList());

        // When & Then
        mockMvc.perform(get("/api/users"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success", is(true)))
                .andExpect(jsonPath("$.data", hasSize(0)));

        verify(userService, times(1)).findAll();
    }

    @Test
    @DisplayName("测试根据ID获取用户 - 成功")
    void testGetUserById() throws Exception {
        // Given
        when(userService.findById(1L)).thenReturn(userDTO);

        // When & Then
        mockMvc.perform(get("/api/users/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success", is(true)))
                .andExpect(jsonPath("$.data.id", is(1)))
                .andExpect(jsonPath("$.data.username", is("testuser")))
                .andExpect(jsonPath("$.data.email", is("test@example.com")));

        verify(userService, times(1)).findById(1L);
    }

    @Test
    @DisplayName("测试根据ID获取用户 - 用户不存在")
    void testGetUserById_NotFound() throws Exception {
        // Given
        when(userService.findById(999L)).thenThrow(new ResourceNotFoundException("User", "id", 999L));

        // When & Then
        mockMvc.perform(get("/api/users/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.success", is(false)))
                .andExpect(jsonPath("$.message", is("User not found with id : '999'")));

        verify(userService, times(1)).findById(999L);
    }

    @Test
    @DisplayName("测试创建用户 - 成功")
    void testCreateUser() throws Exception {
        // Given
        UserDTO createDTO = UserDTO.builder()
                .username("newuser")
                .email("new@example.com")
                .phone("1234567890")
                .address("New Address")
                .build();

        UserDTO createdDTO = UserDTO.builder()
                .id(1L)
                .username("newuser")
                .email("new@example.com")
                .phone("1234567890")
                .address("New Address")
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        when(userService.create(any(UserDTO.class))).thenReturn(createdDTO);

        // When & Then
        mockMvc.perform(post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createDTO)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success", is(true)))
                .andExpect(jsonPath("$.message", is("创建成功")))
                .andExpect(jsonPath("$.data.id", is(1)))
                .andExpect(jsonPath("$.data.username", is("newuser")));

        verify(userService, times(1)).create(any(UserDTO.class));
    }

    @Test
    @DisplayName("测试创建用户 - 参数校验失败")
    void testCreateUser_ValidationFailed() throws Exception {
        // Given
        UserDTO invalidDTO = UserDTO.builder()
                .username("a")
                .email("invalid-email")
                .build();

        // When & Then
        mockMvc.perform(post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidDTO)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success", is(false)))
                .andExpect(jsonPath("$.message", is("参数校验失败")));

        verify(userService, never()).create(any(UserDTO.class));
    }

    @Test
    @DisplayName("测试创建用户 - 用户名已存在")
    void testCreateUser_DuplicateUsername() throws Exception {
        // Given
        UserDTO createDTO = UserDTO.builder()
                .username("existinguser")
                .email("new@example.com")
                .build();

        when(userService.create(any(UserDTO.class)))
                .thenThrow(new DuplicateResourceException("用户名已存在: existinguser"));

        // When & Then
        mockMvc.perform(post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createDTO)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.success", is(false)))
                .andExpect(jsonPath("$.message", is("用户名已存在: existinguser")));

        verify(userService, times(1)).create(any(UserDTO.class));
    }

    @Test
    @DisplayName("测试更新用户 - 成功")
    void testUpdateUser() throws Exception {
        // Given
        UserDTO updateDTO = UserDTO.builder()
                .username("updateduser")
                .email("updated@example.com")
                .phone("0987654321")
                .address("Updated Address")
                .build();

        UserDTO updatedDTO = UserDTO.builder()
                .id(1L)
                .username("updateduser")
                .email("updated@example.com")
                .phone("0987654321")
                .address("Updated Address")
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        when(userService.update(eq(1L), any(UserDTO.class))).thenReturn(updatedDTO);

        // When & Then
        mockMvc.perform(put("/api/users/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateDTO)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success", is(true)))
                .andExpect(jsonPath("$.message", is("更新成功")))
                .andExpect(jsonPath("$.data.username", is("updateduser")))
                .andExpect(jsonPath("$.data.email", is("updated@example.com")));

        verify(userService, times(1)).update(eq(1L), any(UserDTO.class));
    }

    @Test
    @DisplayName("测试更新用户 - 用户不存在")
    void testUpdateUser_NotFound() throws Exception {
        // Given
        UserDTO updateDTO = UserDTO.builder()
                .username("updateduser")
                .email("updated@example.com")
                .build();

        when(userService.update(eq(999L), any(UserDTO.class)))
                .thenThrow(new ResourceNotFoundException("User", "id", 999L));

        // When & Then
        mockMvc.perform(put("/api/users/999")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateDTO)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.success", is(false)))
                .andExpect(jsonPath("$.message", is("User not found with id : '999'")));

        verify(userService, times(1)).update(eq(999L), any(UserDTO.class));
    }

    @Test
    @DisplayName("测试删除用户 - 成功")
    void testDeleteUser() throws Exception {
        // Given
        doNothing().when(userService).delete(1L);

        // When & Then
        mockMvc.perform(delete("/api/users/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success", is(true)))
                .andExpect(jsonPath("$.message", is("删除成功")));

        verify(userService, times(1)).delete(1L);
    }

    @Test
    @DisplayName("测试删除用户 - 用户不存在")
    void testDeleteUser_NotFound() throws Exception {
        // Given
        doThrow(new ResourceNotFoundException("User", "id", 999L))
                .when(userService).delete(999L);

        // When & Then
        mockMvc.perform(delete("/api/users/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.success", is(false)))
                .andExpect(jsonPath("$.message", is("User not found with id : '999'")));

        verify(userService, times(1)).delete(999L);
    }

    @Test
    @DisplayName("测试根据用户名查询用户 - 成功")
    void testGetUserByUsername() throws Exception {
        // Given
        when(userService.findByUsername("testuser")).thenReturn(userDTO);

        // When & Then
        mockMvc.perform(get("/api/users/username/testuser"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success", is(true)))
                .andExpect(jsonPath("$.data.username", is("testuser")))
                .andExpect(jsonPath("$.data.email", is("test@example.com")));

        verify(userService, times(1)).findByUsername("testuser");
    }

    @Test
    @DisplayName("测试根据用户名查询用户 - 用户不存在")
    void testGetUserByUsername_NotFound() throws Exception {
        // Given
        when(userService.findByUsername("nonexistent"))
                .thenThrow(new ResourceNotFoundException("User", "username", "nonexistent"));

        // When & Then
        mockMvc.perform(get("/api/users/username/nonexistent"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.success", is(false)))
                .andExpect(jsonPath("$.message", is("User not found with username : 'nonexistent'")));

        verify(userService, times(1)).findByUsername("nonexistent");
    }

}
