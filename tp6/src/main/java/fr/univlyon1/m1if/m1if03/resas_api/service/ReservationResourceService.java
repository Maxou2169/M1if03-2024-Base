package fr.univlyon1.m1if.m1if03.resas_api.service;

import fr.univlyon1.m1if.m1if03.resas_api.model.Reservation;
import fr.univlyon1.m1if.m1if03.resas_api.connection.ConnectionManager;
import fr.univlyon1.m1if.m1if03.resas_api.dao.ReservationDao;
import fr.univlyon1.m1if.m1if03.resas_api.dto.ReservationRequestDto;
import fr.univlyon1.m1if.m1if03.resas_api.exception.DeletedReservationException;
import fr.univlyon1.m1if.m1if03.resas_api.exception.UnauthorizedException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.naming.InvalidNameException;
import javax.naming.NameNotFoundException;
import java.net.URI;
import java.util.ArrayList;
import java.util.List;

/**
 * Méthodes de service du contrôleur de ressources des réservations.
 */
@Service
public class ReservationResourceService {

    @Autowired
    private ReservationDao reservationDao;

    @Autowired
    private ConnectionManager connectionManager;

    public List<Reservation> getAllReservations() {
        return reservationDao.findAll().stream().filter(r -> r != null).toList();
    }

    @SuppressWarnings("unchecked")
    public URI createReservation(ReservationRequestDto reservationDto, HttpServletRequest req, HttpSession session) 
    throws UnauthorizedException {
        if (!connectionManager.isConnected(req)) {
            throw new UnauthorizedException("Vous devez être connecté pour effectuer cette action.");
        }

        Reservation reservation = new Reservation(reservationDto.courtId(), 
            connectionManager.getUser(req) , 
            reservationDto.startTime(), 
            reservationDto.endTime());

        int reservationId = Integer.parseInt(reservationDao.add(reservation).toString());

        // Ajout de la réservation dans la session pour retrouver plus facilement les ownedReservations
        if(session.getAttribute("ownedReservations") == null) {
            session.setAttribute("ownedReservations", new ArrayList<Integer>());
        }
        ((List<Integer>) session.getAttribute("ownedReservations")).add(reservationId);

        return URI.create("reservations/" + reservationId);
    }

    public Reservation getReservation(int id) throws InvalidNameException, NameNotFoundException, DeletedReservationException {
        return reservationDao.findOne(id);
    }

    public List<String> findPlayersByReservationId(int reservationId) throws InvalidNameException, NameNotFoundException, DeletedReservationException {
        return reservationDao.findOne(reservationId).getPlayers();
    }

    public void updateReservation(int id, ReservationRequestDto reservationDto, HttpServletRequest req, HttpSession session) throws InvalidNameException, NameNotFoundException {
        Reservation r = reservationDao.findOne(id);

        if (connectionManager.getUser(req) != r.getOwnerId()) {
            throw new UnauthorizedException("Vous n'êtes pas le propriétaire de la réservation " + id + ".");
        }

        r.setCourtId(reservationDto.courtId());
        r.setStartTime(reservationDto.startTime());
        r.setEndTime(reservationDto.endTime());

        reservationDao.update(id, r);
    }

    @SuppressWarnings("unchecked")
    public void deleteReservation(int id, HttpSession session) throws InvalidNameException, NameNotFoundException, DeletedReservationException {
        reservationDao.deleteById(id);

        ((List<Integer>) session.getAttribute("ownedReservations")).remove(id);
    }
}
