package fr.univlyon1.m1if.m1if03.resas_api.controller;

import fr.univlyon1.m1if.m1if03.resas_api.dto.CommentRequestDto;
import fr.univlyon1.m1if.m1if03.resas_api.dto.ReservationCompleteDto;
import fr.univlyon1.m1if.m1if03.resas_api.exception.BadRequestException;
import fr.univlyon1.m1if.m1if03.resas_api.exception.DeletedReservationException;
import fr.univlyon1.m1if.m1if03.resas_api.exception.PlayerAlreadyRegisteredException;
import fr.univlyon1.m1if.m1if03.resas_api.exception.PlayerNotRegisteredException;
import fr.univlyon1.m1if.m1if03.resas_api.exception.ReservationNotFoundException;
import fr.univlyon1.m1if.m1if03.resas_api.exception.UnauthorizedException;
import fr.univlyon1.m1if.m1if03.resas_api.service.ReservationOperationService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import javax.naming.NameNotFoundException;

/**
 * Aiguillage des requêtes liées aux opérations sur les utilisateurs.
 */
@RestController
@RequestMapping("/reservations")
public class ReservationOperationController {
    
    @Autowired
    private ReservationOperationService reservationOperationService;

    @GetMapping(value = "/{reservationId}/complete")
    public ResponseEntity<ReservationCompleteDto> completeReservation(@PathVariable Integer reservationId) {
        try {
            return ResponseEntity.ok(reservationOperationService.reservationComplete(reservationId));
        } catch (BadRequestException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Paramètres de la requête non acceptables", e);
        } catch (UnauthorizedException e) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Utilisateur non authentifié", e);
        } catch (ReservationNotFoundException | NameNotFoundException e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Réservation non trouvée", e);
        } catch (DeletedReservationException e) {
            throw new ResponseStatusException(HttpStatus.GONE, "La réservation a existé mais a été supprimée", e);
        } catch (Exception e) {
            e.printStackTrace();
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Une erreur interne s'est produite, veuillez réessayer plus tard", e);
        }
    }
    
    @PostMapping(value = "/{reservationId}/register", consumes = {"application/json", "application/xml"})
    public ResponseEntity<Void> registerPlayerReservation(@PathVariable("reservationId") int resaId, HttpServletRequest req, HttpServletResponse res) {
        try {
            reservationOperationService.registerUserToReservation(resaId, req, res);
            return ResponseEntity.noContent().build();
        } catch (BadRequestException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Paramètres de la requête non acceptables", e);
        } catch (UnauthorizedException e) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Utilisateur non authentifié", e);
        } catch (ReservationNotFoundException | NameNotFoundException e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Réservation non trouvée", e);
        } catch (DeletedReservationException e) {
            throw new ResponseStatusException(HttpStatus.GONE, "La réservation a existé mais a été supprimée", e);
        } catch (PlayerAlreadyRegisteredException e) {
            throw new ResponseStatusException(HttpStatus.UNPROCESSABLE_ENTITY, "Utilisateur déjà enregistré dans la réservation, ou réservation complète", e);
        } catch (Exception e) {
            e.printStackTrace();
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Une erreur interne s'est produite, veuillez réessayer plus tard", e);
        }
    }

    @DeleteMapping("/{reservationId}/unregister")
    public ResponseEntity<Void> deletePlayerReservation(@PathVariable("reservationId") int resaId, HttpServletRequest req, HttpServletResponse res) {
        try {
            reservationOperationService.unregisterUserFromReservation(resaId, req, res);
            return ResponseEntity.noContent().build();
        } catch (BadRequestException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, 
            "Paramètres de la requête non acceptables (y compris utilisateur non participant à la réservation)", e);
        } catch (UnauthorizedException e) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Utilisateur non authentifié", e);
        } catch (ReservationNotFoundException | NameNotFoundException e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Réservation non trouvée", e);
        } catch (DeletedReservationException e) {
            throw new ResponseStatusException(HttpStatus.GONE, 
            "La réservation a existé mais a été supprimée", e);
        } catch (PlayerNotRegisteredException e) {
            throw new ResponseStatusException(HttpStatus.UNPROCESSABLE_ENTITY, "Utilisateur non enregistré dans la réservation", e);
        } catch (Exception e) {
            e.printStackTrace();
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Une erreur interne s'est produite, veuillez réessayer plus tard", e);
        }
    }

    @PostMapping(value = "/{reservationId}/comment", consumes = {"application/json", "application/xml"})
    public ResponseEntity<Void> addCommentReservation(
        @PathVariable("reservationId") int resaId, 
        @RequestBody CommentRequestDto commentContent, 
        HttpSession session, 
        HttpServletRequest req) {
        try {
            reservationOperationService.addComment(resaId, commentContent, req);
            return ResponseEntity.noContent().build();
        } catch (BadRequestException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, 
            "Paramètres de la requête non acceptables (y compris utilisateur non participant à la réservation)", e);
        } catch (UnauthorizedException e) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Utilisateur non authentifié", e);
        } catch (ReservationNotFoundException | NameNotFoundException e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Réservation non trouvée", e);
        } catch (DeletedReservationException e) {
            throw new ResponseStatusException(HttpStatus.GONE, "La réservation a existé mais a été supprimée", e);
        } catch (Exception e) {
            e.printStackTrace();
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Une erreur interne s'est produite, veuillez réessayer plus tard", e);
        }

    }
}
