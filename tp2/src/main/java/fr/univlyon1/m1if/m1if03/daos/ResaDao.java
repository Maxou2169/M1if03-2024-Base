package fr.univlyon1.m1if.m1if03.daos;

import fr.univlyon1.m1if.m1if03.classes.Resa;

import javax.naming.NameNotFoundException;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class ResaDao extends AbstractListDao<Resa> {

    public List<Resa> getAllResas() {
        return new ArrayList<>(collection);
    }

    public List<Resa> getResaByUser(String user) {
        List<Resa> userResas = new ArrayList<>();
        for (Resa res : collection) {
            if (res != null && res.getPlayersLogins().contains(user)) {
                userResas.add(res);
            }
        }
        return userResas;
    }

    public List<Resa> getResaById(int userId) {
        List<Resa> userResas = new ArrayList<>();
        for (Resa res : collection) {
            if (res != null && res.getPlayerLogin(userId) != null){
                userResas.add(res);
            }
        }
        return userResas;
    }

    public Resa getResaByTitile(String resa) {
        for (Resa res : collection) {
            if (res.getTitle().equals(resa)) {
                return res;
            }
        }
        return null;
    }
}
