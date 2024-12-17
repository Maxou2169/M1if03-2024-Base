package fr.univlyon1.m1if.m1if03.resas_api.dto;

import java.util.List;

/**
 * Représente la réponse à une reqûete standard concernant un utilisateur.
 * @param login
 * @param name
 * @param ownedReservations
 * @param registeredReservations
 */
public record UserResponseDto(String login, String name, List<LinkDto> ownedReservations, List<LinkDto> registeredReservations) {}
