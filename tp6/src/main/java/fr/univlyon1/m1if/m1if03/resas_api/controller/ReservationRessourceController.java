package fr.univlyon1.m1if.m1if03.resas_api.controller;

import fr.univlyon1.m1if.m1if03.resas_api.service.ReservationResourceService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.server.ResponseStatusException;

import fr.univlyon1.m1if.m1if03.resas_api.dto.ReservationDto;
import fr.univlyon1.m1if.m1if03.resas_api.dto.ReservationRequestDto;
import fr.univlyon1.m1if.m1if03.resas_api.exception.BadRequestException;
import fr.univlyon1.m1if.m1if03.resas_api.exception.DeletedReservationException;
import fr.univlyon1.m1if.m1if03.resas_api.exception.PlayerNotRegisteredException;
import fr.univlyon1.m1if.m1if03.resas_api.exception.UnauthorizedException;
import fr.univlyon1.m1if.m1if03.resas_api.exception.ReservationNotFoundException;

import javax.naming.NameNotFoundException;

/**
 * Aiguillage des requêtes liées aux ressources des utilisateurs.
 */
@RestController
@RequestMapping("/reservations")
public class ReservationRessourceController {
    
    @Autowired
    private ReservationResourceService reservationResourceService;

    @GetMapping(produces = {"application/json", "application/xml"})
    public ResponseEntity<ReservationDto> getAllReservations(HttpSession session) {
        ReservationDto resasList = reservationResourceService.getAllReservations(session);
        return ResponseEntity.ok(resasList);
    }

    @PostMapping(consumes = {"application/json", "application/xml", "application/x-www-form-urlencoded"})
    public ResponseEntity<Void> createReservation(@RequestBody ReservationRequestDto resaDto, 
        HttpServletRequest req) {
        try {
            HttpSession session = req.getSession(false);
            return ResponseEntity.created(reservationResourceService.createReservation(resaDto, req, session)).build();
        } catch (BadRequestException e) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, 
                    "Paramètres de la requête non acceptables"
            );
        } catch (UnauthorizedException e) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED, 
                    "Utilisateur non authentifié"
            );
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @GetMapping(value = "/{reservationId}", produces = {"application/json", "application/xml"})
    public ResponseEntity<ReservationDto> getReservation(@PathVariable("reservationId") int resaId) {
        try {
            return ResponseEntity.ok(reservationResourceService.getReservation(resaId));
        } catch (ReservationNotFoundException e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Réservation non trouvée", e);
        } catch (UnauthorizedException e) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Utilisateur non authentifié", e);
        } catch (DeletedReservationException e) {
            throw new ResponseStatusException(HttpStatus.GONE, "La réservation a existé mais a été supprimée", e);
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Une erreur interne s'est produite, veuillez réessayer plus tard", e);
        }
    }

    @PutMapping(value = "/{reservationId}", consumes = {"application/json", "application/xml"})
    public ResponseEntity<Void> updateResa(@PathVariable("reservationId") int resaId, @RequestBody ReservationRequestDto resaDto, 
        HttpSession session, HttpServletRequest req) {
        try {
            reservationResourceService.updateReservation(resaId, resaDto, req, session);
            return ResponseEntity.noContent().build();
        } catch (BadRequestException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Paramètres de la requête non acceptables", e);
        } catch (UnauthorizedException e) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Utilisateur non authentifié", e);
        } catch (PlayerNotRegisteredException e) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Utilisateur non propriétaire de la réservation", e);
        } catch (NameNotFoundException e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Réservation non trouvée", e);
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Une erreur interne s'est produite, veuillez réessayer plus tard", e);
        }        
    }

    @DeleteMapping(value = "/{reservationId}")
    public ResponseEntity<Void> deleteReservation(@PathVariable("reservationId") int resaId, HttpSession session, HttpServletRequest request) {
        try {
            reservationResourceService.deleteReservation(resaId, session);
            return ResponseEntity.noContent().build();
        } catch (BadRequestException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Paramètres de la requête non acceptables", e);
        } catch (UnauthorizedException e) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Utilisateur non authentifié", e);
        } catch (PlayerNotRegisteredException e) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Utilisateur non propriétaire de la réservation", e);
        } catch (ReservationNotFoundException e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Réservation non trouvée", e);
        } catch (DeletedReservationException e) {
            throw new ResponseStatusException(HttpStatus.GONE, "La réservation a existé mais a été supprimée", e);
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Une erreur interne s'est produite, veuillez réessayer plus tard", e);
        }
    }

    @GetMapping(value = "/{reservationId}/players", produces = {"application/json", "application/xml"})
    public ResponseEntity<ReservationDto> getRegisteredPlayerIds(
        @PathVariable("reservationId") int resaId, HttpSession session, HttpServletRequest req) {
        try {
            ReservationDto players = reservationResourceService.findPlayersByReservationId(resaId, req, session);
            return ResponseEntity.ok(players);
        } catch (ReservationNotFoundException e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Réservation non trouvée", e);
        } catch (DeletedReservationException e) {
            throw new ResponseStatusException(HttpStatus.GONE, 
            "La réservation a existé mais a été supprimée", e);
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Une erreur interne s'est produite, veuillez réessayer plus tard", e);
        }
    }
    
    @GetMapping(value = "/{reservationId}/players/{playerId}/**")
    public ResponseEntity<Void> getReservationPlayersSubproperty(
        @PathVariable("reservationId") int resaId, 
        @PathVariable String playerId, 
        HttpSession session, 
        HttpServletRequest req) {
        try {
            return ResponseEntity
                    .status(HttpStatus.FOUND)
                    .header("Link", reservationResourceService.getSubProprietyPlayersByReservation(resaId, playerId, req, session))
                    .build();
        } catch (UnauthorizedException e) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Utilisateur non authentifié", e);
        } catch (ReservationNotFoundException e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Réservation non trouvée", e);
        } catch (DeletedReservationException e) {
            throw new ResponseStatusException(HttpStatus.GONE, "La réservation a existé mais a été supprimée", e);
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Une erreur interne est survenue", e);
        }
    }


}
