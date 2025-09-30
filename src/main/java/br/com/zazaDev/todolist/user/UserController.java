package br.com.zazaDev.todolist.user;

import at.favre.lib.crypto.bcrypt.BCrypt;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

// Define a controller for handling user-related requests
@RestController
@RequestMapping("/users") // Base URL for all user-related endpoints
public class UserController {

    @Autowired
    private IUserRepository userRepository;

    @PostMapping("/create") // Endpoint for creating a new user
    public ResponseEntity create (@RequestBody UserModel userModel) {

        // Busca um usuário no banco de dados pelo nome de usuário informado na requisição
        var user = this.userRepository.findByUsername(userModel.getUsername());

//        se o usuário já existir, retorna um erro 400 (Bad Request)
        if (user != null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Username already exists"); // Username already exists
        }

//       se o usuário não existir, cria um novo usuário
        var passwordHashred = BCrypt.withDefaults().hashToString(12, userModel.getPassword().toCharArray());

        // Faz o hash da senha antes de salvar
        userModel.setPassword(passwordHashred);

//       se o usuário não existir, salva o novo usuário no banco de dados
        var userCreated = this.userRepository.save(userModel); // Save the user to the database
        return ResponseEntity.status(HttpStatus.CREATED).body(userCreated); // Return the created user
    }

}
