package fr.univlyon1.m1if.m1if03.resas_api.dto;

import java.util.List;

/**
 * Représente la lsite de réservations enregistrées pour un utilisateur.
 * @param registeredReservations
 */
public record RegisteredReservationsPropertyUserResponseDto(List<LinkDto> registeredReservations) {
}
