package fr.univlyon1.m1if.m1if03.daos;

import fr.univlyon1.m1if.m1if03.classes.Resa;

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

    public List<Resa> getResaByIdUser(int userId) {
        List<Resa> userResas = new ArrayList<>();
        for (Resa res : collection) {
            if (res != null && res.getPlayerLogin(userId) != null){
                userResas.add(res);
            }
        }
        return userResas;
    }

    public Resa getResaByTitle(String resa) {
        for (Resa res : collection) {
            if (res.getTitle().equals(resa)) {
                return res;
            }
        }
        return null;
    }

    public Resa getByIndex(int index) {
        if (index < 0 || index >= collection.size()) {
            throw new IndexOutOfBoundsException("Index invalide.");
        }

        int currentIndex = 0;
        for (Resa resa : collection) {
            if (currentIndex == index) {
                return resa;
            }
            currentIndex++;
        }

        return null;
    }

}
