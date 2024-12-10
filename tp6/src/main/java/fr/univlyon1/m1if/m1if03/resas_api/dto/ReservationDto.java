package fr.univlyon1.m1if.m1if03.resas_api.dto;

import java.time.LocalDateTime;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonInclude;

/**
 * DTO pour représenter une réservation (resa).
 */
@JsonInclude(JsonInclude.Include.NON_EMPTY)
public class ReservationDto {

    private String courtId;
    private String ownerId;
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", timezone = "UTC")
    private LocalDateTime startTime;
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", timezone = "UTC")
    private LocalDateTime endTime;
    private List<PlayerDto> players;
    private List<CommentDto> comments;
    private List<LinkDto> reservations;
    private List<String> ownedReservations;
    private List<LinkDto> registeredReservations; 

    public ReservationDto(String courtId, String ownerId, LocalDateTime startTime, LocalDateTime endTime, 
        List<PlayerDto> players, List<CommentDto> comments, List<LinkDto> resaLink, List<String> ownedReservations, List<LinkDto> registeredReservations) {
        this.courtId = courtId;
        this.ownerId = ownerId;
        this.startTime = startTime;
        this.endTime = endTime;
        this.players = players;
        this.comments = comments;
        this.reservations = resaLink;
        this.ownedReservations = ownedReservations;
        this.registeredReservations = registeredReservations;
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

    public List<String> getOwnedReservations() {
        System.out.println("ownedReservations: " + ownedReservations);
        return ownedReservations;
    }

    public void setOwnedReservations(List<String> ownedReservations) {
        this.ownedReservations = ownedReservations;
    }

    public List<LinkDto> getRegisteredReservations() {
        System.out.println("registeredReservations: " + registeredReservations);
        return registeredReservations;
    }

    public void setRegisteredReservations(List<LinkDto> registeredReservations) {
        this.registeredReservations = registeredReservations;
    }
}
