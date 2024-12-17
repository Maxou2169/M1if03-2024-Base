package fr.univlyon1.m1if.m1if03.resas_api.dto;

/**
 * DTO pour représenter un joueur dans une réservation.
 */
public class PlayerDto {

    private String link;

    public PlayerDto(String link) {
        this.link = link;
    }

    public String getLink() {
        return link;
    }

    public void setLink(String link) {
        this.link = link;
    }
}
