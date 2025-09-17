package br.ufpb.dcx.dsc.repositorios.controller;

import br.ufpb.dcx.dsc.repositorios.dto.ChangePasswordRequest;
import br.ufpb.dcx.dsc.repositorios.dto.UserDTO;
import br.ufpb.dcx.dsc.repositorios.models.AuthRequest;
import br.ufpb.dcx.dsc.repositorios.models.User;
import br.ufpb.dcx.dsc.repositorios.services.JwtService; // Adicionar este import
import br.ufpb.dcx.dsc.repositorios.services.UserService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import org.modelmapper.ModelMapper;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager; // Adicionar este import
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping(path = "/api")
@Validated
public class UserController {

    private final UserService userService;
    private final ModelMapper modelMapper;
    // Injeção das dependências para autenticação
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    public UserController(UserService userService, ModelMapper modelMapper, AuthenticationManager authenticationManager, JwtService jwtService) {
        this.userService = userService;
        this.modelMapper = modelMapper;
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
    }

    // --- ENDPOINTS DE AUTENTICAÇÃO (PÚBLICOS) ---

    @PostMapping("/auth/login")
    public String authenticateAndGetToken(@RequestBody AuthRequest authRequest) {
        Authentication authentication = authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(authRequest.getEmail(), authRequest.getPassword()));
        if (authentication.isAuthenticated()) {
            return jwtService.generateToken(authRequest.getEmail());
        } else {
            throw new UsernameNotFoundException("Invalid user request!");
        }
    }

    @PostMapping("/auth/change-password")
    public ResponseEntity<String> changePassword(@RequestBody ChangePasswordRequest request) {
        userService.changePassword(request.getEmail(), request.getOldPassword(), request.getNewPassword());
        return ResponseEntity.ok("Password changed successfully");
    }

    // --- ENDPOINTS DE CRUD DE USUÁRIO (PROTEGIDOS POR JWT) ---

    @GetMapping(path = "/user")
    List<User> listUser() {
        return userService.listUsers();
    }

    @GetMapping("/user/{userId}")
    public UserDTO getUser(@PathVariable @Min(0) Long userId) {
        User user = userService.getUser(userId);
        return convertToDTO(user);
    }

    @PostMapping(path = "/user")
    UserDTO createUser(@Valid @RequestBody UserDTO userDTO) {
        User u = convertToEntity(userDTO);
        // A senha precisa ser criptografada antes de salvar
        User saved = userService.createUser(u);
        return convertToDTO(saved);
    }

    @PutMapping("/user/{userId}")
    public UserDTO updateUser(@PathVariable Long userId, @RequestBody UserDTO userDTO) {
        User u = convertToEntity(userDTO);
        User userUpdated = userService.updateUser(userId, u);
        return convertToDTO(userUpdated);
    }

    @ResponseStatus(HttpStatus.OK)
    @DeleteMapping("/user/{userId}")
    public void deleteUser(@PathVariable Long userId) {
        userService.deleteUser(userId);
    }

    // --- MÉTODOS PRIVADOS DE CONVERSÃO ---

    private UserDTO convertToDTO(User u) {
        return modelMapper.map(u, UserDTO.class);
    }

    private User convertToEntity(UserDTO userDTO) {
        return modelMapper.map(userDTO, User.class);
    }
}