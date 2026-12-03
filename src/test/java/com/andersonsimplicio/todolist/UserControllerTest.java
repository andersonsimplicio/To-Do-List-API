package com.andersonsimplicio.todolist;


import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import org.springframework.http.HttpStatus;

import com.andersonsimplicio.todolist.user.UserController;
import com.andersonsimplicio.todolist.user.UserModel;
import com.andersonsimplicio.todolist.user.UserRepository;


@ExtendWith(MockitoExtension.class)
public class UserControllerTest {
    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private UserController userController;

    @Test
    void deveCriarUsuarioComSucesso() {
        // ARRANGE (Preparar)
        UserModel novoUsuario = new UserModel();
        novoUsuario.setName("Anderson Simplicio");
        novoUsuario.setUsername("anderson");
        novoUsuario.setPassword("123");

        // Ensina o Mock: "Quando buscarem por 'anderson', diga que não existe (null)"
        when(userRepository.findByUsername("anderson")).thenReturn(null);
        // Ensina o Mock: "Quando mandarem salvar qualquer usuário, devolva o próprio objeto"
        when(userRepository.save(any(UserModel.class))).thenReturn(novoUsuario);

        // ACT (Agir)
        var resposta = userController.created(novoUsuario);

        // ASSERT (Verificar)
        assertEquals(HttpStatus.CREATED, resposta.getStatusCode());
    }

    @Test
    void deveRetornarErroQuandoUsuarioJaExistir() {
           UserModel usuario = new UserModel();
           usuario.setUsername("Anderson");
           usuario.setUsername("anderson");
           usuario.setPassword("123");
           when(userRepository.findByUsername("anderson")).thenReturn(usuario);
           var resposta = userController.created(usuario);
           assertEquals(HttpStatus.BAD_REQUEST, resposta.getStatusCode());
           assertEquals("Usuário já existe!", resposta.getBody()); 

           verify(userRepository, never()).save(any());
    }
}
