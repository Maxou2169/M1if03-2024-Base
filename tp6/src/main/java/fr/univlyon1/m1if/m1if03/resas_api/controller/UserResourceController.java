package fr.univlyon1.m1if.m1if03.resas_api.controller;

import fr.univlyon1.m1if.m1if03.resas_api.dto.UserDto;
import fr.univlyon1.m1if.m1if03.resas_api.exception.PlayerNotRegisteredException;
import fr.univlyon1.m1if.m1if03.resas_api.exception.UnauthorizedException;
import fr.univlyon1.m1if.m1if03.resas_api.model.User;
import fr.univlyon1.m1if.m1if03.resas_api.service.UserResourceService;
import fr.univlyon1.m1if.m1if03.resas_api.dto.ReservationDto;
import jakarta.servlet.http.HttpServletRequest;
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

import javax.naming.NameAlreadyBoundException;
import javax.naming.NameNotFoundException;
import java.net.URI;

/**
 * Aiguillage des requêtes liées aux ressources des utilisateurs.
 */
@RestController
@RequestMapping("/users")
public class UserResourceController {

    @Autowired
    private UserResourceService userResourceService;

    @GetMapping(produces = {"application/json", "application/xml"})
    public ResponseEntity<UserDto> getAllUsers() {
        UserDto userList = userResourceService.getAllUsers();
        return ResponseEntity.ok(userList);
    }

    @PostMapping(consumes = {"application/json", "application/xml", "application/x-www-form-urlencoded"})
    public ResponseEntity<Void> createUser(@RequestBody User user) {
        try {
            return ResponseEntity.created(userResourceService.createUser(user)).build();
        } catch (NameAlreadyBoundException e) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Un utilisateur avec le login " + user.getLogin() + " existe déjà."
            );
        }
    }

    @GetMapping(value = "/{userId}", produces = {"application/json", "application/xml"})
    public ResponseEntity<UserDto> getUser(@PathVariable String userId, HttpServletRequest req) {
        try {
            return ResponseEntity.ok(userResourceService.getUser(userId, req));
        } catch (UnauthorizedException e) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED, 
                    "Utilisateur non authentifié"
            );
        } catch (NameNotFoundException e) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Utilisateur " + userId + " inconnu."
            );
        }
    }

    @PutMapping(value = "/{userId}", consumes = {"application/json", "application/xml"})
    public ResponseEntity<Void> updateUser(@PathVariable String userId, @RequestBody User user, HttpServletRequest req) {
        try {
            userResourceService.createUser(user);
            return ResponseEntity.created(URI.create("users/" + userId)).build();
        } catch (NameAlreadyBoundException e) {
            userResourceService.updateUser(userId, user, req);
            return ResponseEntity.noContent().build();
        }
    }

    @DeleteMapping("/{userId}")
    public ResponseEntity<Void> deleteUser(@PathVariable String userId) {
        try {
            userResourceService.deleteUser(userId);
            return ResponseEntity.noContent().build();
        } catch (UnauthorizedException e) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Utilisateur non authentifié", e);
        } catch (NameNotFoundException e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Utilisateur non trouvée", e);
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Une erreur interne s'est produite, veuillez réessayer plus tard", e);
        }
    }

    @GetMapping(value = "/{userId}/name", produces = {"application/json", "application/xml"})
    public ResponseEntity<String> getUserName(@PathVariable String userId) {
        try {
            return ResponseEntity.ok(userResourceService.getUserName(userId));
        } catch (NameNotFoundException e) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Utilisateur " + userId + " inconnu."
            );
        }
    }

    @GetMapping(value = "/{userId}/ownedReservations", produces = {"application/json", "application/xml"})
    public ResponseEntity<ReservationDto> getUserOwnedReservations(@PathVariable String userId) {
        ReservationDto registeredReservations = userResourceService.getReservationsOwnedByUser(userId);

        return ResponseEntity.ok(registeredReservations);
    }

    @GetMapping("/{userId}/ownedReservations/{reservationIndex}/**")
    public ResponseEntity<Void> getUserOwnedReservationsSubProperty(@PathVariable String userId,
                                                                    @PathVariable int reservationIndex,
                                                                    HttpServletRequest request) {
        try {
            return ResponseEntity
                    .status(HttpStatus.FOUND)
                    .header("Link", "reservations/" + userResourceService.getReservationOwnedByUserSubProperty(userId, reservationIndex, request))
                    .build();
        } catch (IndexOutOfBoundsException e) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "L'utilisateur " + userId + " n'a actuellement pas de réservation avec le numéro " + reservationIndex + "."
            );
        }
    }

    @GetMapping(value = "/{userId}/registeredReservations", produces = {"application/json", "application/xml"})
    public ResponseEntity<ReservationDto> getUserRegisteredReservations(@PathVariable String userId) {
        try {
            return ResponseEntity.ok(userResourceService.getReservationsPlayedByUser(userId));
        } catch (UnauthorizedException e) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Utilisateur non authentifié", e);
        } catch (NameNotFoundException e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Utilisateur non trouvée", e);
        } catch (PlayerNotRegisteredException e) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Utilisateur authentifié avec un autre login", e);
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Une erreur interne s'est produite, veuillez réessayer plus tard", e);
        }
    }

    @GetMapping("/{userId}/registeredReservations/{reservationIndex}/**")
    public ResponseEntity<Void> getUserRegisteredReservationsSubProperty(@PathVariable String userId,
                                                                         @PathVariable int reservationIndex,
                                                                         HttpServletRequest request) throws NameNotFoundException {
        try {
            return ResponseEntity
                    .status(HttpStatus.FOUND)
                    .header("Link", "reservations/" + userResourceService.getReservationPlayedByUserSubProperty(userId, reservationIndex, request))
                    .build();
        } catch (IndexOutOfBoundsException e) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "L'utilisateur " + userId + " n'a actuellement pas d'inscription à une réservation avec le numéro " + reservationIndex + "."
            );
        }
    }
}

