package com.peoplemanager.peopleapi.util;

import com.peoplemanager.peopleapi.dto.contacts.PersonDTO;
import com.peoplemanager.peopleapi.dto.login.LoginRequestDTO;
import com.peoplemanager.peopleapi.dto.token.RefreshTokenRequestDTO;
import com.peoplemanager.peopleapi.dto.user.CreateUserDTO;
import com.peoplemanager.peopleapi.dto.user.RoleDTO;
import com.peoplemanager.peopleapi.dto.user.UserDTO;
import com.peoplemanager.peopleapi.entity.*;
import com.peoplemanager.peopleapi.enums.UserStatus;

import java.time.LocalDateTime;
import java.util.Set;

public class TestUtil {

    public static LoginRequestDTO ganerateLoginRequestDTO(String name, String pass){
        LoginRequestDTO dto = new LoginRequestDTO();
        dto.setUsername(name);
        dto.setPassword(pass);
        
        return dto;
    }

    public static RefreshTokenRequestDTO ganerateRefreshTokenRequestDTO(String token){
        RefreshTokenRequestDTO dto = new RefreshTokenRequestDTO();
        dto.setRefreshToken(token);
        
        return dto;
    }

    public static RefreshToken ganerateRefreshToken(Long id, User user){
        RefreshToken refreshToken = new RefreshToken();
        refreshToken.setId(id);
        refreshToken.setUser(user);
        
        return refreshToken;
    }

    public static PersonDTO ganeratePersonDTO(String name, String email){
        PersonDTO dto = new PersonDTO();
        dto.setName(name);
        dto.setEmail(email);
        dto.setPhone("11991855119");
        
        return dto;
    }

    public static Person ganeratePerson(Long id, String name, String email){
    	Person person = new Person();
        person.setId(id);
        person.setName(name);
        person.setEmail(email);
        person.setPhone("11991855119");
        person.setCreatedAt(LocalDateTime.now());
        
        return person;
    }

    public static CreateUserDTO ganerateCreateUserDTO(String name, String pass){
        CreateUserDTO dto = new CreateUserDTO();
        dto.setUsername(name);
        dto.setPassword(pass);
        dto.setName(name);
        dto.setEmail(name + "@example.com");
        dto.setRoleIds(Set.of(1L));
        
        return dto;
    }

    public static UserDTO ganerateUserDTO(Long id, String name){
        return ganerateUserDTO(id, name, "ROLE_USER");
    }

    public static UserDTO ganerateUserDTO(Long id, String name, String roleName){
        UserDTO dto = new UserDTO();
        dto.setId(id);
        dto.setUsername(name);
        dto.setStatus(UserStatus.PENDING.getId());
        dto.setRoles(Set.of(roleName));

        return dto;
    }

    public static User ganerateUser(Long id, String name, String encodedPass){
        Role role = ganerateRole(1L, "ROLE_USER");
        return ganerateUser(id, name, encodedPass, role);
    }

    public static User ganerateUser(Long id, String name, String encodedPass, Role role){
        User user = new User();
        user.setId(id);
        user.setUsername(name);
        user.setPassword(encodedPass);
        user.setName(name);
        user.setEmail(name + "@example.com");
        user.setStatus(UserStatus.PENDING.getId());
        user.setRoles(Set.of(role));
        
        return user;
    }  

    public static RoleDTO ganerateRoleDTO(Long id, String role){
        RoleDTO dto = new RoleDTO();
        dto.setId(id);
        dto.setName(role);
        
        return dto;
    }
    
    public static Role ganerateRole(Long id, String roleName){
        Role role = new Role();
        role.setId(id);
        role.setName(roleName);
        
        return role;
    }

    public static Role ganerateRole(Long id, String roleName, Permission permission){
        Role role = new Role();
        role.setId(id);
        role.setName(roleName);
        role.setPermissions(Set.of(permission));

        return role;
    }

    public static Permission ganeratePermission(Long id, String permName){
        Permission perm = new Permission();
        perm.setId(id);
        perm.setName(permName);
        
        return perm;
    }
}
