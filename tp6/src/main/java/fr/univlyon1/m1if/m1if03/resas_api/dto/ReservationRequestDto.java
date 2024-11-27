package fr.univlyon1.m1if.m1if03.resas_api.dto;
import java.time.LocalDateTime;

/**
 * DTO de type UserResponse (voir doc OpenAPI).
 * @param resas Liste de liens vers les reservations
 */
public record ReservationRequestDto(
        String courtId,
        LocalDateTime startTime,
        LocalDateTime endTime) {
}
