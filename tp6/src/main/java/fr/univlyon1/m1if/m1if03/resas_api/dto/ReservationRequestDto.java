package fr.univlyon1.m1if.m1if03.resas_api.dto;
import java.time.LocalDateTime;

/**
 * DTO de type UserResponse (voir doc OpenAPI).
 * @param courtId Identifiant du court de tennis
 * @param startTime Horaire début de la reservation
 * @param endTime Horaire fin de la reservation
 */
public record ReservationRequestDto(
        String courtId,
        LocalDateTime startTime,
        LocalDateTime endTime) {
}
