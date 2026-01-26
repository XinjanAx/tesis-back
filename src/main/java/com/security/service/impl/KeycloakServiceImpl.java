package com.security.service.impl;

import lombok.extern.slf4j.Slf4j;
import org.keycloak.admin.client.resource.RealmResource;
import org.keycloak.representations.idm.ClientRepresentation;
import org.keycloak.representations.idm.RoleRepresentation;
import org.keycloak.representations.idm.UserRepresentation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.security.service.IKeycloakService;
import com.security.service.dto.UserDTO;
import com.security.util.KeycloakProvider;

import jakarta.transaction.Transactional;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.core.Response;

import java.net.URI;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Transactional
@Service
@Slf4j
public class KeycloakServiceImpl implements IKeycloakService {

    @Value("${keycloak.realm.name}")
    private String realmName;

    @Value("${keycloak.client.name}")
    private String clientName; // clientId (NO UUID)

    @Autowired
    private KeycloakProvider keycloakProvider;

    // Cache del UUID interno del cliente
    private String clientUuid;

    /* =========================
       KEYCLOAK BASE
       ========================= */

    private RealmResource getKeycloak() {
        log.info("Keycloak realm configurado: {}", realmName);
        log.info("Keycloak clientId configurado: {}", clientName);
    
        RealmResource realm = keycloakProvider
                .getKeycloak()
                .realm(realmName);
    
        return realm;
    }

    private String getClientUuid() {
        if (clientUuid == null) {
            ClientRepresentation client = getKeycloak()
                    .clients()
                    .findByClientId(clientName)
                    .stream()
                    .findFirst()
                    .orElseThrow(() ->
                            new RuntimeException("Cliente no encontrado en Keycloak: " + clientName)
                    );

            clientUuid = client.getId();
            log.info("UUID interno del cliente [{}]: {}", clientName, clientUuid);
        }
        return clientUuid;
    }

    /* =========================
       ROLES
       ========================= */

    private List<RoleRepresentation> getClientRoles() {
        return getKeycloak()
                .clients()
                .get(getClientUuid())
                .roles()
                .list();
    }

    private List<RoleRepresentation> getUserClientRoles(String userId) {
        return getKeycloak()
                .users()
                .get(userId)
                .roles()
                .clientLevel(getClientUuid())
                .listEffective();
    }

    private void assignRolesToUser(String userId, List<RoleRepresentation> roles) {
        getKeycloak()
                .users()
                .get(userId)
                .roles()
                .clientLevel(getClientUuid())
                .add(roles);
    }

    private void removeRolesFromUser(String userId, List<RoleRepresentation> roles) {
        getKeycloak()
                .users()
                .get(userId)
                .roles()
                .clientLevel(getClientUuid())
                .remove(roles);
    }

    /* =========================
       CREATE USER
       ========================= */

    @Override
    public String createUser(String username, String email, String nombre, String apellido, List<String> rolesToAssign) {

        log.info("Roles recibidos desde el frontend: {}", rolesToAssign);

        Set<String> keycloakRolesToAssign = mapRolesToKeycloakRoles(rolesToAssign);

        UserRepresentation user = new UserRepresentation();
        user.setUsername(username);
        user.setEmail(email);
        user.setFirstName(nombre);
        user.setLastName(apellido);
        user.setEnabled(true);
        user.setEmailVerified(true);

        Response response = null;
        String userId = null;

        try {
            response = getKeycloak().users().create(user);

            if (response.getStatus() != 201) {
                String errorMessage = response.readEntity(String.class);
                throw new RuntimeException("Error al crear usuario. Status: " + response.getStatus() + ", Detalle: " + errorMessage);
            }

            URI location = response.getLocation();
            if (location == null) {
                throw new RuntimeException("Location header es null al crear usuario");
            }

            userId = location.getPath().substring(location.getPath().lastIndexOf("/") + 1);
            log.info("Usuario creado con ID: {}", userId);

            List<RoleRepresentation> roles = getClientRoles().stream()
                    .filter(role -> keycloakRolesToAssign.contains(role.getName()))
                    .collect(Collectors.toList());

            log.info("Roles a asignar: {}", roles.stream().map(RoleRepresentation::getName).toList());

            assignRolesToUser(userId, roles);
            log.info("Roles asignados correctamente al usuario {}", userId);

            return userId;

        } catch (Exception e) {
            if (userId != null) {
                deleteUser(userId);
            }
            throw new RuntimeException("Error al crear el usuario en Keycloak en createUser", e);
        } finally {
            if (response != null) {
                response.close();
            }
        }
    }

    /* =========================
       USERS
       ========================= */

    @Override
    public List<UserDTO> getUsers() {
        return getKeycloak().users().list().stream().map(user -> {
            List<String> roleNames = getUserClientRoles(user.getId()).stream()
                    .map(RoleRepresentation::getName)
                    .collect(Collectors.toList());

            return UserDTO.builder()
                    .username(user.getUsername())
                    .email(user.getEmail())
                    .roles(roleNames)
                    .build();
        }).collect(Collectors.toList());
    }

    @Override
    public UserDTO findUserByUsername(String username) {
        List<UserRepresentation> users = getKeycloak().users().search(username, true);

        if (users.isEmpty()) {
            throw new RuntimeException("Usuario no encontrado: " + username);
        }

        UserRepresentation user = users.get(0);

        List<String> roles = getUserClientRoles(user.getId()).stream()
                .map(RoleRepresentation::getName)
                .collect(Collectors.toList());

        return UserDTO.builder()
                .username(user.getUsername())
                .email(user.getEmail())
                .roles(roles)
                .build();
    }

    /* =========================
       UPDATE / DELETE
       ========================= */

    @Override
    public Boolean deleteUser(String userId) {
        try {
            getKeycloak().users().get(userId).remove();
            return true;
        } catch (NotFoundException e) {
            return false;
        } catch (Exception e) {
            log.error("Error al eliminar usuario", e);
            return false;
        }
    }

    @Override
    public Boolean updateUser(String userId, String username, String email, List<String> rolesToAssign) {
        try {
            updateUserDetails(userId, username, email);
            updateUserRoles(userId, rolesToAssign);
            return true;
        } catch (Exception e) {
            log.error("Error al actualizar usuario", e);
            return false;
        }
    }

    @Override
    public String updateUserDetails(String userId, String newUsername, String newEmail) {
        UserRepresentation user = getKeycloak().users().get(userId).toRepresentation();
        user.setUsername(newUsername);
        user.setEmail(newEmail);
        getKeycloak().users().get(userId).update(user);
        return "Detalles del usuario actualizados";
    }

    @Override
    public String updateUserRoles(String userId, List<String> newRoles) {
        Set<String> keycloakRolesToAssign = mapRolesToKeycloakRoles(newRoles);

        List<RoleRepresentation> rolesToAssign = getClientRoles().stream()
                .filter(role -> keycloakRolesToAssign.contains(role.getName()))
                .collect(Collectors.toList());

        List<RoleRepresentation> currentRoles = getUserClientRoles(userId);
        removeRolesFromUser(userId, currentRoles);
        assignRolesToUser(userId, rolesToAssign);

        return "Roles del usuario actualizados";
    }

    /* =========================
       UTIL
       ========================= */

    private Set<String> mapRolesToKeycloakRoles(List<String> roles) {
        return new HashSet<>(roles);
    }
}
