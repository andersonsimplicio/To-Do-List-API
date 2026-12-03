package com.andersonsimplicio.todolist.filter;

import java.io.IOException;
import java.util.Base64;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.filter.OncePerRequestFilter;

import com.andersonsimplicio.todolist.user.UserRepository;

import at.favre.lib.crypto.bcrypt.BCrypt;

@Component 
public class FilterTaskAuth extends  OncePerRequestFilter{

    @Autowired 
    private  UserRepository userRepository;
    
    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
    throws ServletException, IOException {

        var servletPath = request.getServletPath();
        if (servletPath.startsWith("/tasks")) {
            //Pega a authenticação
            var authorization = request.getHeader("Authorization");
            var autEncoded = authorization.substring("Basic".length()).trim();
            
            byte[] authDecode = Base64.getDecoder().decode(autEncoded);
            var authString  = new String(authDecode);

            String[] credentials = authString.split(":"); 
            var username = credentials[0];
            var password =  credentials[1];
            //Validar Usuário
            var user = userRepository.findByUsername(username);
            if(user == null){
                response.sendError(401,"Quem é vc?");
            }else{
              //Validar Senha
              var passwordVerify = BCrypt.verifyer().verify(password.toCharArray(),user.getPassword()); 
              if(passwordVerify.verified){

                request.setAttribute("idUser", user.getId());
                
                filterChain.doFilter(request, response);
              }else{
                response.sendError(401,"Quem é vc?");
              }
            }
        }else{

             filterChain.doFilter(request, response);
        }


       
    }

    
}
