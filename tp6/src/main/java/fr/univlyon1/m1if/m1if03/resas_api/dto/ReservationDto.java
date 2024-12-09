package fr.univlyon1.m1if.m1if03.resas_api.dto;

import java.time.LocalDateTime;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonInclude;

/**
 * DTO pour représenter une réservation (resa).
 */
@JsonInclude(JsonInclude.Include.NON_EMPTY)
public class ReservationDto {

    private String courtId;
    private String ownerId;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private List<PlayerDto> players;
    private List<CommentDto> comments;
    private List<LinkDto> reservations;

    public ReservationDto(String courtId, String ownerId, LocalDateTime startTime, LocalDateTime endTime, 
        List<PlayerDto> players, List<CommentDto> comments, List<LinkDto> resaLink) {
        this.courtId = courtId;
        this.ownerId = ownerId;
        this.startTime = startTime;
        this.endTime = endTime;
        this.players = players;
        this.comments = comments;
        this.reservations = resaLink;
    }

    public String getCourtId() {
        return courtId;
    }

    public void setCourtId(String courtId) {
        this.courtId = courtId;
    }

    public String getOwnerId() {
        return ownerId;
    }

    public void setOwnerId(String ownerId) {
        this.ownerId = ownerId;
    }

    public LocalDateTime getStartTime() {
        return startTime;
    }

    public void setStartTime(LocalDateTime startTime) {
        this.startTime = startTime;
    }

    public LocalDateTime getEndTime() {
        return endTime;
    }

    public void setEndTime(LocalDateTime endTime) {
        this.endTime = endTime;
    }

    public List<PlayerDto> getPlayers() {
        return players;
    }

    public void setPlayers(List<PlayerDto> players) {
        this.players = players;
    }

    public List<CommentDto> getComments() {
        return comments;
    }

    public void setComments(List<CommentDto> comments) {
        this.comments = comments;
    }

    public List<LinkDto> getReservations() {
        return reservations;
    }

    public void setReservations(List<LinkDto> resaLink) {
        this.reservations = resaLink;
    }
}
