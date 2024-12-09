package fr.univlyon1.m1if.m1if03.resas_api.dto;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.util.List;

/**
 * DTO pour représenter un utilisateur.
 */
@JsonInclude(JsonInclude.Include.NON_EMPTY)
public class UserDto {
    private String login;
    private String name;
    private List<String> ownedReservations;
    private List<LinkDto> users;

    public UserDto(String login, String name, List<String> ownedReservations, List<LinkDto> userLinks) {
        this.login = login;
        this.name = name;
        this.ownedReservations = ownedReservations;
        this.users = userLinks;
    }

    public String getLogin() {
        return login;
    }

    public void setLogin(String login) {
        this.login = login;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public List<String> getOwnedReservations() {
        return ownedReservations;
    }

    public void setOwnedReservations(List<String> ownedReservations) {
        this.ownedReservations = ownedReservations;
    }

    public List<LinkDto> getAllUsers() {
        return users;
    }

    public void setAllUsers(List<LinkDto> userLinks) {
        this.users = userLinks;
    }
}
