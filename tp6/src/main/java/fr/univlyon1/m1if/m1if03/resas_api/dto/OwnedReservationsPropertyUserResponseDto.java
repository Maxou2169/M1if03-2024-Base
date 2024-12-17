package fr.univlyon1.m1if.m1if03.resas_api.dto;

import java.util.List;

/**
 * Représente la liste des réservations que l'utilisateur possède.
 * @param ownedReservations
 */
public record OwnedReservationsPropertyUserResponseDto(List<LinkDto> ownedReservations) {
}
