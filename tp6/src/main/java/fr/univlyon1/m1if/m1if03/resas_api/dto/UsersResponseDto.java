package fr.univlyon1.m1if.m1if03.resas_api.dto;

import java.util.List;

/**
 * Représente une liste d'utilisateurs de l'application.
 * @param users
 */
public record UsersResponseDto(List<LinkDto> users) {
}
