package fr.univlyon1.m1if.m1if03.resas_api.service;

import fr.univlyon1.m1if.m1if03.resas_api.dto.CommentRequestDto;
import fr.univlyon1.m1if.m1if03.resas_api.dto.ReservationCompleteDto;
import fr.univlyon1.m1if.m1if03.resas_api.model.Comment;
import fr.univlyon1.m1if.m1if03.resas_api.model.Reservation;
import fr.univlyon1.m1if.m1if03.resas_api.dao.ReservationDao;
import fr.univlyon1.m1if.m1if03.resas_api.exception.CompleteReservationException;
import fr.univlyon1.m1if.m1if03.resas_api.exception.DeletedReservationException;
import fr.univlyon1.m1if.m1if03.resas_api.exception.PlayerAlreadyRegisteredException;
import fr.univlyon1.m1if.m1if03.resas_api.exception.PlayerNotRegisteredException;
import fr.univlyon1.m1if.m1if03.resas_api.connection.ConnectionManager;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.naming.InvalidNameException;
import javax.naming.NameNotFoundException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Méthodes de service du contrôleur d'opérations métier sur les réservations.
 */
@Service
public class ReservationOperationService {

    @Autowired
    private ReservationDao reservationDao;
    @Autowired
    private ConnectionManager connectionManager;

    @SuppressWarnings("unchecked")
    public void registerUserToReservation(int reservationId, HttpServletRequest request, HttpServletResponse res) throws
            InvalidNameException, NameNotFoundException, CompleteReservationException, PlayerAlreadyRegisteredException, DeletedReservationException {
        Reservation reservation = reservationDao.findOne(reservationId);
        if(reservation.isCompleted()) {
            throw new CompleteReservationException("La réservation " + reservationId + " est déjà complète.");
        }
        String userId = connectionManager.getUser(request);

        if(!reservation.addPlayer(userId)) {
            throw new PlayerAlreadyRegisteredException("Vous êtes déjà inscrit.e à la réservation " + reservationId + ".");
        }

        List<Integer> l = new ArrayList<>((List<Integer>) request.getAttribute("playedReservations"));
        l.add((Integer) reservationId);
        request.setAttribute("playedReservations", l);

        Map<String, Object> valuesToChange = new HashMap<>();
        valuesToChange.put("ply", l);
        connectionManager.updateUser(request, res, valuesToChange);
    }

    @SuppressWarnings("unchecked")
    public void unregisterUserFromReservation(int reservationId, HttpServletRequest req, HttpServletResponse res) throws
            InvalidNameException, NameNotFoundException, PlayerNotRegisteredException, DeletedReservationException {
        Reservation reservation = reservationDao.findOne(reservationId);
        String userId = connectionManager.getUser(req);
        if(!reservation.removePlayer(userId)) {
            throw new PlayerNotRegisteredException("Vous n'êtes pas inscrit.e à la réservation " + reservationId + ".");
        }

        // Tricky : la méthode remove de List peut prendre un int -> remove by index ...ou un Object -> remove by value
        // Ici, l'Object est de type Integer -> confusion

        List<Integer> l = new ArrayList<>((List<Integer>) req.getAttribute("playedReservations"));
        l.remove((Object) reservationId);
        req.setAttribute("playedReservations", l);

        Map<String, Object> valuesToChange = new HashMap<>();
        valuesToChange.put("ply", l);
        connectionManager.updateUser(req, res, valuesToChange);
    }

    public void addComment(int reservationId, CommentRequestDto commentDto, HttpServletRequest request) throws
            InvalidNameException, NameNotFoundException, DeletedReservationException {
        Reservation reservation = reservationDao.findOne(reservationId);
        String userId = connectionManager.getUser(request);
        Comment comment = new Comment(userId, commentDto.content());
        reservation.addComment(comment);
    }

    public ReservationCompleteDto reservationComplete(int reservationId) throws
            InvalidNameException, NameNotFoundException, DeletedReservationException {
        Reservation reservation = reservationDao.findOne(reservationId);
        return new ReservationCompleteDto(reservation.isCompleted());
    }
}
