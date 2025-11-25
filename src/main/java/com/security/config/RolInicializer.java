package com.security.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import com.security.db.Rol;
import com.security.repo.IRolRepository;

import jakarta.transaction.Transactional;

@Component
public class RolInicializer implements CommandLineRunner {
    @Autowired
    private IRolRepository rolRepository;

    @Override
    @Transactional
    public void run(String... args) {
        crearRolSiNoExiste("administrador");
        crearRolSiNoExiste("secretaria");
        crearRolSiNoExiste("director");
        crearRolSiNoExiste("proponente");

    }

    private void crearRolSiNoExiste(String nombre) {
        if (!rolRepository.existsByNombre(nombre)) {
            Rol rol = new Rol();
            rol.setNombre(nombre);
            rol.setDescripcion(nombre);
            rolRepository.save(rol);
            System.out.println(" Rol creado: " + nombre);
        }
    }
}
