package fr.univlyon1.m1if.m1if03.resas_api.service;

import fr.univlyon1.m1if.m1if03.resas_api.model.Reservation;
import fr.univlyon1.m1if.m1if03.resas_api.util.UrlDecomposer;
import fr.univlyon1.m1if.m1if03.resas_api.connection.ConnectionManager;
import fr.univlyon1.m1if.m1if03.resas_api.dao.ReservationDao;
import fr.univlyon1.m1if.m1if03.resas_api.dao.UserDao;
import fr.univlyon1.m1if.m1if03.resas_api.dto.CommentDto;
import fr.univlyon1.m1if.m1if03.resas_api.dto.LinkDto;
import fr.univlyon1.m1if.m1if03.resas_api.dto.PlayerDto;
import fr.univlyon1.m1if.m1if03.resas_api.dto.ReservationDto;
import fr.univlyon1.m1if.m1if03.resas_api.dto.ReservationRequestDto;
import fr.univlyon1.m1if.m1if03.resas_api.exception.DeletedReservationException;
import fr.univlyon1.m1if.m1if03.resas_api.exception.UnauthorizedException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import fr.univlyon1.m1if.m1if03.resas_api.model.User;

//import org.attoparser.dom.Comment;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.naming.InvalidNameException;
import javax.naming.NameNotFoundException;
import java.net.URI;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Méthodes de service du contrôleur de ressources des réservations.
 */
@Service
public class ReservationResourceService {

    @Autowired
    private ReservationDao reservationDao;

    @Autowired
    private UserDao userDao;

    @Autowired
    private ConnectionManager connectionManager;

    public ReservationDto getAllReservations(/*HttpSession session*/) {
        List<String> userLogins = userDao.findAll().stream()
                .map(User::getLogin)
                .toList();
        
        List<LinkDto> resas = userLogins.stream()
                .flatMap(login -> reservationDao.findByOwner(login).stream()
                        .map(reservationId -> new LinkDto("reservations/" + reservationId.toString(), false))
                )
                .toList();
        

        return new ReservationDto(null, null, null, null, null, null, resas, null, null);
    }

    @SuppressWarnings("unchecked")
    public URI createReservation(ReservationRequestDto reservationDto, HttpServletRequest req, HttpServletResponse res/*, HttpSession session*/)
    throws UnauthorizedException {
        Reservation reservation = new Reservation(reservationDto.courtId(),
            connectionManager.getUser(req), 
            reservationDto.startTime(), 
            reservationDto.endTime());

        int reservationId = Integer.parseInt(reservationDao.add(reservation).toString());

        if(req.getAttribute("ownedReservations") == null) {
            req.setAttribute("ownedReservations", new ArrayList<Integer>());
        }

        List<Integer> l = new ArrayList<>(((List<Integer>) req.getAttribute("ownedReservations")));
        l.add(reservationId);
        req.setAttribute("ownedReservations", l);

        Map<String, Object> valuesToUpdate = new HashMap<>();
        valuesToUpdate.put("own", req.getAttribute("ownedReservations"));
        connectionManager.updateUser(req, res, valuesToUpdate);

        return URI.create("reservations/" + reservationId);
    }

    public ReservationDto getReservation(int id) throws InvalidNameException, NameNotFoundException, DeletedReservationException {
        Reservation r = reservationDao.findOne(id);

         List<PlayerDto> players = r.getPlayers().stream()
                .map(player -> new PlayerDto(player))
                .collect(Collectors.toList());

        List<CommentDto> comments = r.getComments().stream()
                .map(comment -> new CommentDto(comment.authorId(), comment.content()))
                .collect(Collectors.toList());
                
        return new ReservationDto(
            r.getCourtId(), 
            r.getOwnerId(), 
            r.getStartTime(), 
            r.getEndTime(), 
            players, 
            comments,
            null,
            null,
            null);
    }

    public ReservationDto findPlayersByReservationId(
        int reservationId/*, HttpSession session*/) throws InvalidNameException, NameNotFoundException, DeletedReservationException {
        List<String> playersList = reservationDao.findOne(reservationId).getPlayers();
        List<PlayerDto> players = playersList.stream()
            .map(player -> new PlayerDto("users/" + player))
            .toList();
        
        return new ReservationDto(
            null,
            null,
            null,
            null,
            players,
            null,
            null,
            null,
            null);
    }

    public void updateReservation(
        int id, ReservationRequestDto reservationDto/*, HttpSession session*/) throws InvalidNameException, NameNotFoundException {
        Reservation r = reservationDao.findOne(id);

        r.setCourtId(reservationDto.courtId());
        r.setStartTime(reservationDto.startTime());
        r.setEndTime(reservationDto.endTime());

        reservationDao.update(id, r);
    }

    @SuppressWarnings("unchecked")
    public void deleteReservation(int id, HttpServletRequest req, HttpServletResponse res/*, HttpSession session*/) throws InvalidNameException, NameNotFoundException, DeletedReservationException {
        reservationDao.deleteById(id);

        List<Integer> l = new ArrayList<>(((List<Integer>) req.getAttribute("ownedReservations")));
        l.remove((Object) id);
        req.setAttribute("ownedReservations", l);

        Map<String, Object> valuesToUpdate = new HashMap<>();
        valuesToUpdate.put("own", req.getAttribute("ownedReservations"));
        connectionManager.updateUser(req, res, valuesToUpdate);
    }

    /*public void registerPlayer(int id, HttpServletRequest req, HttpSession session) throws InvalidNameException, NameNotFoundException {
        Reservation r = reservationDao.findOne(id);

        if (connectionManager.getUser(req) != r.getOwnerId()) {
            throw new UnauthorizedException("Vous n'êtes pas le propriétaire de la réservation " + id + ".");
        }

        r.addPlayer(r.getOwnerId());
        reservationDao.update(id, r);
    }*/

    public String getSubProprietyPlayersByReservation(int resaId, String playerId, HttpServletRequest request/*, HttpSession session*/)
     throws IndexOutOfBoundsException, InvalidNameException, NameNotFoundException {
        ReservationDto players = this.findPlayersByReservationId(resaId);
        players.getPlayers().get(0).setLink("users/" + playerId);
        String urlEnd = UrlDecomposer.getUrlEnd(request, 4);
        return players.getPlayers().get(resaId).getLink() + urlEnd;
    }

    /*public void deletePlayer(int id, HttpServletRequest req, HttpSession session) throws InvalidNameException, NameNotFoundException {
        Reservation r = reservationDao.findOne(id);

        if (connectionManager.getUser(req) != r.getOwnerId()) {
            throw new UnauthorizedException("Vous n'êtes pas le propriétaire de la réservation " + id + ".");
        }

        r.removePlayer(r.getOwnerId());
        reservationDao.update(id, r);
    }*/

    /*public void addCommentReservation(
        int id, String commentContent, HttpServletRequest req, HttpSession session) throws InvalidNameException, NameNotFoundException {
        Reservation r = reservationDao.findOne(id);

        if (connectionManager.getUser(req) != r.getOwnerId()) {
            throw new UnauthorizedException("Vous n'êtes pas le propriétaire de la réservation " + id + ".");
        }

        Comment comment = new Comment(r.getOwnerId(), commentContent);

        r.addComment(comment);
    }*/
}
